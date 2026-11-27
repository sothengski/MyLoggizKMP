package com.sothengski.myloggiz.feature.myloggiz.data

import com.sothengski.myloggiz.core.domain.DataError
import com.sothengski.myloggiz.core.domain.EmptyResult
import com.sothengski.myloggiz.core.domain.Result
import com.sothengski.myloggiz.core.domain.note.NoteLocalDataSource
import com.sothengski.myloggiz.feature.myloggiz.domain.NoteSaveResult
import com.sothengski.myloggiz.feature.myloggiz.domain.NoteWriter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

/**
 * [NoteWriter] that runs every write, one at a time, in [appScope], a scope
 * that lives as long as the app (not a screen). All bookkeeping happens in a
 * single consumer coroutine, so no locks are needed:
 *
 * - Saves queue up per note; a newer save for a note replaces its unwritten one.
 * - Writes run one at a time, so an older save can never land after a newer one.
 * - A delete drops that note's unwritten save, waits for a write in progress
 *   (by running in the same loop) and ignores later saves for the note.
 */
class QueuedNoteWriter(
    private val notes: NoteLocalDataSource,
    appScope: CoroutineScope,
) : NoteWriter {

    private sealed interface Op {
        data class Save(val noteId: Long, val title: String, val body: String) : Op
        class Delete(val noteId: Long, val done: CompletableDeferred<EmptyResult<DataError.Local>>) : Op
    }

    private val ops = Channel<Op>(Channel.UNLIMITED)

    private val results = MutableSharedFlow<NoteSaveResult>(
        extraBufferCapacity = RESULT_BUFFER,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    override val saveResults: SharedFlow<NoteSaveResult> = results.asSharedFlow()

    init {
        appScope.launch { consume() }
    }

    override fun save(noteId: Long, title: String, body: String) {
        ops.trySend(Op.Save(noteId, title, body))
    }

    override suspend fun delete(noteId: Long): EmptyResult<DataError.Local> {
        val done = CompletableDeferred<EmptyResult<DataError.Local>>()
        ops.send(Op.Delete(noteId, done))
        return done.await()
    }

    private suspend fun consume() {
        // Insertion-ordered: notes are written in the order they first got an unwritten save.
        val pending = LinkedHashMap<Long, Op.Save>()
        val deleted = mutableSetOf<Long>()

        suspend fun handle(op: Op) {
            when (op) {
                is Op.Save -> if (op.noteId !in deleted) pending[op.noteId] = op
                is Op.Delete -> {
                    pending.remove(op.noteId)
                    deleted += op.noteId
                    op.done.complete(guarded { notes.deleteNote(op.noteId) })
                }
            }
        }

        while (true) {
            if (pending.isEmpty()) handle(ops.receive())
            while (true) handle(ops.tryReceive().getOrNull() ?: break)
            val noteId = pending.keys.firstOrNull() ?: continue
            val save = pending.remove(noteId) ?: continue
            val result = guarded { notes.updateNote(save.noteId, save.title, save.body) }
            results.emit(NoteSaveResult(save.noteId, result))
        }
    }

    /** The data source returns errors as results; anything it throws still mustn't end the loop. */
    private inline fun guarded(write: () -> EmptyResult<DataError.Local>): EmptyResult<DataError.Local> = try {
        write()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.Error(DataError.Local.UNKNOWN)
    }

    private companion object {
        const val RESULT_BUFFER = 64
    }
}
