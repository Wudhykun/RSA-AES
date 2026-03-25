package com.practice.rsa.dto.request.database

data class AddUserPublicKeyRequest(
    val username: String,
    val publicKey: String
)