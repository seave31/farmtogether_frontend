package com.farmtogether.app.core.di

import com.farmtogether.app.feature.auth.data.AuthRepositoryImpl
import com.farmtogether.app.feature.auth.domain.repository.AuthRepository
import com.farmtogether.app.feature.farm.data.FarmRepositoryImpl
import com.farmtogether.app.feature.farm.domain.repository.FarmRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** Connects every feature's domain interface to its data implementation. */
@Module
@InstallIn(SingletonComponent::class)
interface RepositoryModule
{
    @Binds
    fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    fun bindFarmRepository(impl: FarmRepositoryImpl): FarmRepository
}
