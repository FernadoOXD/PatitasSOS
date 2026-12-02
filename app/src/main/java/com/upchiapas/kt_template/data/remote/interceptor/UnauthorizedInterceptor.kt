package com.upchiapas.kt_template.data.remote.interceptor

import com.upchiapas.kt_template.domain.repository.SessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class UnauthorizedInterceptor @Inject constructor(
    private val sessionManager: SessionManager,
) : Interceptor {

    private val scope = CoroutineScope(Dispatchers.IO)

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)

        val path = request.url.encodedPath
        val isAuthEndpoint = path.contains("/auth/login") || path.contains("/auth/register")

        if ((response.code == 401) && !isAuthEndpoint) {
            scope.launch {
                sessionManager.clearSession()
                sessionManager.emitUnauthorized()
            }
        }

        return response
    }
}
