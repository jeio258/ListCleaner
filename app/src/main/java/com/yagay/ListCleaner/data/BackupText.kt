package com.yagay.ListCleaner.data

import android.content.Context
import android.net.Uri
import java.io.IOException
import java.io.InputStreamReader
import java.io.Reader

/** Raised when a backup document exceeds [RuleRepository.MAX_BACKUP_CHARS]. */
internal class BackupTooLargeException : IllegalArgumentException("Backup file is too large")

/**
 * Reads a backup document with a hard character cap. The cap bounds allocations even when the
 * document provider cannot report a file size. Stream failures surface as [IOException], while
 * an oversized document throws [BackupTooLargeException] so callers can show a specific message.
 */
internal fun readBackupText(context: Context, uri: Uri): String {
    val stream = context.contentResolver.openInputStream(uri)
        ?: throw IOException("Unable to open backup")
    return stream.use { input ->
        InputStreamReader(input, Charsets.UTF_8).use { reader ->
            reader.readBackupText(RuleRepository.MAX_BACKUP_CHARS)
        }
    }
}

/** Bound allocations even when the document provider cannot report a file size. */
internal fun Reader.readBackupText(
    limit: Int = RuleRepository.MAX_BACKUP_CHARS,
): String {
    val text = StringBuilder()
    val buffer = CharArray(8192)
    while (true) {
        val count = read(buffer)
        if (count < 0) return text.toString()
        if (count > limit - text.length) throw BackupTooLargeException()
        text.append(buffer, 0, count)
    }
}
