package com.example.phoneaway.di

import android.content.Context
import com.example.phoneaway.data.auth.AuthRepository
import com.example.phoneaway.data.db.MIGRATION_2_3
import com.example.phoneaway.data.db.PhoneAwayDao
import com.example.phoneaway.data.db.PhoneAwayDatabase
import com.example.phoneaway.data.preferences.UserPreferences
import com.example.phoneaway.data.remote.FirestoreRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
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
        return androidx.room.Room.databaseBuilder(
            context,
            PhoneAwayDatabase::class.java,
            "phone_away_database"
        )
        .addMigrations(MIGRATION_2_3)   // safe v2→v3: adds note, synced, remoteId columns
        .fallbackToDestructiveMigration()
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

    // ── Firebase ─────────────────────────────────────────────────────────────

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideAuthRepository(
        firebaseAuth: FirebaseAuth,
        firestore: FirebaseFirestore,
    ): AuthRepository = AuthRepository(firebaseAuth, firestore)

    @Provides
    @Singleton
    fun provideFirestoreRepository(
        firestore: FirebaseFirestore,
        auth: FirebaseAuth,
    ): FirestoreRepository = FirestoreRepository(firestore, auth)
}
