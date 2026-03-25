package com.practice.rsa.controller

import com.practice.rsa.dto.request.database.AddUserPublicKeyRequest
import com.practice.rsa.dto.request.encryptanddecrypt.NormalDecryptionRequest
import com.practice.rsa.dto.request.encryptanddecrypt.DecryptionRequest
import com.practice.rsa.dto.request.encryptanddecrypt.EncryptionRequest
import com.practice.rsa.dto.request.GenerateKeyPairRequest
import com.practice.rsa.dto.request.signandverify.SignMessageRequest
import com.practice.rsa.dto.request.signandverify.VerifyMessageRequest
import com.practice.rsa.service.RsaService
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/rsa")
class RsaController( val rsaService: RsaService) {
    @PostMapping("/generate-keys")
    fun generateKeyPair(@RequestBody request: GenerateKeyPairRequest) = rsaService.generateKeyPair(request)

    @PostMapping("/generate-with-public-keys")
    fun userWithPublicKey(@RequestBody request: AddUserPublicKeyRequest) = rsaService.addUserWithPublicKey(request)

    @PostMapping("/sign-message")
    fun signMessage(@RequestBody request: SignMessageRequest) = rsaService.signMessage(request)

    @PostMapping("/verify-message")
    fun verifyMessage(@RequestBody request: VerifyMessageRequest) = rsaService.verifyMessage(request)

    @PostMapping("/encrypt-message")
    fun encryptMessage(@RequestBody request: EncryptionRequest) = rsaService.encryptMessage(request)

    @PostMapping("/decrypt-message")
    fun decryptMessage(@RequestBody request: DecryptionRequest) = rsaService.decryptMessage(request)

    @PostMapping("/decrypt")
    fun decryptMessageWithPrivateKeyOnly(@RequestBody request: NormalDecryptionRequest) = rsaService.normalDecryption(request)

    @GetMapping("/list-users")
    fun getAllUsers() = rsaService.getAllUsers()

    @GetMapping("/user/{username}")
    fun getUserByUsername(@PathVariable username: String) = rsaService.getUserByUsername(username)
}