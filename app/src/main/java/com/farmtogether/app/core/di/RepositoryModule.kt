package com.farmtogether.app.core.di

import com.farmtogether.app.feature.auth.data.AuthRepositoryImpl
import com.farmtogether.app.feature.auth.domain.repository.AuthRepository
import com.farmtogether.app.feature.community.data.CommunityRepositoryImpl
import com.farmtogether.app.feature.community.domain.repository.CommunityRepository
import com.farmtogether.app.feature.crop.data.CropRepositoryImpl
import com.farmtogether.app.feature.crop.domain.repository.CropRepository
import com.farmtogether.app.feature.farm.data.FarmRepositoryImpl
import com.farmtogether.app.feature.farm.domain.repository.FarmRepository
import com.farmtogether.app.feature.livestock.data.LivestockRepositoryImpl
import com.farmtogether.app.feature.livestock.domain.repository.LivestockRepository
import com.farmtogether.app.feature.money.data.MoneyRepositoryImpl
import com.farmtogether.app.feature.money.domain.repository.MoneyRepository
import com.farmtogether.app.feature.reminder.data.ReminderRepositoryImpl
import com.farmtogether.app.feature.reminder.domain.repository.ReminderRepository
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

    @Binds
    fun bindCommunityRepository(impl: CommunityRepositoryImpl): CommunityRepository

    @Binds
    fun bindCropRepository(impl: CropRepositoryImpl): CropRepository

    @Binds
    fun bindLivestockRepository(impl: LivestockRepositoryImpl): LivestockRepository

    @Binds
    fun bindReminderRepository(impl: ReminderRepositoryImpl): ReminderRepository

    @Binds
    fun bindMoneyRepository(impl: MoneyRepositoryImpl): MoneyRepository
}
