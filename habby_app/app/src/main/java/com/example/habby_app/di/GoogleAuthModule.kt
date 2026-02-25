// language: kotlin

package com.example.habby_app.di


import com.example.habby_app.data.repository.GoogleAuthRepository
import com.example.habby_app.data.repository.GoogleAuthRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class GoogleAuthModule {
    @Binds
    @Singleton
    abstract fun bindGoogleAuthRepository(
        impl: GoogleAuthRepositoryImpl
    ): GoogleAuthRepository
}
