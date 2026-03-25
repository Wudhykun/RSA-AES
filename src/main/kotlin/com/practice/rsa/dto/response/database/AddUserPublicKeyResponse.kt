package com.practice.rsa.dto.response.database

data class AddUserPublicKeyResponse(
    val id: Long,
    val username: String,
    val publicKey: String,
)