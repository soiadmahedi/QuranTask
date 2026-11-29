package com.soiadmahedi.qurantask.core.database

import android.content.Context
import java.io.File

actual object AppDatabaseStorage {
    private var appContext: Context? = null

    /**
     * Initializes the Android application context required to resolve database storage paths.
     */
    fun init(context: Context) {
        appContext = context.applicationContext
    }

    actual fun databaseFilePath(fileName: String): String {
        val ctx = checkNotNull(appContext) {
            "AppDatabaseStorage.init(context) must be called before accessing databases on Android."
        }
        val dbFile = ctx.getDatabasePath(fileName)
        dbFile.parentFile?.mkdirs()
        return dbFile.absolutePath
    }

    actual fun fileSizeOrNull(path: String): Long? {
        val file = File(path)
        return if (file.isFile) file.length() else null
    }

    actual fun writeBytesAtomically(path: String, bytes: ByteArray) {
        val target = File(path)
        target.parentFile?.mkdirs()
        val tempFile = File(target.parentFile, "${target.name}.tmp")
        tempFile.writeBytes(bytes)
        if (target.exists() && !target.delete()) {
            tempFile.delete()
            error("Unable to replace existing database file: $path")
        }
        if (!tempFile.renameTo(target)) {
            tempFile.copyTo(target, overwrite = true)
            tempFile.delete()
        }
    }
}

