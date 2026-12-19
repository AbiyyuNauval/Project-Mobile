package com.example.abiyyu_3tia.data.model

import com.google.gson.annotations.SerializedName

data class Pertanyaan(
    val id: Long,
    val username: String,
    val mapel: String,
    val jenjang: String,
    val judul: String,
    val isi: String,
    @SerializedName("created_at")
    val createdAt: String? = null,
    @SerializedName("jawaban_terbaik_id")
    val jawabanTerbaikId: Long? = null,
    @SerializedName("foto_url")
    val fotoUrl: String? = null
)
