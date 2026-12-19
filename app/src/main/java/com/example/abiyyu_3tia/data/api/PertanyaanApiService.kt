package com.example.abiyyu_3tia.data.api

import com.example.abiyyu_3tia.data.model.Pertanyaan
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface PertanyaanApiService {

    @Headers("Accept-Profile: mobile")
    @GET("pertanyaan")
    suspend fun getPertanyaan(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "id.desc"
    ): List<Pertanyaan>

    @Headers("Content-Profile: mobile")
    @POST("pertanyaan")
    suspend fun addPertanyaan(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @PATCH("pertanyaan")
    suspend fun editPertanyaan(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @PATCH("pertanyaan")
    suspend fun setJawabanTerbaik(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, Long>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @DELETE("pertanyaan")
    suspend fun deletePertanyaan(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String
    ): Response<Unit>

    // Batalkan jawaban terbaik: kolom jawaban_terbaik_id dikosongkan (null).
    // Pakai RequestBody karena Gson otomatis membuang nilai null dari Map,
    // jadi {"jawaban_terbaik_id": null} harus ditulis manual.
    @Headers("Content-Profile: mobile")
    @PATCH("pertanyaan")
    suspend fun hapusJawabanTerbaik(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: RequestBody
    ): Response<Unit>
}
