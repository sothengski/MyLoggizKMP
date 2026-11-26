package com.sothengski.myloggiz.core.files

import com.sothengski.myloggiz.core.domain.Result
import kotlinx.coroutines.CancellationException

/**
 * Reads a whole source through [readChunk], refusing it as soon as more than
 * [maxBytes] arrive, so an oversized file is never fully loaded.
 *
 * [readChunk] fills the buffer from its start and returns how many bytes it
 * read, or a negative number at the end of the source. Anything it throws,
 * except cancellation, becomes [FileError.READ_FAILED].
 */
internal fun readLimited(
    maxBytes: Long,
    chunkSize: Int = 8 * 1024,
    readChunk: (buffer: ByteArray) -> Int,
): Result<ByteArray, FileError> {
    return try {
        val chunks = mutableListOf<ByteArray>()
        var total = 0L
        val buffer = ByteArray(chunkSize)
        while (true) {
            val count = readChunk(buffer)
            if (count < 0) break
            total += count
            if (total > maxBytes) return Result.Error(FileError.TOO_LARGE)
            if (count > 0) chunks += buffer.copyOf(count)
        }
        val bytes = ByteArray(total.toInt())
        var offset = 0
        chunks.forEach {
            it.copyInto(bytes, offset)
            offset += it.size
        }
        Result.Success(bytes)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.Error(FileError.READ_FAILED)
    }
}
