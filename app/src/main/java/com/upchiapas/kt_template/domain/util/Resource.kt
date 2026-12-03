package com.upchiapas.kt_template.domain.util

sealed class Resource<out T> {
    data class Success<out T>(val data: T, val isOfflineCache: Boolean = false) : Resource<T>()
    data class Error(val message: String, val cause: Throwable? = null) : Resource<Nothing>()
    data object Loading : Resource<Nothing>()
}
