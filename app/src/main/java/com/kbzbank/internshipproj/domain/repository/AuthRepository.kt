package com.kbzbank.internshipproj.domain.repository

import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val isConfigured: Boolean
    val accessToken: Flow<String?>
    suspend fun login(email: String, password: String)
    suspend fun register(name: String, email: String, password: String)
    suspend fun logout()
}
