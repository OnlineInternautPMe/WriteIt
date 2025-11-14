package com.example.writeit.model.util

import android.content.Context
import com.example.writeit.model.data.Note
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import net.lingala.zip4j.ZipFile
import net.lingala.zip4j.model.ZipParameters
import net.lingala.zip4j.model.enums.AesKeyStrength
import net.lingala.zip4j.model.enums.CompressionLevel
import net.lingala.zip4j.model.enums.CompressionMethod
import net.lingala.zip4j.model.enums.EncryptionMethod
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.Exchanger

object ZipUtil {
    private val exchanger = Channel<CharArray?>()
    private val coroutineScope = CoroutineScope(Dispatchers.IO)

    fun createCipheredZipOfFilesInDir(context: Context, dstFile: File, password: CharArray) {
        coroutineScope.launch {
            runCatching {
                val zipParameters = ZipParameters().apply {
                    compressionMethod = CompressionMethod.DEFLATE
                    compressionLevel = CompressionLevel.NORMAL
                    isEncryptFiles = true
                    encryptionMethod = EncryptionMethod.AES
                    aesKeyStrength = AesKeyStrength.KEY_STRENGTH_256
                }

                val zipFile = ZipFile(dstFile)

                zipFile.setPassword(password)

                context.filesDir?.listFiles()?.mapNotNull { file ->
                    runCatching {
                        if(file.name == "profileInstalled") null
                        else Note.getDecryptedNote(Json.decodeFromString<Note>(file.readText()))
                    }.getOrNull()
                }?.forEach{ note ->
                    println("createCipheredZipOfFilesInDir - Nota")
                    val tmpFile = File(context.cacheDir, note.fileName)
                    FileOutputStream(tmpFile).apply {
                        write(Json.encodeToString(Note.serializer(), note).toByteArray())
                        close()
                    }
                    zipFile.addFile(tmpFile, zipParameters)
                    tmpFile.delete()
                }

                println("createCipheredZipOfFilesInDir - Is file ciphered?: ${zipFile.isEncrypted}")
            }.onFailure {
                System.err.println("createCipheredZipOfFilesInDir - Error: ${it.message}")
            }
        }
    }

    fun sendPasswordForDecipher(password: CharArray) {
        coroutineScope.launch {
            runCatching {
                exchanger.send(password)
            }
        }
    }

    fun cancelImportCipheredZip() {
        coroutineScope.launch {
            runCatching {
                exchanger.tryReceive()
                exchanger.tryReceive()
            }
        }
    }

    fun importCipheredZip(context: Context, srcFile: File, onLoaded: () -> Unit) {
        coroutineScope.launch {
            runCatching {
                val zipFile = ZipFile(srcFile)
                val password = exchanger.receive() ?: return@runCatching
                zipFile.setPassword(password)

                val dstTmpDir = File(context.cacheDir.path, "tmpZip")
                zipFile.extractAll(dstTmpDir.path)
                zipFile.close()
                srcFile.delete()

                dstTmpDir.listFiles()?.mapNotNull { file ->
                    runCatching {
                        if(file.name == "profileInstalled") null
                        else Note.getDecryptedNote(Json.decodeFromString<Note>(file.readText()))
                    }.getOrNull()
                }?.forEach{ note ->
                    println("importCipheredZip - Nota")
                    val toWriteFile = File(context.filesDir, note.fileName)
                    FileOutputStream(toWriteFile).apply {
                        write(Json.encodeToString(Note.serializer(), note).toByteArray())
                        close()
                    }
                    // Delete files in cache
                    File(dstTmpDir, note.fileName).delete()
                }
                dstTmpDir.delete()
                onLoaded()
            }.onFailure {
                System.err.println("importCipheredZip - Error: ${it.message}")
            }
            runCatching {
                srcFile.delete()
            }
        }
    }
}