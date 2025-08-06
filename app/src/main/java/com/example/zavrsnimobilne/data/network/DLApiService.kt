package com.example.zavrsnimobilne.data.network

import com.example.zavrsnimobilne.data.model.issued.IssuedDLRequest
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.Call
import com.example.zavrsnimobilne.data.model.issued.ApiResponse
import com.example.zavrsnimobilne.data.model.request.DLRequestResponse
import com.example.zavrsnimobilne.data.model.request.RequestBodyDL


interface DLApiService {

    @Headers(
        "Authorization: Bearer eyJhbGciOiJIUzUxMiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOiIyMzc0IiwibmJmIjoxNzUyNDkwNTk1LCJleHAiOjE3NTI1NzY5OTUsImlhdCI6MTc1MjQ5MDU5NX0.c6KDYdAeB6niksV7dIS1AOUR8EBnCCApGJP2u3yi2-ZJoEsgc72YL0OVXiExkidHaU_v4YqxR01-cr1KE7TIwQ",
        "Content-Type: application/json",
        "Accept: application/json"
    )

    @POST("api/IssuedDLCards/list")
    fun getIssuedDLCards(@Body request: IssuedDLRequest): Call<ApiResponse>

    @POST("api/DLCardsRequests/list")
    fun getRequestedDLCards(@Body request: RequestBodyDL): Call<DLRequestResponse>

}
