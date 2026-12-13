package com.example.abiyyu_3tia.data.model

import com.google.gson.annotations.SerializedName

data class Pengguna(
    val id: Long,
    val username: String,
    val nama: String,
    val jenjang: String,
    val role: String,
    val bio: String? = null,
    @SerializedName("auth_id")
    val authId: String? = null,
    val email: String? = null
)
