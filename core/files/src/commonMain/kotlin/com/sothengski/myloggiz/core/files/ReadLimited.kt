package com.sothengski.myloggiz.core.files

import com.sothengski.myloggiz.core.domain.Result
import kotlinx.coroutines.CancellationException

/** The largest array most platforms can allocate. */
private const val MAX_ARRAY_SIZE = Int.MAX_VALUE - 8

/** [maxBytes] as a byte count an array can hold: negative becomes 0, huge is capped. */
internal fun byteLimit(maxBytes: Long): Int = maxBytes.coerceIn(0, MAX_ARRAY_SIZE.toLong()).toInt()

/**
 * Reads a whole source through [readChunk], refusing it as soon as more than
 * [maxBytes] arrive, so an oversized file is never fully loaded.
 *
 * [readChunk] works like `InputStream.read(buffer, offset, length)`: it writes
 * up to `length` bytes into `buffer` at `offset` and returns how many, or a
 * negative number at the end of the source. Anything it throws, except
 * cancellation, becomes [FileError.READ_FAILED].
 *
 * [sizeHint] is the size the platform reports, if any. When it is right, the
 * bytes are read straight into one array of that size with no extra copy.
 * A wrong hint only costs copies, never a wrong result.
 */
internal fun readLimited(
    maxBytes: Long,
    chunkSize: Int = 8 * 1024,
    sizeHint: Long? = null,
    readChunk: (buffer: ByteArray, offset: Int, length: Int) -> Int,
): Result<ByteArray, FileError> {
    return try {
        val limit = byteLimit(maxBytes)
        val initialCapacity = if (sizeHint != null && sizeHint >= 0) {
            minOf(sizeHint, limit.toLong()).toInt()
        } else {
            minOf(chunkSize, limit)
        }
        var buffer = ByteArray(initialCapacity)
        var size = 0
        val probe = ByteArray(1)
        while (true) {
            if (size == buffer.size) {
                // Full: check for one more byte before growing, so a right
                // hint ends here without a copy.
                val count = readChunk(probe, 0, 1)
                if (count < 0) break
                if (count == 0) continue
                if (size >= limit) return Result.Error(FileError.TOO_LARGE)
                val grown = minOf(limit.toLong(), maxOf(size * 2L, size.toLong() + chunkSize)).toInt()
                buffer = buffer.copyOf(grown)
                buffer[size++] = probe[0]
            } else {
                val count = readChunk(buffer, size, buffer.size - size)
                if (count < 0) break
                size += count
            }
        }
        Result.Success(if (size == buffer.size) buffer else buffer.copyOf(size))
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.Error(FileError.READ_FAILED)
    }
}

/** Wraps the bytes [readLimited] returned as a [PickedFile], or its error as a [PickError] naming [name]. */
internal fun Result<ByteArray, FileError>.toPicked(name: String): Result<PickedFile, PickError> = when (this) {
    is Result.Success -> Result.Success(PickedFile(name, data))
    is Result.Error -> Result.Error(PickError(error, name))
}
