package com.example.phoneaway.di

import android.content.Context
import androidx.room.Room
import com.example.phoneaway.data.db.PhoneAwayDao
import com.example.phoneaway.data.db.PhoneAwayDatabase
import com.example.phoneaway.data.preferences.UserPreferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PhoneAwayDatabase {
        return Room.databaseBuilder(
            context,
            PhoneAwayDatabase::class.java,
            "phone_away_database"
        ).fallbackToDestructiveMigration()
         .build()
    }

    @Provides
    @Singleton
    fun providePhoneAwayDao(database: PhoneAwayDatabase): PhoneAwayDao {
        return database.phoneAwayDao()
    }

    @Provides
    @Singleton
    fun provideUserPreferences(@ApplicationContext context: Context): UserPreferences {
        return UserPreferences(context)
    }
}
