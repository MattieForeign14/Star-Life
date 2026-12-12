package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.MusicGenre
import com.example.data.model.ReceptionArchetype
import com.example.data.model.ReleaseType

class GameTypeConverters {
    @TypeConverter
    fun fromMusicGenre(value: MusicGenre): String = value.name

    @TypeConverter
    fun toMusicGenre(value: String): MusicGenre = MusicGenre.valueOf(value)

    @TypeConverter
    fun fromReleaseType(value: ReleaseType): String = value.name

    @TypeConverter
    fun toReleaseType(value: String): ReleaseType = ReleaseType.valueOf(value)

    @TypeConverter
    fun fromReceptionArchetype(value: ReceptionArchetype): String = value.name

    @TypeConverter
    fun toReceptionArchetype(value: String): ReceptionArchetype = ReceptionArchetype.valueOf(value)
}

@Database(
    entities = [
        CareerEntity::class,
        ReleaseEntity::class,
        FeedEventEntity::class,
        HallOfFameEntity::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(GameTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun careerDao(): CareerDao
    abstract fun releaseDao(): ReleaseDao
    abstract fun feedEventDao(): FeedEventDao
    abstract fun hallOfFameDao(): HallOfFameDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE careers ADD COLUMN hasHadHit INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE careers ADD COLUMN lastHitDayIndex INTEGER NOT NULL DEFAULT -1")
                db.execSQL("ALTER TABLE careers ADD COLUMN peakFameReached INTEGER NOT NULL DEFAULT 6")
                db.execSQL("ALTER TABLE hall_of_fame ADD COLUMN legacyContext TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE hall_of_fame ADD COLUMN careerScore INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE hall_of_fame ADD COLUMN careerGrade TEXT NOT NULL DEFAULT 'B'")
                db.execSQL("ALTER TABLE hall_of_fame ADD COLUMN peakFame INTEGER NOT NULL DEFAULT 6")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE careers ADD COLUMN backgroundTier INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE careers ADD COLUMN signedLabelName TEXT")
                db.execSQL("ALTER TABLE careers ADD COLUMN labelCutPercent INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE careers ADD COLUMN labelMarketingBoost INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE careers ADD COLUMN labelReleasesLeft INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE careers ADD COLUMN legacyScoreModifier INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE careers ADD COLUMN triggeredMilestones TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "resonance_career_db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).build().also { INSTANCE = it }
            }
        }
    }
}
