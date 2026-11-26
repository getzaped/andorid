package com.orblabs.zaped.data.di

import com.orblabs.zaped.data.repository.CalendarConnectionRepository
import com.orblabs.zaped.data.repository.CalendarConnectionRepositoryImpl
import com.orblabs.zaped.data.repository.CalendarRepository
import com.orblabs.zaped.data.repository.CalendarRepositoryImpl
import com.orblabs.zaped.data.repository.TodoRepository
import com.orblabs.zaped.data.repository.TodoRepositoryImpl
import com.orblabs.zaped.network.api.CalendarApiService
import com.orblabs.zaped.network.api.CalendarConnectionApiService
import com.orblabs.zaped.network.api.TodoApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideCalendarRepository(api: CalendarApiService): CalendarRepository =
        CalendarRepositoryImpl(api)

    @Provides
    @Singleton
    fun provideCalendarConnectionRepository(api: CalendarConnectionApiService): CalendarConnectionRepository =
        CalendarConnectionRepositoryImpl(api)

    @Provides
    @Singleton
    fun provideTodoRepository(api: TodoApiService): TodoRepository =
        TodoRepositoryImpl(api)
}