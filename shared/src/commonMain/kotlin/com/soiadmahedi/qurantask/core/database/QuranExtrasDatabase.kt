package com.soiadmahedi.qurantask.core.database

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import qurantask.shared.generated.resources.Res

/**
 * Manages thread-safe initialization and access to the read-only `quran_extras.db`
 * materialized from Compose resources into local application storage.
 */
object QuranExtrasDatabase {
    private const val DB_FILE_NAME = "quran_extras.db"
    private const val DB_RESOURCE_PATH = "files/db/quran_extras.db"
    private const val EXPECTED_DB_BYTES = 41_467_904L

    private val initMutex = Mutex()
    private val queryMutex = Mutex()
    private var connection: SQLiteConnection? = null

    /**
     * Executes [block] against an open [SQLiteConnection] to `quran_extras.db` on [Dispatchers.IO].
     */
    suspend fun <T> withConnection(block: (SQLiteConnection) -> T): T {
        val conn = getOrOpenConnection()
        return queryMutex.withLock {
            withContext(Dispatchers.IO) {
                block(conn)
            }
        }
    }

    private suspend fun getOrOpenConnection(): SQLiteConnection {
        connection?.let { return it }
        return initMutex.withLock {
            connection?.let { return it }
            val opened = withContext(Dispatchers.IO) {
                val path = AppDatabaseStorage.databaseFilePath(DB_FILE_NAME)
                val existingSize = AppDatabaseStorage.fileSizeOrNull(path)
                if (existingSize != EXPECTED_DB_BYTES) {
                    val bytes = Res.readBytes(DB_RESOURCE_PATH)
                    AppDatabaseStorage.writeBytesAtomically(path, bytes)
                }
                BundledSQLiteDriver().open(path)
            }
            connection = opened
            opened
        }
    }
}

