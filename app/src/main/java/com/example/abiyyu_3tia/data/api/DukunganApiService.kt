package com.example.abiyyu_3tia.data.api

import com.example.abiyyu_3tia.data.model.Dukungan
import com.example.abiyyu_3tia.data.model.DukunganRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Query

interface DukunganApiService {

    @Headers("Accept-Profile: mobile")
    @GET("dukungan")
    suspend fun getSemuaDukungan(
        @Header("apikey") apiKey: String,
        @Query("select") columns: String = "id,pertanyaan_id,username"
    ): List<Dukungan>

    @Headers("Accept-Profile: mobile")
    @GET("dukungan")
    suspend fun getDukungan(
        @Header("apikey") apiKey: String,
        @Query("pertanyaan_id") pertanyaanIdFilter: String,
        @Query("select") columns: String = "id,pertanyaan_id,username"
    ): List<Dukungan>

    @Headers("Content-Profile: mobile")
    @POST("dukungan")
    suspend fun tambahDukungan(
        @Header("apikey") apiKey: String,
        @Body body: DukunganRequest
    ): Response<Unit>

    @Headers("Content-Profile: mobile")
    @DELETE("dukungan")
    suspend fun hapusDukungan(
        @Header("apikey") apiKey: String,
        @Query("pertanyaan_id") pertanyaanIdFilter: String,
        @Query("username") usernameFilter: String
    ): Response<Unit>
}
