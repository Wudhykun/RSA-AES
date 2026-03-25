package com.practice.rsa.dto.request.signandverify

data class VerifyMessageRequest(
    val message: String,
    val cipherText: String,
    val publicKey: String
)