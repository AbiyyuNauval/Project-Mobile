package com.example.abiyyu_3tia.data.api

import com.example.abiyyu_3tia.data.model.AuthRequest
import com.example.abiyyu_3tia.data.model.IdTokenRequest
import com.example.abiyyu_3tia.data.model.SesiAuth
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

interface AuthApiService {

    @POST("signup")
    suspend fun daftar(
        @Header("apikey") apiKey: String,
        @Body body: AuthRequest
    ): Response<SesiAuth>

    @POST("token")
    suspend fun masuk(
        @Header("apikey") apiKey: String,
        @Body body: AuthRequest,
        @Query("grant_type") grantType: String = "password"
    ): Response<SesiAuth>

    @POST("token")
    suspend fun masukGoogle(
        @Header("apikey") apiKey: String,
        @Body body: IdTokenRequest,
        @Query("grant_type") grantType: String = "id_token"
    ): Response<SesiAuth>

    @POST("recover")
    suspend fun kirimKodeReset(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, String>
    ): Response<Unit>

    @POST("verify")
    suspend fun verifikasiKode(
        @Header("apikey") apiKey: String,
        @Body body: Map<String, String>
    ): Response<SesiAuth>

    @PUT("user")
    suspend fun ubahSandi(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearer: String,
        @Body body: Map<String, String>
    ): Response<Unit>
}
