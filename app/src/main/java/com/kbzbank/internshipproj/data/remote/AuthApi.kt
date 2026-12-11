package com.kbzbank.internshipproj.data.remote

import com.kbzbank.internshipproj.data.dto.AuthResponseDto
import com.kbzbank.internshipproj.data.dto.LoginRequestDto
import com.kbzbank.internshipproj.data.dto.RegisterRequestDto
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("register")
    suspend fun register(@Body request: RegisterRequestDto): AuthResponseDto

    @POST("login")
    suspend fun login(@Body request: LoginRequestDto): AuthResponseDto
}
