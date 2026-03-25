package com.practice.rsa.service

import com.practice.rsa.dto.request.encryptanddecrypt.DecryptFileRequest
import com.practice.rsa.dto.response.encryptanddecrypt.DecryptFileResponse
import org.springframework.stereotype.Service
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardOpenOption
import java.security.KeyFactory
import java.security.spec.MGF1ParameterSpec
import java.security.spec.PKCS8EncodedKeySpec
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.OAEPParameterSpec
import javax.crypto.spec.PSource
import javax.crypto.spec.SecretKeySpec

@Service
class DecryptFileService {
    fun decryptFile(request: DecryptFileRequest): ByteArray {
        //read  encrypted file bytes
        val originalName = request.encryptedFilePath.originalFilename ?: "encrypted.enc"
        val outputName = originalName.removeSuffix(".enc")
        val encryptedFileBytes =  request.encryptedFilePath.bytes

        //rebuild private key to Type: PrivateKey
        val keyByte = Base64.getDecoder().decode(request.privateKey)
        val keySpec = PKCS8EncodedKeySpec(keyByte)
        val keyFactory = KeyFactory.getInstance("RSA")
        val privateKey = keyFactory.generatePrivate(keySpec)

        //decrypt AES using RSA
        val rsaCipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding")
        val oaepParams = OAEPParameterSpec(
            "SHA-256",
            "MGF1",
            MGF1ParameterSpec.SHA256,
            PSource.PSpecified.DEFAULT
        )
        rsaCipher.init(Cipher.DECRYPT_MODE, privateKey, oaepParams)
        val encryptedKeyBase64 = Base64.getDecoder().decode(request.encryptedKey)
        val aesKeyBytes = rsaCipher.doFinal(encryptedKeyBase64)

        //decrypt file with AES/GCM using iv + AES key bytes
        val iv = Base64.getDecoder().decode(request.initializerVector)
        val aesKey = SecretKeySpec(aesKeyBytes, "AES")
        val aesCipher = Cipher.getInstance("AES/GCM/NoPadding")
        val gcmSpec = GCMParameterSpec(128, iv)
        aesCipher.init(Cipher.DECRYPT_MODE, aesKey, gcmSpec)
        val decryptedFileBytes = aesCipher.doFinal(encryptedFileBytes)

        return decryptedFileBytes
    }
}