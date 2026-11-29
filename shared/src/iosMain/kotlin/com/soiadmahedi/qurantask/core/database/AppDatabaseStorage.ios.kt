package com.soiadmahedi.qurantask.core.database

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileSize
import platform.Foundation.NSNumber
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask
import platform.Foundation.create
import platform.Foundation.writeToFile

@OptIn(ExperimentalForeignApi::class)
actual object AppDatabaseStorage {
    actual fun databaseFilePath(fileName: String): String {
        val paths = NSSearchPathForDirectoriesInDomains(
            NSApplicationSupportDirectory,
            NSUserDomainMask,
            true,
        )
        val supportDir = paths.firstOrNull() as? String
            ?: error("Unable to resolve iOS Application Support directory.")
        val dbDir = "$supportDir/QuranTask/db"
        NSFileManager.defaultManager.createDirectoryAtPath(
            path = dbDir,
            withIntermediateDirectories = true,
            attributes = null,
            error = null,
        )
        return "$dbDir/$fileName"
    }

    actual fun fileSizeOrNull(path: String): Long? {
        val fileManager = NSFileManager.defaultManager
        if (!fileManager.fileExistsAtPath(path)) return null
        val attributes = fileManager.attributesOfItemAtPath(path, error = null) ?: return null
        val size = attributes[NSFileSize] as? NSNumber ?: return null
        return size.longLongValue
    }

    actual fun writeBytesAtomically(path: String, bytes: ByteArray) {
        val nsData = if (bytes.isEmpty()) {
            NSData.create(bytes = null, length = 0uL)
        } else {
            bytes.usePinned { pinned ->
                NSData.create(
                    bytes = pinned.addressOf(0),
                    length = bytes.size.toULong(),
                )
            }
        }
        val success = nsData.writeToFile(path, atomically = true)
        if (!success) {
            error("Failed to write database file atomically to $path")
        }
    }
}

