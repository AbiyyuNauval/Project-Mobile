package com.example.abiyyu_3tia.data.api

import com.example.abiyyu_3tia.data.model.Pengguna
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Query

interface PenggunaApiService {

    @Headers("Accept-Profile: mobile")
    @GET("pengguna")
    suspend fun cariPengguna(
        @Header("apikey") apiKey: String,
        @Query("username") usernameFilter: String,
        @Query("select") columns: String = "id,username,nama,jenjang,role,bio,auth_id,email"
    ): List<Pengguna>

    @Headers("Accept-Profile: mobile")
    @GET("pengguna")
    suspend fun cariByAuthId(
        @Header("apikey") apiKey: String,
        @Query("auth_id") authIdFilter: String,
        @Query("select") columns: String = "id,username,nama,jenjang,role,bio,auth_id,email"
    ): List<Pengguna>

    @Headers("Content-Profile: mobile")
    @POST("pengguna")
    suspend fun daftar(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @PATCH("pengguna")
    suspend fun updatePengguna(
        @Header("apikey") apiKey: String,
        @Query("username") usernameFilter: String,
        @Body body: Map<String, String>
    ): Response<Unit>
}
