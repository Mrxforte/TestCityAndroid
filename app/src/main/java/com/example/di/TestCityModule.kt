package com.example.di

import android.content.Context
import androidx.room.Room
import com.example.data.local.dao.TestCityDao
import com.example.data.local.db.TestCityDatabase
import com.example.data.repository.TestCityRepositoryImpl
import com.example.domain.repository.TestCityRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class TestCityRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindTestCityRepository(
        impl: TestCityRepositoryImpl
    ): TestCityRepository
}

@Module
@InstallIn(SingletonComponent::class)
object TestCityDatabaseModule {
    @Provides
    @Singleton
    fun provideTestCityDatabase(
        @ApplicationContext context: Context
    ): TestCityDatabase {
        return Room.databaseBuilder(
            context,
            TestCityDatabase::class.java,
            "testcity_local_first.db"
        )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    @Provides
    @Singleton
    fun provideTestCityDao(database: TestCityDatabase): TestCityDao {
        return database.testCityDao()
    }
}
