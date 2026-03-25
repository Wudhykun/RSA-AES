package com.practice.rsa.dto.response

data class GenerateKeyPairResponse(
    val id: Long,
    val username: String,
    val publicKey: String,
    val privateKey: String
)