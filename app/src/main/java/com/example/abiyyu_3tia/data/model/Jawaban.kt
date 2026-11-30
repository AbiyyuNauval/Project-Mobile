package com.example.abiyyu_3tia.data.model

import com.google.gson.annotations.SerializedName

data class Jawaban(
    val id: Long,
    @SerializedName("pertanyaan_id")
    val pertanyaanId: Long,
    val username: String,
    val isi: String,
    @SerializedName("created_at")
    val createdAt: String? = null
)

data class JawabanRequest(
    @SerializedName("pertanyaan_id")
    val pertanyaanId: Long,
    val username: String,
    val isi: String
)
