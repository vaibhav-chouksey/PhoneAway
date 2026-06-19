package com.example.phoneaway.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities     = [PhoneAwaySession::class, UserGoal::class, PhoneUseSession::class, AppUsageDetail::class],
    version      = 4,
    exportSchema = false,   // keep false — no schema folder needed
)
abstract class PhoneAwayDatabase : RoomDatabase() {
    abstract fun phoneAwayDao(): PhoneAwayDao
}

/**
 * Manual migration v2 → v3.
 * Adds three new nullable columns to phone_away_sessions:
 *   - note     TEXT  (user annotation)
 *   - synced   INTEGER DEFAULT 0  (0 = not synced, 1 = synced)
 *   - remoteId TEXT  (Firestore document ID after upload)
 *
 * SQLite doesn't support adding multiple columns in one ALTER TABLE,
 * so we use three separate statements. All columns are nullable / have
 * defaults so existing rows are untouched.
 */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE phone_away_sessions ADD COLUMN note TEXT")
        db.execSQL("ALTER TABLE phone_away_sessions ADD COLUMN synced INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE phone_away_sessions ADD COLUMN remoteId TEXT")
    }
}
