package com.example.habby_app.di

import android.content.Context
import com.example.habby_app.Domain.repository.InventoryRepository
import com.example.habby_app.data.remote.AuthInterceptor
import com.example.habby_app.data.remote.api.LoginApiService
import com.example.habby_app.data.remote.api.MissionApiService
import com.example.habby_app.data.remote.api.PerfilApiService
import com.example.habby_app.data.remote.api.ApiService
import com.example.habby_app.data.remote.api.HomeApiService
import com.example.habby_app.data.remote.api.LeaderboardService
import com.example.habby_app.data.remote.api.InventoryApiService
import com.example.habby_app.data.remote.api.ProfileRewardApiService
import com.example.habby_app.data.remote.api.QuestionApiService
import com.example.habby_app.data.remote.api.QuizzService
import com.example.habby_app.data.remote.api.StatsApiService
import com.example.habby_app.data.remote.api.StoreApiService
import com.example.habby_app.data.repository.AuthManager
import com.example.habby_app.data.repository.LoginRepository
import com.example.habby_app.data.repository.InventoryRepositoryImpl
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder()
            .serializeNulls()
            .create()
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(authInterceptor: AuthInterceptor): OkHttpClient {
        val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
            override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit
            override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) = Unit
            override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
        })

        val sslContext = SSLContext.getInstance("SSL")
        sslContext.init(null, trustAllCerts, java.security.SecureRandom())

        return OkHttpClient.Builder()
            .sslSocketFactory(sslContext.socketFactory, trustAllCerts[0] as X509TrustManager)
            .hostnameVerifier { _, _ -> true }
            .addInterceptor(authInterceptor)
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, gson: Gson): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://18.216.73.22/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    @Provides
    @Singleton
    fun provideAuthManager(@ApplicationContext context: Context): AuthManager {
        return AuthManager(context)
    }

    @Provides
    @Singleton
    fun provideMissionApiService(retrofit: Retrofit): MissionApiService {
        return retrofit.create(MissionApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideProfileApiService(retrofit: Retrofit): PerfilApiService {
        return retrofit.create(PerfilApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideLoginApiService(retrofit: Retrofit): LoginApiService {
        return retrofit.create(LoginApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideLoginRepository(
        loginApiService: LoginApiService,
        authManager: AuthManager
    ): LoginRepository {
        return LoginRepository(loginApiService, authManager)
    }

    @Provides
    fun provideApiServiceReg(retrofit: Retrofit): ApiService {
        return retrofit.create(ApiService::class.java)
    }

    /**
     *
     * in this function: provides a singleton instance of the QuizzService API for dependency injection in the application.
     * in the code: uses Retrofit to create an implementation of the QuizzService interface,
     * which can then be injected wherever needed in the app.
     *
     */
    @Provides
    @Singleton
    fun provideQuizzApiService(retrofit: Retrofit): QuizzService {
        return retrofit.create(QuizzService::class.java)
    }

    /**
     * in this function provides the QuestionApiService using Retrofit
     */
    @Provides
    @Singleton
    fun provideQuestionApiService(retrofit: Retrofit): QuestionApiService {
        return retrofit.create(QuestionApiService::class.java)
    }

    /**
     * This function provides the HomeApiService using Retrofit
     */
    @Singleton
    @Provides
    fun provideHomeApiService(retrofit: Retrofit): HomeApiService {
        return retrofit.create(HomeApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideStatsApiService(retrofit: Retrofit): StatsApiService {
        return retrofit.create(StatsApiService::class.java)
    }

    /**
     * in this function provides the ProfileRewardApiService using Retrofit
     */
    @Provides
    @Singleton
    fun provideProfileRewardApiService(retrofit: Retrofit): ProfileRewardApiService {
        return retrofit.create(ProfileRewardApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideStoreApiService(retrofit: Retrofit): StoreApiService {
        return retrofit.create(StoreApiService::class.java)
    }

    /**
     * in this function provides the LeaderboardService using Retrofit
     */
    @Provides
    @Singleton
    fun provideLeaderBoardService(retrofit: Retrofit): LeaderboardService {
        return retrofit.create(LeaderboardService::class.java)
    }

    /**
     * This function provides the InventoryApiService using Retrofit
     */
    @Provides
    @Singleton
    fun provideInventoryApiService(retrofit: Retrofit): InventoryApiService {
        return retrofit.create(InventoryApiService::class.java)
    }

    /**
     * This function provides the InventoryRepository using InventoryRepositoryImpl
     */
    @Provides
    @Singleton
    fun provideInventoryRepository(
        authManager: AuthManager,
        apiService: InventoryApiService
    ): InventoryRepository = InventoryRepositoryImpl(authManager, apiService)
}