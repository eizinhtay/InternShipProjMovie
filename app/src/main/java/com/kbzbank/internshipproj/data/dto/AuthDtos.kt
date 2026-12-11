package com.kbzbank.internshipproj.data.dto

import com.google.gson.annotations.SerializedName

data class LoginRequestDto(val email: String, val password: String)

data class RegisterRequestDto(val name: String, val email: String, val password: String)

data class AuthResponseDto(
    @SerializedName(value = "accessToken", alternate = ["access_token"])
    val accessToken: String?
)
