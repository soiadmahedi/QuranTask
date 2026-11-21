package com.soiadmahedi.qurantask.core.database

import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Manages the read-write local `user_data.db` for persisted app preferences,
 * per-Ayah reading progress across tracks (Arabic/Bangla/English), and daily/monthly logs.
 */
object UserDatabase {
    private const val DB_FILE_NAME = "user_data.db"

    private val initMutex = Mutex()
    private val queryMutex = Mutex()
    private var connection: SQLiteConnection? = null

    suspend fun <T> withConnection(block: (SQLiteConnection) -> T): T {
        val conn = getOrOpenConnection()
        return queryMutex.withLock {
            withContext(Dispatchers.IO) {
                block(conn)
            }
        }
    }

    /**
     * Creates all `user_data.db` tables and indexes if missing.
     * Public for isolated unit tests running against temporary databases.
     */
    fun ensureSchema(conn: SQLiteConnection) {
        val statements = listOf(
            """
            CREATE TABLE IF NOT EXISTS app_preferences (
                key TEXT NOT NULL PRIMARY KEY,
                value TEXT NOT NULL
            )
            """.trimIndent(),
            """
            CREATE TABLE IF NOT EXISTS ayah_reading_progress (
                track TEXT NOT NULL,
                ayah_id INTEGER NOT NULL,
                surah_no INTEGER NOT NULL,
                ayah_no INTEGER NOT NULL,
                completed_at_epoch_ms INTEGER NOT NULL,
                completed_date TEXT NOT NULL,
                PRIMARY KEY (track, ayah_id)
            )
            """.trimIndent(),
            """
            CREATE INDEX IF NOT EXISTS idx_progress_track_surah
                ON ayah_reading_progress (track, surah_no)
            """.trimIndent(),
            """
            CREATE INDEX IF NOT EXISTS idx_progress_date_track
                ON ayah_reading_progress (completed_date, track)
            """.trimIndent(),
            """
            CREATE TABLE IF NOT EXISTS daily_reading_logs (
                log_date TEXT NOT NULL,
                track TEXT NOT NULL,
                ayahs_read INTEGER NOT NULL DEFAULT 0,
                updated_at_epoch_ms INTEGER NOT NULL,
                PRIMARY KEY (log_date, track)
            )
            """.trimIndent(),
        )
        for (sql in statements) {
            executeSql(conn, sql)
        }
    }

    fun executeSql(conn: SQLiteConnection, sql: String) {
        val stmt = conn.prepare(sql)
        try {
            stmt.step()
        } finally {
            stmt.close()
        }
    }

    private suspend fun getOrOpenConnection(): SQLiteConnection {
        connection?.let { return it }
        return initMutex.withLock {
            connection?.let { return it }
            val opened = withContext(Dispatchers.IO) {
                val path = AppDatabaseStorage.databaseFilePath(DB_FILE_NAME)
                val conn = BundledSQLiteDriver().open(path)
                ensureSchema(conn)
                conn
            }
            connection = opened
            opened
        }
    }
}
