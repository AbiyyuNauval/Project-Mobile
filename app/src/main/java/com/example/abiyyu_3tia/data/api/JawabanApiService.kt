package com.example.abiyyu_3tia.data.api

import com.example.abiyyu_3tia.data.model.Jawaban
import com.example.abiyyu_3tia.data.model.JawabanRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface JawabanApiService {

    @Headers("Accept-Profile: mobile")
    @GET("jawaban")
    suspend fun getJawaban(
        @Header("apikey") apiKey: String,
        @Query("pertanyaan_id") pertanyaanIdFilter: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.asc"
    ): List<Jawaban>

    @Headers("Accept-Profile: mobile")
    @GET("jawaban")
    suspend fun getSemuaJawaban(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "id,pertanyaan_id,username,isi,created_at",
        @Query("order") order: String = "id.desc"
    ): List<Jawaban>

    @Headers("Content-Profile: mobile")
    @POST("jawaban")
    suspend fun addJawaban(
        @Header("apikey") apiKey: String,
        @Body body: JawabanRequest
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @DELETE("jawaban")
    suspend fun deleteJawaban(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String
    ): Response<Unit>

    // Edit isi jawaban (hanya kolom yang dikirim yang berubah)
    @Headers("Content-Profile: mobile")
    @PATCH("jawaban")
    suspend fun editJawaban(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, String>
    ): Response<Unit>
}
