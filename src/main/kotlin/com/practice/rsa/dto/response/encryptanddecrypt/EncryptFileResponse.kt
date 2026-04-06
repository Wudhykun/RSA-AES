package com.practice.rsa.dto.response.encryptanddecrypt

data class EncryptFileResponse(
    val encryptedFilePath: String,
    val encryptedKey: String,
    val initializerVector: String,
    val originalFileName: String
)