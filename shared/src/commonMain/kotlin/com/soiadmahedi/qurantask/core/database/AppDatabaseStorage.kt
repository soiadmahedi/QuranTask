package com.soiadmahedi.qurantask.core.database

/**
 * Platform-specific file operations used to materialize bundled SQLite databases
 * from Compose resources into writable local application storage.
 */
expect object AppDatabaseStorage {
    /**
     * Returns the absolute file path where [fileName] should be stored on this platform.
     */
    fun databaseFilePath(fileName: String): String

    /**
     * Returns the byte size of the file at [path], or `null` if it does not exist.
     */
    fun fileSizeOrNull(path: String): Long?

    /**
     * Writes [bytes] atomically to [path] using a temporary file and rename.
     */
    fun writeBytesAtomically(path: String, bytes: ByteArray)
}

