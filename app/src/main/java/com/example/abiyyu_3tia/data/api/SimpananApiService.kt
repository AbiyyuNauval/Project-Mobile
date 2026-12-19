package com.example.abiyyu_3tia.data.api

import com.example.abiyyu_3tia.data.model.Simpanan
import com.example.abiyyu_3tia.data.model.SimpananRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Query

interface SimpananApiService {

    // Ambil semua pertanyaan yang disimpan oleh satu user (filter: username=eq.xxx)
    @Headers("Accept-Profile: mobile")
    @GET("simpanan")
    suspend fun getSimpanan(
        @Header("apikey") apiKey: String,
        @Query("username") usernameFilter: String,
        @Query("select") columns: String = "id,pertanyaan_id,username"
    ): List<Simpanan>

    // Simpan pertanyaan
    @Headers("Content-Profile: mobile")
    @POST("simpanan")
    suspend fun tambahSimpanan(
        @Header("apikey") apiKey: String,
        @Body body: SimpananRequest
    ): Response<Unit>

    // Batal simpan: hapus baris milik user ini untuk pertanyaan ini
    @Headers("Content-Profile: mobile")
    @DELETE("simpanan")
    suspend fun hapusSimpanan(
        @Header("apikey") apiKey: String,
        @Query("pertanyaan_id") pertanyaanIdFilter: String,
        @Query("username") usernameFilter: String
    ): Response<Unit>
}
