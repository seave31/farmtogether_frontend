package com.farmtogether.app.core.di

import com.farmtogether.app.feature.auth.data.AuthApi
import com.farmtogether.app.feature.community.data.CommunityApi
import com.farmtogether.app.feature.crop.data.CropApi
import com.farmtogether.app.feature.farm.data.FarmApi
import com.farmtogether.app.feature.livestock.data.LivestockApi
import com.farmtogether.app.feature.money.data.MoneyApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import retrofit2.Retrofit
import retrofit2.create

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

    @Provides
    @Singleton
    fun provideCommunityApi(retrofit: Retrofit): CommunityApi = retrofit.create()

    @Provides
    @Singleton
    fun provideCropApi(retrofit: Retrofit): CropApi = retrofit.create()

    @Provides
    @Singleton
    fun provideLivestockApi(retrofit: Retrofit): LivestockApi = retrofit.create()

    @Provides
    @Singleton
    fun provideMoneyApi(retrofit: Retrofit): MoneyApi = retrofit.create()
}
