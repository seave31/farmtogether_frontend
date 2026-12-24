package com.farmtogether.app.core.di

import com.farmtogether.app.feature.auth.data.AuthApi
import com.farmtogether.app.feature.farm.data.FarmApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.create
import javax.inject.Singleton

/** Every feature's Retrofit interface. */
@Module
@InstallIn(SingletonComponent::class)
object ApiModule
{
    @Provides
    @Singleton
    fun provideAuthApi(retrofit: Retrofit): AuthApi = retrofit.create()

    @Provides
    @Singleton
    fun provideFarmApi(retrofit: Retrofit): FarmApi = retrofit.create()
}
