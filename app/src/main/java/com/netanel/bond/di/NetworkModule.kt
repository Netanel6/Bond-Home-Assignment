package com.netanel.bond.di

import com.netanel.bond.BuildConfig
import com.netanel.bond.data.remote.OpenLibraryApi
import com.netanel.bond.data.remote.openLibraryJson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOpenLibraryApi(): OpenLibraryApi = createOpenLibraryApi(OkHttpClient())

    /** Takes the client, so tests can answer requests without a network. */
    fun createOpenLibraryApi(client: OkHttpClient): OpenLibraryApi =
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(client)
            .addConverterFactory(openLibraryJson.asConverterFactory("application/json".toMediaType()))
            .build()
            .create()
}
