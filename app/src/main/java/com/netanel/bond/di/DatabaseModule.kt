package com.netanel.bond.di

import android.content.Context
import androidx.room.Room
import com.netanel.bond.data.local.AppDatabase
import com.netanel.bond.data.local.FavouriteDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "bond.db").build()

    @Provides
    fun provideFavouriteDao(database: AppDatabase): FavouriteDao = database.favouriteDao()
}
