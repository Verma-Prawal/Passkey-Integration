package com.example.composecourseyt.data.network

import com.example.composecourseyt.data.models.*
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthService {
    @POST("register/options")
    suspend fun getRegisterOptions(@Body request: Map<String, String>): RegisterOptionsResponse

    @POST("register/verify")
    suspend fun verifyRegistration(@Body response: Map<String, String>): VerificationResponse

    @POST("login/options")
    suspend fun getLoginOptions(@Body request: Map<String, String>): RegisterOptionsResponse

    @POST("login/verify")
    suspend fun verifyAuthentication(@Body response: Map<String, String>): VerificationResponse
}
