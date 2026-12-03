package com.hyeok.recipebook.core.di

import com.hyeok.recipebook.core.time.TimeProvider
import com.hyeok.recipebook.core.time.TimeProviderImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.datetime.TimeZone
import javax.inject.Qualifier
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object TimeProviderModule {

    @Provides
    @Singleton
    fun providesTimeProvider(
        @SystemTimeZone timeZone: TimeZone
    ): TimeProvider = TimeProviderImpl(
        timeZone = timeZone
    )

    @Provides
    @SystemTimeZone
    fun providesSystemTimeZone(): TimeZone = TimeZone.currentSystemDefault()
}

@Retention(AnnotationRetention.RUNTIME)
@Qualifier
annotation class SystemTimeZone