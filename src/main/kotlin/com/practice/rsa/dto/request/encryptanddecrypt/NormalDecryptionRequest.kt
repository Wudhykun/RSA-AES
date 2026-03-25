package com.practice.rsa.dto.request.encryptanddecrypt

data class NormalDecryptionRequest(
    val encrypted: String,
    val privateKey: String
)