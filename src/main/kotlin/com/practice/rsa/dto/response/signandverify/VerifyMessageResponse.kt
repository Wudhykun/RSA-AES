package com.practice.rsa.dto.response.signandverify

data class VerifyMessageResponse(
    val message: String,
    val verification : Boolean
)