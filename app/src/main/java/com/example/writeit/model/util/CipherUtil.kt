package com.example.writeit.model.util

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.IvParameterSpec
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

object CipherUtil {
    private const val KEYSTORE_NAME = "AndroidKeyStore"
    private const val SECRET_KEY_SIZE = 256
    private const val SECRET_KEY_ALIAS = "CheBoludoPelotudo"
    private const val SECRET_KEY_PADDING_NAME = "AES/CBC/PKCS7PADDING"

    private fun getEncryptSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE_NAME).apply { load(null) }
        return if (keyStore.containsAlias(SECRET_KEY_ALIAS)) {
            keyStore.getKey(SECRET_KEY_ALIAS, null) as SecretKey
        } else {
            val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_NAME)
            val keyGenParameterSpec = KeyGenParameterSpec.Builder(
                SECRET_KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            ).run {
                setBlockModes("CBC")
                setEncryptionPaddings("PKCS7Padding")
                setRandomizedEncryptionRequired(false)
                setUserAuthenticationRequired(false)
                setKeySize(SECRET_KEY_SIZE)
                build()
            }
            keyGenerator.init(keyGenParameterSpec)
            val secretKey = keyGenerator.generateKey()
            secretKey
        }
    }

    fun encrypt(data: ByteArray, padding: String = SECRET_KEY_PADDING_NAME): String? {
        return runCatching {
            val secretKey: SecretKey = getEncryptSecretKey()
            val cipher = Cipher.getInstance(padding)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)
            val encryptedData = cipher.doFinal(data)
            val iv = cipher.iv
            return "${Base64.encode(iv)}#${Base64.encode(encryptedData)}"
        }.onFailure {
            System.err.println("encrypt - Error: ${it.message}")
        }.getOrNull()
    }

    fun decrypt(encryptedDataString: String, padding: String = SECRET_KEY_PADDING_NAME): ByteArray? {
        return runCatching {
            val secretKey: SecretKey = getEncryptSecretKey()
            val iv: ByteArray = Base64.decode(encryptedDataString.split("#")[0])
            val encryptedData: ByteArray = Base64.decode(encryptedDataString.split("#")[1])
            val cipher = Cipher.getInstance(padding)
            val ivParameterSpec = IvParameterSpec(iv)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivParameterSpec)
            cipher.doFinal(encryptedData)
        }.onFailure {
            System.err.println("decrypt - Error: ${it.message}")
        }.getOrNull()
    }
}