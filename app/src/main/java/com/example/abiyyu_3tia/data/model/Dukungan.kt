package com.example.abiyyu_3tia.data.model

import com.google.gson.annotations.SerializedName

data class Dukungan(
    val id: Long,
    @SerializedName("pertanyaan_id")
    val pertanyaanId: Long,
    val username: String
)

data class DukunganRequest(
    @SerializedName("pertanyaan_id")
    val pertanyaanId: Long,
    val username: String
)
