package com.netanel.bond.di

import com.netanel.bond.data.BookRepository
import com.netanel.bond.data.OpenLibraryBookRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface RepositoryModule {

    @Binds
    fun bindBookRepository(repository: OpenLibraryBookRepository): BookRepository
}
