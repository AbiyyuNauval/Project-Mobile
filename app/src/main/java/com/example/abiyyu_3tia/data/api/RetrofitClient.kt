package com.example.abiyyu_3tia.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    const val BASE_URL = "https://uksggjxoyhiudtvjosom.supabase.co/rest/v1/"
    const val API_KEY = "sb_publishable_Yv5bLWFT7gOULzJm2D8POg_nyperX1F"

    val STORAGE_URL = BASE_URL.replace("/rest/v1/", "/storage/v1/")
    val AUTH_URL = BASE_URL.replace("/rest/v1/", "/auth/v1/")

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

    val dukunganService: DukunganApiService by lazy {
        retrofit.create(DukunganApiService::class.java)
    }

    val simpananService: SimpananApiService by lazy {
        retrofit.create(SimpananApiService::class.java)
    }

    val laporanService: LaporanApiService by lazy {
        retrofit.create(LaporanApiService::class.java)
    }

    val penggunaService: PenggunaApiService by lazy {
        retrofit.create(PenggunaApiService::class.java)
    }

    private val storageRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(STORAGE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val storageService: StorageApiService by lazy {
        storageRetrofit.create(StorageApiService::class.java)
    }

    private val authRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(AUTH_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val authService: AuthApiService by lazy {
        authRetrofit.create(AuthApiService::class.java)
    }

    fun publicUrl(path: String): String = STORAGE_URL + "object/public/lampiran/" + path
}
