package com.example.zavrsnimobilne.data.network

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {

    private const val AUTH_TOKEN = "Bearer eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOiIyMzc0IiwibmJmIjoxNzUyNDkwNTk1LCJleHAiOjE3NTI1NzY5OTUsImlhdCI6MTc1MjQ5MDU5NX0.c6KDYdAeB6niksV7dIS1AOUR8EBnCCApGJP2u3yi2-ZJoEsgc72YL0OVXiExkidHaU_v4YqxR01-cr1KE7TIwQ"

    private val interceptor = Interceptor { chain ->
        val newRequest = chain.request().newBuilder()
            .header("Accept", "application/json")
            .header("Authorization", AUTH_TOKEN)
            .build()
        chain.proceed(newRequest)
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(interceptor)
        .addInterceptor(loggingInterceptor)
        .build()

    val api: DLApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://odp.iddeea.gov.ba:8096/")
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
            .create(DLApiService::class.java)
    }
}