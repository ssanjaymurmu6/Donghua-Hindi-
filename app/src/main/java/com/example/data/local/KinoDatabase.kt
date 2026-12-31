package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        VideoEntity::class,
        EpisodeEntity::class,
        WatchlistEntity::class,
        WatchProgressEntity::class,
        MemberProfileEntity::class,
        AccountEntity::class,
        MembershipPlanEntity::class,
        PaymentRequestEntity::class,
        CategoryEntity::class,
        VideoReactionEntity::class,
        VideoCommentEntity::class,
        VideoDownloadEntity::class,
        DownloadHistoryEntity::class
    ],
    version = 10,
    exportSchema = false
)
abstract class KinoDatabase : RoomDatabase() {
    abstract fun kinoDao(): KinoDao

    companion object {
        @Volatile
        private var INSTANCE: KinoDatabase? = null

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `membership_plans` (
                        `tierName` TEXT NOT NULL,
                        `displayName` TEXT NOT NULL,
                        `monthlyPrice` TEXT NOT NULL,
                        `annualPrice` TEXT NOT NULL,
                        `tagline` TEXT NOT NULL,
                        `qualityLabel` TEXT NOT NULL,
                        `perksLines` TEXT NOT NULL,
                        PRIMARY KEY(`tierName`)
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `payment_requests` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `accountId` INTEGER,
                        `userName` TEXT NOT NULL,
                        `userEmail` TEXT NOT NULL,
                        `requestedTier` TEXT NOT NULL,
                        `billingCycle` TEXT NOT NULL,
                        `amountDisplay` TEXT NOT NULL,
                        `currencyCode` TEXT NOT NULL,
                        `upiRefId` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `categories` (
                        `id` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `description` TEXT NOT NULL,
                        `sortOrder` INTEGER NOT NULL,
                        `isVisible` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `video_reactions` (
                        `videoId` TEXT NOT NULL,
                        `likeCount` INTEGER NOT NULL,
                        `dislikeCount` INTEGER NOT NULL,
                        `isLiked` INTEGER NOT NULL,
                        `isDisliked` INTEGER NOT NULL,
                        PRIMARY KEY(`videoId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `video_comments` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `videoId` TEXT NOT NULL,
                        `authorName` TEXT NOT NULL,
                        `isAdmin` INTEGER NOT NULL,
                        `body` TEXT NOT NULL,
                        `likes` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `video_downloads` (
                        `videoId` TEXT NOT NULL,
                        `localFilePath` TEXT NOT NULL,
                        `status` TEXT NOT NULL,
                        `downloadedBytes` INTEGER NOT NULL,
                        `totalBytes` INTEGER NOT NULL,
                        `errorMessage` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`videoId`)
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `video_downloads` ADD COLUMN `qualityLabel` TEXT NOT NULL DEFAULT '720p'"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `download_history` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `videoId` TEXT NOT NULL,
                        `videoTitle` TEXT NOT NULL,
                        `genre` TEXT NOT NULL,
                        `qualityLabel` TEXT NOT NULL,
                        `sizeBytes` INTEGER NOT NULL,
                        `status` TEXT NOT NULL,
                        `message` TEXT NOT NULL,
                        `timestamp` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `videos` ADD COLUMN `thumbnailUrl` TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `video_reactions` ADD COLUMN `viewCount` INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        fun getInstance(context: Context): KinoDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KinoDatabase::class.java,
                    "kino_local.db"
                )
                    .addMigrations(
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7,
                        MIGRATION_7_8,
                        MIGRATION_8_9,
                        MIGRATION_9_10
                    )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
