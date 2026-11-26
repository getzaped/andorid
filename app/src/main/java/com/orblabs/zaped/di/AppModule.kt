package com.orblabs.zaped.di

import com.orblabs.zaped.BuildConfig
import com.orblabs.zaped.network.config.NetworkConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Application-scoped bindings live here. Add @Provides or @Binds functions
 * as the app grows; use @ViewModelModule-style bindings (or
 * @AssistedFactory) inside ViewModels when scoped per-screen.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideNetworkConfig(): NetworkConfig {
        return NetworkConfig(
            baseUrl = BuildConfig.BASE_URL
        )
    }
}
