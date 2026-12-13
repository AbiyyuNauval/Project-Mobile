package com.example.abiyyu_3tia.data

import com.example.abiyyu_3tia.data.api.RetrofitClient
import com.example.abiyyu_3tia.data.model.Dukungan
import com.example.abiyyu_3tia.data.model.Jawaban
import com.example.abiyyu_3tia.data.model.Pertanyaan

data class DataForum(
    val pertanyaan: List<Pertanyaan>,
    val jawaban: List<Jawaban>,
    val dukungan: List<Dukungan>
) {
    private val jumlahPerPertanyaan = jawaban.groupingBy { it.pertanyaanId }.eachCount()
    private val semuaIdJawaban = jawaban.map { it.id }.toSet()
    private val dukunganPerPertanyaan = dukungan.groupingBy { it.pertanyaanId }.eachCount()

    fun jumlahJawaban(pertanyaanId: Long): Int = jumlahPerPertanyaan[pertanyaanId] ?: 0

    fun jumlahDukungan(pertanyaanId: Long): Int = dukunganPerPertanyaan[pertanyaanId] ?: 0

    fun sudahDukung(pertanyaanId: Long, username: String): Boolean =
        dukungan.any { it.pertanyaanId == pertanyaanId && it.username == username }

    fun adaTerbaik(data: Pertanyaan): Boolean =
        data.jawabanTerbaikId != null && data.jawabanTerbaikId in semuaIdJawaban

    companion object {
        suspend fun muat(): DataForum {
            val pertanyaan = RetrofitClient.pertanyaanService.getPertanyaan(RetrofitClient.API_KEY)
            val jawaban = RetrofitClient.jawabanService.getSemuaJawaban(RetrofitClient.API_KEY)
            val dukungan = RetrofitClient.dukunganService.getSemuaDukungan(RetrofitClient.API_KEY)
            return DataForum(pertanyaan, jawaban, dukungan)
        }
    }
}
