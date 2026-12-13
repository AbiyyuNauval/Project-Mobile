package com.example.abiyyu_3tia.data.api

import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path

interface StorageApiService {

    @POST("object/lampiran/{path}")
    suspend fun upload(
        @Header("apikey") apiKey: String,
        @Path("path", encoded = true) path: String,
        @Body file: RequestBody
    ): Response<Unit>
}
