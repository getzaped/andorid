package com.orblabs.zaped.network.di

import com.orblabs.zaped.network.api.AuthApiService
import com.orblabs.zaped.network.api.CalendarApiService
import com.orblabs.zaped.network.api.CalendarConnectionApiService
import com.orblabs.zaped.network.api.KtorAuthApiService
import com.orblabs.zaped.network.api.KtorCalendarApiService
import com.orblabs.zaped.network.api.KtorCalendarConnectionApiService
import com.orblabs.zaped.network.api.KtorTodoApiService
import com.orblabs.zaped.network.api.TodoApiService
import com.orblabs.zaped.network.client.KtorClientFactory
import com.orblabs.zaped.network.config.NetworkConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @Provides
    @Singleton
    fun provideJson(): Json {
        return Json {
            ignoreUnknownKeys = true
            isLenient = true
            prettyPrint = true
            encodeDefaults = false
            explicitNulls = false
        }
    }

    @Provides
    @Singleton
    fun provideHttpClient(
        factory: KtorClientFactory,
        networkConfig: NetworkConfig,
    ): HttpClient {
        return factory.create(baseUrl = networkConfig.baseUrl)
    }

    @Provides
    @Singleton
    fun provideAuthApiService(
        httpClient: HttpClient
    ): AuthApiService {
        return KtorAuthApiService(httpClient)
    }

    @Provides
    @Singleton
    fun provideCalendarApiService(
        httpClient: HttpClient
    ): CalendarApiService {
        return KtorCalendarApiService(httpClient)
    }

    @Provides
    @Singleton
    fun provideCalendarConnectionApiService(
        httpClient: HttpClient
    ): CalendarConnectionApiService {
        return KtorCalendarConnectionApiService(httpClient)
    }

    @Provides
    @Singleton
    fun provideTodoApiService(
        httpClient: HttpClient
    ): TodoApiService {
        return KtorTodoApiService(httpClient)
    }
}
