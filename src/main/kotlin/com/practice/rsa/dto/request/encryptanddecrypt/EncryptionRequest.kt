package com.practice.rsa.dto.request.encryptanddecrypt

data class EncryptionRequest(
    val message: String,
    val publicKey: String
)