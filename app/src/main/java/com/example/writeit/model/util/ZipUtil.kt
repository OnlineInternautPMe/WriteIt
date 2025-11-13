package com.example.writeit.model.util

import android.content.Context
import com.example.writeit.model.data.Note
import kotlinx.serialization.json.Json
import net.lingala.zip4j.ZipFile
import net.lingala.zip4j.model.ZipParameters
import net.lingala.zip4j.model.enums.AesKeyStrength
import net.lingala.zip4j.model.enums.CompressionLevel
import net.lingala.zip4j.model.enums.CompressionMethod
import net.lingala.zip4j.model.enums.EncryptionMethod
import java.io.File
import java.io.FileOutputStream

object ZipUtil {
    fun createCipheredZipOfFilesInDir(context: Context, dstFile: File, password: CharArray) {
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