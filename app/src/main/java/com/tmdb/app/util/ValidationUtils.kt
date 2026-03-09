package com.tmdb.app.util

import androidx.annotation.StringRes
import com.tmdb.app.R

data class ValidationResult(
    val isValid: Boolean,
    @StringRes val errorMessage: Int? = null
)

fun validateEmail(email: String): ValidationResult {
    if (email.isBlank()) {
        return ValidationResult(false, R.string.validation_field_required)
    }
    val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$".toRegex()
    return if (emailRegex.matches(email)) {
        ValidationResult(true)
    } else {
        ValidationResult(false, R.string.validation_email_invalid)
    }
}

fun validatePassword(password: String, minLength: Int = Constants.MIN_PASSWORD_LENGTH): ValidationResult {
    if (password.isBlank()) {
        return ValidationResult(false, R.string.validation_field_required)
    }
    return if (password.length >= minLength) {
        ValidationResult(true)
    } else {
        ValidationResult(false, R.string.validation_password_too_short)
    }
}

fun validatePasswordMatch(password: String, confirmPassword: String): ValidationResult {
    return if (password == confirmPassword) {
        ValidationResult(true)
    } else {
        ValidationResult(false, R.string.validation_password_mismatch)
    }
}
