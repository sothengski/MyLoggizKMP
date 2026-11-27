package com.sothengski.myloggiz.feature.myloggiz.data

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEqualTo
import com.sothengski.myloggiz.core.domain.DataError
import com.sothengski.myloggiz.core.domain.Result
import com.sothengski.myloggiz.feature.myloggiz.domain.NoteSaveResult
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

class QueuedNoteWriterTest {

    private val notes = FakeNoteLocalDataSource()

    private fun TestScope.writer() = QueuedNoteWriter(notes, backgroundScope)

    @Test
    fun `a save is written with its title and body`() = runTest {
        val writer = writer()
        writer.save(1, "Ideas", "- one")
        runCurrent()
        assertThat(notes.calls).containsExactly("update 1 Ideas|- one")
    }

    @Test
    fun `saves queued while a write runs collapse into the newest one`() = runTest {
        val writer = writer()
        val gate = CompletableDeferred<Unit>().also { notes.updateGate = it }
        writer.save(1, "", "a")
        runCurrent()
        writer.save(1, "", "ab")
        writer.save(1, "", "abc")
        notes.updateGate = null
        gate.complete(Unit)
        runCurrent()
        assertThat(notes.calls).containsExactly("update 1 |a", "update 1 |abc")
    }

    @Test
    fun `saves for different notes are each written in the order they came`() = runTest {
        val writer = writer()
        writer.save(1, "", "one")
        writer.save(2, "", "two")
        writer.save(1, "", "one more")
        runCurrent()
        assertThat(notes.calls).containsExactly("update 1 |one more", "update 2 |two")
    }

    @Test
    fun `a delete waits for the write in progress and drops the unwritten save`() = runTest {
        val writer = writer()
        val gate = CompletableDeferred<Unit>().also { notes.updateGate = it }
        writer.save(1, "", "typed")
        runCurrent()
        writer.save(1, "", "typed more")
        val deletion = async { writer.delete(1) }
        runCurrent()
        assertThat(notes.calls).containsExactly("update 1 |typed")
        gate.complete(Unit)
        runCurrent()
        assertThat(deletion.await()).isEqualTo(Result.Success(Unit))
        assertThat(notes.calls).containsExactly("update 1 |typed", "delete 1")
    }

    @Test
    fun `saves after a delete are ignored but other notes still save`() = runTest {
        val writer = writer()
        writer.delete(1)
        writer.save(1, "", "late keystroke")
        writer.save(2, "", "other note")
        runCurrent()
        assertThat(notes.calls).containsExactly("delete 1", "update 2 |other note")
    }

    @Test
    fun `each write reports its outcome and a failure does not stop the queue`() = runTest {
        val writer = writer()
        writer.saveResults.test {
            notes.updateError = DataError.Local.DISK_FULL
            writer.save(1, "", "a")
            runCurrent()
            assertThat(awaitItem()).isEqualTo(NoteSaveResult(1, Result.Error(DataError.Local.DISK_FULL)))
            notes.updateError = null
            writer.save(1, "", "ab")
            runCurrent()
            assertThat(awaitItem()).isEqualTo(NoteSaveResult(1, Result.Success(Unit)))
        }
    }

    @Test
    fun `a data source that throws is reported as unknown and the queue keeps going`() = runTest {
        val writer = writer()
        writer.saveResults.test {
            notes.throwOnUpdate = true
            writer.save(1, "", "a")
            runCurrent()
            assertThat(awaitItem()).isEqualTo(NoteSaveResult(1, Result.Error(DataError.Local.UNKNOWN)))
            notes.throwOnUpdate = false
            writer.save(2, "", "b")
            runCurrent()
            assertThat(awaitItem()).isEqualTo(NoteSaveResult(2, Result.Success(Unit)))
        }
    }

    @Test
    fun `a failed delete is returned to the caller`() = runTest {
        val writer = writer()
        notes.deleteError = DataError.Local.NOT_FOUND
        assertThat(writer.delete(7)).isEqualTo(Result.Error(DataError.Local.NOT_FOUND))
    }

    @Test
    fun `a delete completes even when the caller is cancelled`() = runTest {
        val writer = writer()
        val gate = CompletableDeferred<Unit>().also { notes.updateGate = it }
        writer.save(1, "", "a")
        runCurrent()
        val deletion = async { writer.delete(1) }
        runCurrent()
        deletion.cancel()
        gate.complete(Unit)
        runCurrent()
        assertThat(notes.calls).containsExactly("update 1 |a", "delete 1")
    }
}
