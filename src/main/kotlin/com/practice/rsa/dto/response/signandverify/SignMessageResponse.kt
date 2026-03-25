package com.practice.rsa.dto.response.signandverify

data class SignMessageResponse(
    val message: String,
    val sign: String
)