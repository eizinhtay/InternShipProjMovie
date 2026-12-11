package com.kbzbank.internshipproj.domain.model

enum class AuthFailure {
    InvalidDetails,
    AccountAlreadyExists,
    ServiceUnavailable,
    NetworkUnavailable,
    NotConfigured,
    MissingAccessToken
}

class AuthException(val reason: AuthFailure) : Exception()
