package com.practice.rsa.mapper

import com.practice.rsa.dto.request.database.AddUserPublicKeyRequest
import com.practice.rsa.dto.request.GenerateKeyPairRequest
import com.practice.rsa.model.User

//fun GenerateKeyPairRequest.toUser(publicKey: String): User {
//    return User(
//        username = username,
//        publicKey = publicKey,
//    )
//}

fun GenerateKeyPairRequest.toUser(publicKey: String) = User(
        username = username,
        publicKey = publicKey,
    )

fun AddUserPublicKeyRequest.toUser(): User = User(
    username = username,
    publicKey = publicKey,
)