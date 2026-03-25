package com.practice.rsa.dto.request.signandverify

data class SignMessageRequest(
    val message: String,
    val privateKey: String
)