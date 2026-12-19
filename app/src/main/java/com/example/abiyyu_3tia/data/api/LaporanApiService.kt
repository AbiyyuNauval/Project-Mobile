package com.example.abiyyu_3tia.data.api

import com.example.abiyyu_3tia.data.model.Laporan
import com.example.abiyyu_3tia.data.model.LaporanRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface LaporanApiService {

    // Admin: ambil semua laporan, yang terbaru di atas
    @Headers("Accept-Profile: mobile")
    @GET("laporan")
    suspend fun getSemuaLaporan(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): List<Laporan>

    // User: kirim laporan baru
    @Headers("Content-Profile: mobile")
    @POST("laporan")
    suspend fun tambahLaporan(
        @Header("apikey") apiKey: String,
        @Body body: LaporanRequest
    ): Response<Unit>

    // Admin: ubah status laporan (misalnya jadi "selesai")
    @Headers("Content-Profile: mobile")
    @PATCH("laporan")
    suspend fun ubahStatus(
        @Header("apikey") apiKey: String,
        @Query("id") idFilter: String,
        @Body body: Map<String, String>
    ): Response<Unit>
}
