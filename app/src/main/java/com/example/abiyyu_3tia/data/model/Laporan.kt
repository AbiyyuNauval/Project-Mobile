package com.example.abiyyu_3tia.data.model

import com.google.gson.annotations.SerializedName

// Satu baris di tabel mobile.laporan = satu laporan dari user tentang satu pertanyaan atau satu jawaban
data class Laporan(
    val id: Long,
    @SerializedName("pertanyaan_id")
    val pertanyaanId: Long,
    @SerializedName("jawaban_id")
    val jawabanId: Long?,        // null = yang dilaporkan pertanyaannya, ada isi = jawabannya
    val pelapor: String,
    val alasan: String,
    val keterangan: String?,
    val status: String,          // "baru" atau "selesai"
    @SerializedName("created_at")
    val createdAt: String?
)

// Data yang dikirim saat user melaporkan (id, status, dan waktu diisi otomatis oleh Supabase)
data class LaporanRequest(
    @SerializedName("pertanyaan_id")
    val pertanyaanId: Long,
    @SerializedName("jawaban_id")
    val jawabanId: Long?,        // null tidak ikut dikirim oleh Gson, jadi di database tetap kosong
    val pelapor: String,
    val alasan: String,
    val keterangan: String?
)
