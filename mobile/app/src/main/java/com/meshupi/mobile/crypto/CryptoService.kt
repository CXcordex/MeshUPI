package com.meshupi.mobile.crypto

import android.util.Base64
import java.nio.ByteBuffer
import java.security.KeyFactory
import java.security.PublicKey
import java.security.SecureRandom
import java.security.spec.X509EncodedKeySpec
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.spec.GCMParameterSpec

object CryptoService {

    private const val RSA_ALGORITHM = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding"
    private const val AES_ALGORITHM = "AES/GCM/NoPadding"
    private const val GCM_TAG_LENGTH_BIT = 128
    private const val GCM_IV_LENGTH_BYTE = 12

    fun parsePublicKey(base64Key: String): PublicKey {
        val cleanKey = base64Key
            .replace("-----BEGIN PUBLIC KEY-----", "")
            .replace("-----END PUBLIC KEY-----", "")
            .replace("\\s+".toRegex(), "")
        
        val keyBytes = Base64.decode(cleanKey, Base64.DEFAULT)
        val spec = X509EncodedKeySpec(keyBytes)
        val kf = KeyFactory.getInstance("RSA")
        return kf.generatePublic(spec)
    }

    fun encryptPayload(jsonPayload: String, serverPublicKey: PublicKey): String {
        // 1. Generate random AES-256 key
        val keyGen = KeyGenerator.getInstance("AES")
        keyGen.init(256)
        val aesKey = keyGen.generateKey()

        // 2. Generate random IV (12 bytes for GCM)
        val iv = ByteArray(GCM_IV_LENGTH_BYTE)
        SecureRandom().nextBytes(iv)

        // 3. Encrypt the payload using AES-GCM
        val aesCipher = Cipher.getInstance(AES_ALGORITHM)
        val gcmSpec = GCMParameterSpec(GCM_TAG_LENGTH_BIT, iv)
        aesCipher.init(Cipher.ENCRYPT_MODE, aesKey, gcmSpec)
        val aesCiphertext = aesCipher.doFinal(jsonPayload.toByteArray(Charsets.UTF_8))

        // 4. Encrypt the AES key using RSA-OAEP
        val rsaCipher = Cipher.getInstance(RSA_ALGORITHM)
        rsaCipher.init(Cipher.ENCRYPT_MODE, serverPublicKey)
        val encryptedAesKey = rsaCipher.doFinal(aesKey.encoded)

        // 5. Concatenate [Encrypted AES Key] + [IV] + [AES Ciphertext + Tag]
        val buffer = ByteBuffer.allocate(encryptedAesKey.size + iv.size + aesCiphertext.size)
        buffer.put(encryptedAesKey)
        buffer.put(iv)
        buffer.put(aesCiphertext)

        return Base64.encodeToString(buffer.array(), Base64.NO_WRAP)
    }
}
