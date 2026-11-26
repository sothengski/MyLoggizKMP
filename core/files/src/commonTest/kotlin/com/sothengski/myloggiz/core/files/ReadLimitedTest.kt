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

    /**
     * Serves [content] like `InputStream.read(buffer, offset, length)`, then -1.
     * Records how many bytes it handed out and the length of every request.
     */
    private class Source(private val content: ByteArray) {
        var served = 0
        val requestedLengths = mutableListOf<Int>()

        val read: (ByteArray, Int, Int) -> Int = { buffer, offset, length ->
            requestedLengths += length
            if (served >= content.size) {
                -1
            } else {
                val count = minOf(length, content.size - served)
                content.copyInto(buffer, offset, served, served + count)
                served += count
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
        assertBytes(readLimited(maxBytes = 10, readChunk = Source(content).read), content)
    }

    @Test
    fun `one byte over maxBytes is too large`() {
        assertThat(readLimited(maxBytes = 10, readChunk = Source(bytes(11)).read))
            .isEqualTo(Result.Error(FileError.TOO_LARGE))
    }

    @Test
    fun `an empty source gives empty bytes`() {
        assertBytes(readLimited(maxBytes = 10, readChunk = Source(ByteArray(0)).read), ByteArray(0))
    }

    @Test
    fun `chunk boundaries that straddle the limit`() {
        assertThat(readLimited(maxBytes = 9, chunkSize = 4, readChunk = Source(bytes(10)).read))
            .isEqualTo(Result.Error(FileError.TOO_LARGE))

        val nine = bytes(9)
        assertBytes(readLimited(maxBytes = 9, chunkSize = 4, readChunk = Source(nine).read), nine)
    }

    @Test
    fun `content across many chunks is joined in order`() {
        val content = bytes(1_000)
        assertBytes(readLimited(maxBytes = 1_000, chunkSize = 7, readChunk = Source(content).read), content)
    }

    @Test
    fun `stops reading as soon as the limit is passed`() {
        val source = Source(bytes(1_000))
        val result = readLimited(maxBytes = 10, chunkSize = 4, readChunk = source.read)

        assertThat(result).isEqualTo(Result.Error(FileError.TOO_LARGE))
        assertThat(source.served).isLessThanOrEqualTo(11)
    }

    @Test
    fun `a correct size hint is read into one buffer of that size`() {
        val content = bytes(1_000)
        val source = Source(content)

        assertBytes(readLimited(maxBytes = 5_000, chunkSize = 4, sizeHint = 1_000, readChunk = source.read), content)
        assertThat(source.requestedLengths.first()).isEqualTo(1_000)
    }

    @Test
    fun `a wrong size hint still gives the whole content`() {
        val content = bytes(100)
        assertBytes(readLimited(maxBytes = 1_000, chunkSize = 4, sizeHint = 3, readChunk = Source(content).read), content)
        assertBytes(readLimited(maxBytes = 1_000, chunkSize = 4, sizeHint = 900, readChunk = Source(content).read), content)
        assertBytes(readLimited(maxBytes = 1_000, chunkSize = 4, sizeHint = -1, readChunk = Source(content).read), content)
    }

    @Test
    fun `a size hint above the limit never allocates past the limit`() {
        val source = Source(bytes(11))

        assertThat(readLimited(maxBytes = 10, sizeHint = Long.MAX_VALUE, readChunk = source.read))
            .isEqualTo(Result.Error(FileError.TOO_LARGE))
        assertThat(source.requestedLengths.first()).isLessThanOrEqualTo(10)
    }

    @Test
    fun `a negative maxBytes allows only an empty source`() {
        assertBytes(readLimited(maxBytes = -5, readChunk = Source(ByteArray(0)).read), ByteArray(0))
        assertThat(readLimited(maxBytes = -5, readChunk = Source(bytes(1)).read))
            .isEqualTo(Result.Error(FileError.TOO_LARGE))
    }

    @Test
    fun `the byte limit is capped to the largest possible array`() {
        assertThat(byteLimit(Long.MAX_VALUE)).isEqualTo(Int.MAX_VALUE - 8)
        assertThat(byteLimit(Int.MAX_VALUE.toLong() + 1)).isEqualTo(Int.MAX_VALUE - 8)
        assertThat(byteLimit(1_048_576)).isEqualTo(1_048_576)
        assertThat(byteLimit(-5)).isEqualTo(0)
    }

    @Test
    fun `a read error is READ_FAILED`() {
        assertThat(readLimited(maxBytes = 10) { _, _, _ -> throw IllegalStateException("boom") })
            .isEqualTo(Result.Error(FileError.READ_FAILED))
    }

    @Test
    fun `cancellation is rethrown`() {
        assertFailure { readLimited(maxBytes = 10) { _, _, _ -> throw CancellationException("x") } }
            .isInstanceOf<CancellationException>()
    }
}
