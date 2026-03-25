package com.practice.rsa.dto.request.encryptanddecrypt

import org.springframework.web.multipart.MultipartFile

data class DecryptFileRequest(
    val encryptedFilePath: MultipartFile,
    val encryptedKey: String,
    val initializerVector: String,
    val privateKey: String
)