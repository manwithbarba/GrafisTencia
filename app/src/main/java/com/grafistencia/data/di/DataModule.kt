package com.grafistencia.data.di

import com.grafistencia.data.repository.GraphRepositoryImpl
import com.grafistencia.domain.repository.GraphRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt DI module for the Data layer.
 * Binds the concrete [GraphRepositoryImpl] to the domain [GraphRepository] interface.
 *
 * This allows swapping implementations (e.g., Remote API, Room DB) without
 * modifying the Domain or UI layers — adhering to the Dependency Inversion Principle.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindGraphRepository(
        impl: GraphRepositoryImpl
    ): GraphRepository
}
