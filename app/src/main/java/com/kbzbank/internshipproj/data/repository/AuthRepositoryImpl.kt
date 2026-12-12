package com.kbzbank.internshipproj.data.repository

import com.kbzbank.internshipproj.BuildConfig
import com.kbzbank.internshipproj.data.dto.LoginRequestDto
import com.kbzbank.internshipproj.data.dto.RegisterRequestDto
import com.kbzbank.internshipproj.data.local.TokenStore
import com.kbzbank.internshipproj.data.remote.AuthApi
import com.kbzbank.internshipproj.domain.model.AuthException
import com.kbzbank.internshipproj.domain.model.AuthFailure
import com.kbzbank.internshipproj.domain.repository.AuthRepository
import java.io.IOException
import retrofit2.HttpException

class AuthRepositoryImpl(
    private val api: AuthApi,
    private val tokenStore: TokenStore
) : AuthRepository {
    override val isConfigured: Boolean get() = BuildConfig.AUTH_BASE_URL.isNotBlank()
    override val accessToken = tokenStore.accessToken

    override suspend fun login(email: String, password: String) {
        requireConfigured()
        val token = request { api.login(LoginRequestDto(email, password)).accessToken }
        tokenStore.save(token.requireToken())
    }

    override suspend fun register(name: String, email: String, password: String) {
        requireConfigured()
        val token = request { api.register(RegisterRequestDto(name, email, password)).accessToken }
        if (token.isNullOrBlank()) {
            login(email, password)
        } else {
            tokenStore.save(token)
        }
    }

    override suspend fun logout() = tokenStore.clear()

    private fun requireConfigured() {
        if (!isConfigured) throw AuthException(AuthFailure.NotConfigured)
    }

    private fun String?.requireToken(): String =
        this?.takeIf { it.isNotBlank() } ?: throw AuthException(AuthFailure.MissingAccessToken)

    private suspend fun <T> request(block: suspend () -> T): T = try {
        block()
    } catch (exception: HttpException) {
        val reason = when (exception.code()) {
            400, 401 -> AuthFailure.InvalidDetails
            409 -> AuthFailure.AccountAlreadyExists
            else -> AuthFailure.ServiceUnavailable
        }
        throw AuthException(reason)
    } catch (_: IOException) {
        throw AuthException(AuthFailure.NetworkUnavailable)
    }
}
