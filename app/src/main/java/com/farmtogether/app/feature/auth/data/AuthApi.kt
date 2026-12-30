package com.farmtogether.app.feature.auth.data

import com.farmtogether.app.core.network.ApiResponse
import com.farmtogether.app.feature.auth.data.dto.AuthResponse
import com.farmtogether.app.feature.auth.data.dto.LoginRequest
import com.farmtogether.app.feature.auth.data.dto.RefreshRequest
import com.farmtogether.app.feature.auth.data.dto.RegisterRequest
import com.farmtogether.app.feature.auth.data.dto.UserDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/**
 * Auth endpoints. Paths are relative to the base URL in NetworkModule (…/api/v1/).
 * `auth/refresh` is called by TokenAuthenticator, outside Retrofit.
 */
interface AuthApi
{
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<ApiResponse<AuthResponse>>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<ApiResponse<AuthResponse>>

    @POST("auth/logout")
    suspend fun logout(@Body body: RefreshRequest): Response<Unit>

    @GET("users/me")
    suspend fun me(): Response<ApiResponse<UserDto>>
}
