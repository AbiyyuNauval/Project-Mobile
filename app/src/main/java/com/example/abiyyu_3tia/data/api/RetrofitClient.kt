package com.example.abiyyu_3tia.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    const val BASE_URL = "https://uksggjxoyhiudtvjosom.supabase.co/rest/v1/"
    const val API_KEY = "sb_publishable_Yv5bLWFT7gOULzJm2D8POg_nyperX1F"

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val pertanyaanService: PertanyaanApiService by lazy {
        retrofit.create(PertanyaanApiService::class.java)
    }

    val jawabanService: JawabanApiService by lazy {
        retrofit.create(JawabanApiService::class.java)
    }
}
