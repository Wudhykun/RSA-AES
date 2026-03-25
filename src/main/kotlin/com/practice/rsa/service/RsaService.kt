package com.practice.rsa.service

import com.practice.rsa.dto.request.database.AddUserPublicKeyRequest
import com.practice.rsa.dto.request.encryptanddecrypt.NormalDecryptionRequest
import com.practice.rsa.dto.request.encryptanddecrypt.DecryptionRequest
import com.practice.rsa.dto.request.encryptanddecrypt.EncryptionRequest
import com.practice.rsa.dto.request.GenerateKeyPairRequest
import com.practice.rsa.dto.request.signandverify.SignMessageRequest
import com.practice.rsa.dto.request.signandverify.VerifyMessageRequest
import com.practice.rsa.dto.response.database.AddUserPublicKeyResponse
import com.practice.rsa.dto.response.encryptanddecrypt.NormalDecryptionResponse
import com.practice.rsa.dto.response.encryptanddecrypt.DecryptionResponse
import com.practice.rsa.dto.response.encryptanddecrypt.EncryptionResponse
import com.practice.rsa.dto.response.GenerateKeyPairResponse
import com.practice.rsa.dto.response.signandverify.SignMessageResponse
import com.practice.rsa.dto.response.signandverify.VerifyMessageResponse
import com.practice.rsa.validation.DuplicateUsernameException
import com.practice.rsa.mapper.toUser
import com.practice.rsa.model.User
import com.practice.rsa.repository.RsaRepository
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.PrivateKey
import java.security.SecureRandom
import java.security.Signature
import java.security.spec.MGF1ParameterSpec
import java.security.spec.PKCS8EncodedKeySpec
import java.security.spec.X509EncodedKeySpec
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.OAEPParameterSpec
import javax.crypto.spec.PSource
import javax.crypto.spec.SecretKeySpec

@Service
class RsaService(var rsaRepository: RsaRepository) {
    fun generateKeyPair(request: GenerateKeyPairRequest): GenerateKeyPairResponse {
        val checker = rsaRepository.existsByUsername(request.username)
        if (checker) {
            throw DuplicateUsernameException("Username '${request.username}' is already taken")
        }

        //start engine, config, generate key pairs
        val keyPairGenerator = KeyPairGenerator.getInstance("RSA")
        keyPairGenerator.initialize(2048)
        val keyPair = keyPairGenerator.generateKeyPair()

        //split key pairs into private and public key
        val publicKey = Base64.getEncoder().encodeToString(keyPair.public.encoded)
        val privateKey = Base64.getEncoder().encodeToString(keyPair.private.encoded)

//       another way of inserting data into User in Service
//        val user = User(
//            username = request.username,
//            publicKey = publicKey,
//        )

        val user = request.toUser(publicKey)

         val result = rsaRepository.save(user)

        return GenerateKeyPairResponse(
            id  = result.id,
            username = result.username,
            publicKey = result.publicKey,
            privateKey = privateKey
        )
    }

    fun addUserWithPublicKey(request: AddUserPublicKeyRequest): AddUserPublicKeyResponse {
        val checker = rsaRepository.existsByUsername(request.username)
        if (checker) {
            throw DuplicateUsernameException("Username '${request.username}' is already taken")
        }

        val result = rsaRepository.save(request.toUser())

        return AddUserPublicKeyResponse(
            id = result.id,
            username = result.username,
            publicKey = result.publicKey
        )
    }

    fun signMessage(request: SignMessageRequest): SignMessageResponse {
        val keyBytes = Base64.getDecoder().decode(request.privateKey)
        val keySpec = PKCS8EncodedKeySpec(keyBytes)
        val keyFactory = KeyFactory.getInstance("RSA")
        val privateKey = keyFactory.generatePrivate(keySpec)

        val signature = Signature.getInstance("SHA256withRSA")
        signature.initSign(privateKey)
        signature.update(request.message.toByteArray(Charsets.UTF_8))
        val sign = signature.sign()
        val result = Base64.getEncoder().encodeToString(sign)
        return SignMessageResponse(message = request.message, sign = result)
    }

    fun verifyMessage(request: VerifyMessageRequest): VerifyMessageResponse {
        val keyBytes = Base64.getDecoder().decode(request.publicKey)
        val keySpec = X509EncodedKeySpec(keyBytes)
        val keyFactory = KeyFactory.getInstance("RSA")
        val publicKey = keyFactory.generatePublic(keySpec)

        val signature = Signature.getInstance("SHA256withRSA")
        signature.initVerify(publicKey)
        signature.update(request.message.toByteArray(Charsets.UTF_8))
        val verify = signature.verify(Base64.getDecoder().decode(request.cipherText))
        return VerifyMessageResponse(message = request.message, verification = verify)
    }

    fun encryptMessage(request: EncryptionRequest): EncryptionResponse {
        //convert request.publicKey to raw key bytes.
        val keyBytes = Base64.getDecoder().decode(request.publicKey)
        //java needs a key spec object to reconstruct a public key.
        val keySpec = X509EncodedKeySpec(keyBytes)
        //get a factory that knows how to build RSA key objects.
        val keyFactory = KeyFactory.getInstance("RSA")
        //convert key spec into a real PublicKey
        val publicKey = keyFactory.generatePublic(keySpec)

        val aesKeyGenerator = KeyGenerator.getInstance("AES")
        aesKeyGenerator.init(256)
        val aesKey = aesKeyGenerator.generateKey()

        val iv = ByteArray(12)
        SecureRandom().nextBytes(iv)

        val aesCipher = Cipher.getInstance("AES/GCM/NoPadding")
        val gcmSpec = GCMParameterSpec(128, iv)
        aesCipher.init(Cipher.ENCRYPT_MODE, aesKey, gcmSpec)
        val encryptedMessageBytes = aesCipher.doFinal(request.message.toByteArray(Charsets.UTF_8))

        val rsaCipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding")
        rsaCipher.init(Cipher.ENCRYPT_MODE, publicKey)
        val encryptedKeyBytes = rsaCipher.doFinal(aesKey.encoded)
        val encryptedMessage = Base64.getEncoder().encodeToString(encryptedMessageBytes)
        val encryptedKey = Base64.getEncoder().encodeToString(encryptedKeyBytes)
        val initializerVector = Base64.getEncoder().encodeToString(iv)

        return EncryptionResponse(
            encrypted = "$encryptedMessage.$encryptedKey.$initializerVector"
        )
    }


    fun decryptMessage(request: DecryptionRequest): DecryptionResponse {
        val keyBytes = Base64.getDecoder().decode(request.privateKey)
        val keySpec = PKCS8EncodedKeySpec(keyBytes)
        val keyFactory = KeyFactory.getInstance("RSA")
        val privateKey = keyFactory.generatePrivate(keySpec)

        val part = request.encrypted.split(".")

        val convert = NormalDecryptionRequest(encrypted = request.encrypted, privateKey = request.privateKey)

        if (part.size != 3) {
            val value = normalDecryption(convert)
            return DecryptionResponse(decryptedMessage = value.decryptedMessage)
        }

        val encryptedMessage = part[0]
        val encryptedKey = part[1]
        val ivRequest = part[2]

        val rsaCipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding")
        rsaCipher.init(Cipher.DECRYPT_MODE, privateKey)
        val aesKeyBytes = rsaCipher.doFinal(Base64.getDecoder().decode(encryptedKey))
        val aesKey = SecretKeySpec(aesKeyBytes, "AES")

        val iv = Base64.getDecoder().decode(ivRequest)
        val aesCipher = Cipher.getInstance("AES/GCM/NoPadding")
        val gcmSpec = GCMParameterSpec(128, iv)
        aesCipher.init(Cipher.DECRYPT_MODE, aesKey, gcmSpec)

        val decryptedBytes = aesCipher.doFinal(Base64.getDecoder().decode(encryptedMessage))
        val result = String(decryptedBytes, Charsets.UTF_8)

        return DecryptionResponse(decryptedMessage = result)
    }

    fun normalDecryption(request: NormalDecryptionRequest): NormalDecryptionResponse {
        val keyBytes = Base64.getDecoder().decode(request.privateKey)
        val keySpec = PKCS8EncodedKeySpec(keyBytes)
        val keyFactory = KeyFactory.getInstance("RSA")
        val privateKey = keyFactory.generatePrivate(keySpec)

        val cipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding")
        val oaepParams = OAEPParameterSpec(
            "SHA-256",
            "MGF1",
            MGF1ParameterSpec.SHA256,
            PSource.PSpecified.DEFAULT
        )
        cipher.init(Cipher.DECRYPT_MODE, privateKey,oaepParams)
        val decryptedMessage = cipher.doFinal(Base64.getDecoder().decode(request.encrypted))
        val result = String(decryptedMessage, Charsets.UTF_8)
        return NormalDecryptionResponse(result)
    }

    fun getAllUsers() = rsaRepository.findAll()

    fun getUserByUsername(username: String): User {
        return rsaRepository.findByUsername(username) ?:
        throw ResponseStatusException(HttpStatus.NOT_FOUND, "User '$username' not found")
    }
}