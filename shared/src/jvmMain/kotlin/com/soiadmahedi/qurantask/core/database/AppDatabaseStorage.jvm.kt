package com.soiadmahedi.qurantask.core.database

import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

actual object AppDatabaseStorage {
    actual fun databaseFilePath(fileName: String): String {
        val baseDir = resolveAppDataDirectory()
        val dbDir = File(baseDir, "db")
        dbDir.mkdirs()
        return File(dbDir, fileName).absolutePath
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
        Files.move(
            tempFile.toPath(),
            target.toPath(),
            StandardCopyOption.REPLACE_EXISTING,
            StandardCopyOption.ATOMIC_MOVE,
        )
    }

    private fun resolveAppDataDirectory(): File {
        val osName = System.getProperty("os.name").orEmpty().lowercase()
        val userHome = System.getProperty("user.home").orEmpty()
        return when {
            osName.contains("win") -> {
                val localAppData = System.getenv("LOCALAPPDATA")
                    ?.takeIf { it.isNotBlank() }
                    ?: "$userHome${File.separator}AppData${File.separator}Local"
                File(localAppData, "QuranTask")
            }
            osName.contains("mac") -> {
                File(userHome, "Library/Application Support/QuranTask")
            }
            else -> {
                val xdgData = System.getenv("XDG_DATA_HOME")
                    ?.takeIf { it.isNotBlank() }
                    ?: "$userHome/.local/share"
                File(xdgData, "QuranTask")
            }
        }
    }
}

