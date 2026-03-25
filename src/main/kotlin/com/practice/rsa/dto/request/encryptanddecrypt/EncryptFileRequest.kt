package com.practice.rsa.dto.request.encryptanddecrypt

import org.springframework.web.multipart.MultipartFile

data class EncryptFileRequest(
    val uploadFile: MultipartFile,
    val username: String
    )