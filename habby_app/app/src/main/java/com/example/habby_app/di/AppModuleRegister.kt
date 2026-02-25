package com.example.habby_app.di

import com.example.habby_app.data.remote.api.ApiService
import com.example.habby_app.data.repository.AuthRepository
import com.example.habby_app.Domain.usecase.RegisterStory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModuleRegister {
/*
    @Provides
    @Singleton
    fun provideApiService(): ApiService = NetworkModule.provideRetrofit.create(ApiService::class.java)
*/
    @Provides
    @Singleton
    fun provideAuthRepository(api: ApiService): AuthRepository = AuthRepository(api)

    @Provides
    @Singleton
    fun provideRegisterStory(repository: AuthRepository): RegisterStory = RegisterStory(repository)
}
