package com.practice.rsa.service

import com.practice.rsa.dto.request.encryptanddecrypt.EncryptFileRequest
import com.practice.rsa.dto.response.encryptanddecrypt.EncryptFileResponse
import com.practice.rsa.repository.RsaRepository
import org.springframework.stereotype.Service
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardOpenOption
import java.security.KeyFactory
import java.security.SecureRandom
import java.security.spec.MGF1ParameterSpec
import java.security.spec.X509EncodedKeySpec
import java.util.Base64
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.OAEPParameterSpec
import javax.crypto.spec.PSource

@Service
class EncryptFileService(var rsaRepository: RsaRepository) {
    fun encryptFile(request: EncryptFileRequest): EncryptFileResponse {
        //create directory and file to store written content
        val dir = Path.of("uploads")
        Files.createDirectories(dir)
        var filePath: Path? = null
        repeat(1) {
            val path = dir.resolve("${UUID.randomUUID()}.enc") //create unique named file
            try {
                //
                Files.newByteChannel(path, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE).use {}
                filePath = path
                return@repeat //continue and end this iteration block
            } catch (_: FileAlreadyExistsException) {
                //collision, try next UUID
            }
        }

        val findUser = rsaRepository.findByUsername(request.username)?: throw IllegalArgumentException("Username not found")
        val pubKey = findUser.publicKey

        val finalPath = requireNotNull(filePath) {"Could not create unique file name"}

        //convert publicKey type: String to type: PublicKey & Generate Public Key
        val keyByte = Base64.getDecoder().decode(pubKey)
        val keySpec = X509EncodedKeySpec(keyByte)
        val keyFactory = KeyFactory.getInstance("RSA")
        val publicKey = keyFactory.generatePublic(keySpec)

        //generate AES Key
        val aesKeyGenerator = KeyGenerator.getInstance("AES")
        aesKeyGenerator.init(256)
        val aesKey = aesKeyGenerator.generateKey()

        //config iv
        val iv = ByteArray(12)
        SecureRandom().nextBytes(iv)

        //encrypt File with AES key
        val aesCipher = Cipher.getInstance("AES/GCM/NoPadding")
        val gcmSpec = GCMParameterSpec(128, iv)
        aesCipher.init(Cipher.ENCRYPT_MODE, aesKey, gcmSpec)
        val encryptedFileByte = aesCipher.doFinal(request.uploadFile.bytes)

        //encrypt encryptedFileByte with RSA & Public key
        val rsaCipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding")
        val oaepParams = OAEPParameterSpec(
            "SHA-256",
            "MGF1",
            MGF1ParameterSpec.SHA256,
            PSource.PSpecified.DEFAULT
        )
        rsaCipher.init(Cipher.ENCRYPT_MODE, publicKey, oaepParams)
        val encryptedKeyByte = rsaCipher.doFinal(aesKey.encoded)

        //write encrypted bytes to file
        Files.write(finalPath, encryptedFileByte, StandardOpenOption.TRUNCATE_EXISTING)

        //build metadata
        val encryptedKey = Base64.getEncoder().encodeToString(encryptedKeyByte)
        val ivBase64 = Base64.getEncoder().encodeToString(iv)
        val fileName = finalPath.toString()
        val originalFileName = request.uploadFile.originalFilename ?: "file"

        return EncryptFileResponse(
            encryptedFilePath= "/rsa/files/$fileName",
            encryptedKey = encryptedKey,
            initializerVector = ivBase64,
            originalFileName = originalFileName
        )
    }
}