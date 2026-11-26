package com.sothengski.myloggiz.core.files

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isInstanceOf
import assertk.assertions.isLessThanOrEqualTo
import assertk.assertions.isTrue
import com.sothengski.myloggiz.core.domain.Result
import kotlinx.coroutines.CancellationException
import kotlin.test.Test

class ReadLimitedTest {

    private fun bytes(count: Int) = ByteArray(count) { (it % 251).toByte() }

    /** Serves [content] in buffer-sized pieces, then -1; calls [onRead] per read. */
    private fun source(content: ByteArray, onRead: () -> Unit = {}): (ByteArray) -> Int {
        var position = 0
        return { buffer ->
            onRead()
            if (position >= content.size) {
                -1
            } else {
                val count = minOf(buffer.size, content.size - position)
                content.copyInto(buffer, 0, position, position + count)
                position += count
                count
            }
        }
    }

    private fun assertBytes(result: Result<ByteArray, FileError>, expected: ByteArray) {
        assertThat(result).isInstanceOf<Result.Success<ByteArray>>()
        assertThat((result as Result.Success).data.contentEquals(expected)).isTrue()
    }

    @Test
    fun `exactly maxBytes is read in full`() {
        val content = bytes(10)
        assertBytes(readLimited(maxBytes = 10, readChunk = source(content)), content)
    }

    @Test
    fun `one byte over maxBytes is too large`() {
        assertThat(readLimited(maxBytes = 10, readChunk = source(bytes(11))))
            .isEqualTo(Result.Error(FileError.TOO_LARGE))
    }

    @Test
    fun `an empty source gives empty bytes`() {
        assertBytes(readLimited(maxBytes = 10, readChunk = source(ByteArray(0))), ByteArray(0))
    }

    @Test
    fun `chunk boundaries that straddle the limit`() {
        assertThat(readLimited(maxBytes = 9, chunkSize = 4, readChunk = source(bytes(10))))
            .isEqualTo(Result.Error(FileError.TOO_LARGE))

        val nine = bytes(9)
        assertBytes(readLimited(maxBytes = 9, chunkSize = 4, readChunk = source(nine)), nine)
    }

    @Test
    fun `content across many chunks is joined in order`() {
        val content = bytes(1_000)
        assertBytes(readLimited(maxBytes = 1_000, chunkSize = 7, readChunk = source(content)), content)
    }

    @Test
    fun `stops reading as soon as the limit is passed`() {
        var reads = 0
        val result = readLimited(maxBytes = 10, chunkSize = 4, readChunk = source(bytes(1_000)) { reads++ })

        assertThat(result).isEqualTo(Result.Error(FileError.TOO_LARGE))
        assertThat(reads).isLessThanOrEqualTo(3)
    }

    @Test
    fun `a read error is READ_FAILED`() {
        assertThat(readLimited(maxBytes = 10) { throw IllegalStateException("boom") })
            .isEqualTo(Result.Error(FileError.READ_FAILED))
    }

    @Test
    fun `cancellation is rethrown`() {
        assertFailure { readLimited(maxBytes = 10) { throw CancellationException("x") } }
            .isInstanceOf<CancellationException>()
    }
}
