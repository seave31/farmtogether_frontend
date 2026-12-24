package com.farmtogether.app.core.network

import com.farmtogether.app.core.datastore.TokenStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

/** Adds `Authorization: Bearer <token>` to every request when the user is signed in. */
@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenStore: TokenStore,
): Interceptor
{
    override fun intercept(chain: Interceptor.Chain): Response
    {
        val request = chain.request()

        // Leave requests that set their own Authorization header alone
        if(request.header(HEADER_AUTHORIZATION) != null)
        {
            return chain.proceed(request)
        }

        // OkHttp runs interceptors on its own threads, so blocking here is fine (DataStore caches the value)
        val token = runBlocking { tokenStore.getAccessToken() }
        if(token.isNullOrBlank())
        {
            return chain.proceed(request)
        }

        return chain.proceed(request.newBuilder().header(HEADER_AUTHORIZATION, "Bearer $token").build())
    }

    companion object
    {
        const val HEADER_AUTHORIZATION = "Authorization"
    }
}
