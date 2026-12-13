package com.example.abiyyu_3tia.data.model

import com.google.gson.annotations.SerializedName

data class SesiAuth(
    @SerializedName("access_token")
    val accessToken: String? = null,
    val user: AuthUser? = null,
    val id: String? = null
)

data class AuthUser(
    val id: String,
    val email: String? = null
)

data class AuthRequest(
    val email: String,
    val password: String
)

data class IdTokenRequest(
    val provider: String,
    @SerializedName("id_token")
    val idToken: String,
    val nonce: String
)
