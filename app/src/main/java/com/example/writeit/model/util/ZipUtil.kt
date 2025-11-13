package com.example.writeit.model.util

import android.content.Context
import com.example.writeit.model.data.Note
import kotlinx.serialization.json.Json
import net.lingala.zip4j.ZipFile
import java.io.File;
import net.lingala.zip4j.model.ZipParameters;
import net.lingala.zip4j.model.enums.AesKeyStrength
import net.lingala.zip4j.model.enums.CompressionLevel
import net.lingala.zip4j.model.enums.CompressionMethod
import net.lingala.zip4j.model.enums.EncryptionMethod
import java.io.ByteArrayInputStream
import java.io.FileOutputStream
import java.io.InputStream

object ZipUtil {
    fun createCipheredZipOfFilesInDir(context: Context) {
        runCatching {
            val zipParameters = ZipParameters().apply {
                compressionMethod = CompressionMethod.DEFLATE
                compressionLevel = CompressionLevel.NORMAL
                isEncryptFiles = true
                encryptionMethod = EncryptionMethod.AES
                aesKeyStrength = AesKeyStrength.KEY_STRENGTH_256
            }

            val dstFile = File(context.cacheDir, "notes.zip")
            val zipFile = ZipFile(dstFile)

            zipFile.setPassword("trial".toCharArray())

            context.filesDir?.listFiles()?.mapNotNull { file ->
                if(file.name == "profileInstalled") null
                else Note.getDecryptedNote(Json.decodeFromString<Note>(file.readText()))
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