package personal.zaytiri.foodtracker.database.backup

import android.content.Context
import android.database.sqlite.SQLiteOpenHelper
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object BackupManager {

    private const val ZIP_DB_ENTRY = "database/backup.db"
    private const val ZIP_FILES_PREFIX = "files/"

    suspend fun createBackupZip(
        context: Context,
        dbHelper: SQLiteOpenHelper,
        dbName: String,
        targetUri: Uri
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val db = dbHelper.writableDatabase
            db.rawQuery("PRAGMA wal_checkpoint(TRUNCATE)", null).use { it.moveToFirst() }

            val dbFile = context.getDatabasePath(dbName)
            require(dbFile.exists()) { "Database file not found: $dbName" }

            val outputStream = context.contentResolver.openOutputStream(targetUri)
                ?: error("Unable to open output stream for backup location")

            ZipOutputStream(BufferedOutputStream(outputStream)).use { zipOut ->
                zipOut.putNextEntry(ZipEntry(ZIP_DB_ENTRY))
                dbFile.inputStream().use { input ->
                    input.copyTo(zipOut)
                }
                zipOut.closeEntry()

                val filesDir = context.filesDir
                if (filesDir.exists()) {
                    addDirectoryToZip(zipOut, filesDir, filesDir)
                }
            }
        }
    }

    suspend fun restoreBackupZip(
        context: Context,
        dbHelper: SQLiteOpenHelper,
        dbName: String,
        sourceUri: Uri
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val inputStream = context.contentResolver.openInputStream(sourceUri)
                ?: error("Unable to open selected backup file")

            val dbFile = context.getDatabasePath(dbName)
            val walFile = File("${dbFile.path}-wal")
            val shmFile = File("${dbFile.path}-shm")

            dbHelper.close()

            if (walFile.exists()) walFile.delete()
            if (shmFile.exists()) shmFile.delete()

            dbFile.parentFile?.mkdirs()

            val filesDir = context.filesDir
            filesDir.listFiles()?.forEach { it.deleteRecursively() }
            val canonicalFilesDirPath = filesDir.canonicalPath

            var restoredDb = false

            ZipInputStream(BufferedInputStream(inputStream)).use { zipIn ->
                var entry: ZipEntry? = zipIn.nextEntry
                while (entry != null) {
                    if (!entry.isDirectory) {
                        when {
                            entry.name == ZIP_DB_ENTRY -> {
                                dbFile.outputStream().use { out ->
                                    zipIn.copyTo(out)
                                }
                                restoredDb = true
                            }

                            entry.name.startsWith(ZIP_FILES_PREFIX) -> {
                                val relativePath = entry.name.removePrefix(ZIP_FILES_PREFIX)
                                if (relativePath.isNotEmpty()) {
                                    val targetFile = File(filesDir, relativePath)
                                    require(
                                        targetFile.canonicalPath.startsWith(
                                            canonicalFilesDirPath + File.separator
                                        )
                                    ) {
                                        "Invalid zip entry path: ${entry.name}"
                                    }
                                    targetFile.parentFile?.mkdirs()
                                    targetFile.outputStream().use { out ->
                                        zipIn.copyTo(out)
                                    }
                                }
                            }
                        }
                    }
                    zipIn.closeEntry()
                    entry = zipIn.nextEntry
                }
            }

            require(restoredDb) { "Invalid backup archive: database file missing" }
        }
    }

    private fun addDirectoryToZip(
        zipOut: ZipOutputStream,
        rootDir: File,
        currentDir: File
    ) {
        currentDir.listFiles()?.forEach { file ->
            if (file.isDirectory) {
                addDirectoryToZip(zipOut, rootDir, file)
            } else {
                if (file.name == "profileInstalled") return@forEach
                
                val relativePath = file.relativeTo(rootDir).path.replace("\\", "/")
                zipOut.putNextEntry(ZipEntry("$ZIP_FILES_PREFIX$relativePath"))
                file.inputStream().use { input ->
                    input.copyTo(zipOut)
                }
                zipOut.closeEntry()
            }
        }
    }
}