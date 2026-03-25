package com.practice.rsa.dto.request.encryptanddecrypt

import org.springframework.web.multipart.MultipartFile

data class DecryptionRequest(
    val encryptedFilePath: MultipartFile,
    val encrypted: String,
    val privateKey: String,
)