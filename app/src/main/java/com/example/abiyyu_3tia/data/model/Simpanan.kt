package com.example.abiyyu_3tia.data.model

import com.google.gson.annotations.SerializedName

// Satu baris di tabel mobile.simpanan = satu pertanyaan yang disimpan (bookmark) oleh satu user
data class Simpanan(
    val id: Long,
    @SerializedName("pertanyaan_id")
    val pertanyaanId: Long,
    val username: String
)

// Data yang dikirim saat menyimpan pertanyaan (id dan waktu dibuat otomatis oleh Supabase)
data class SimpananRequest(
    @SerializedName("pertanyaan_id")
    val pertanyaanId: Long,
    val username: String
)
