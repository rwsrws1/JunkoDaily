package com.junko.junkodaily.core.database.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.junko.junkodaily.core.database.AppDatabase
import com.junko.junkodaily.core.database.UserDataDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppDataBaseModule {

    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `routine_daily_log` ADD COLUMN `noteText` TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE `routine_daily_log` ADD COLUMN `noteImage` TEXT NOT NULL DEFAULT ''")
        }
    }

    private val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `routine_card` ADD COLUMN `singleEventDate` TEXT")
        }
    }

    private val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `routine_card` ADD COLUMN `hidden` INTEGER NOT NULL DEFAULT 0")
        }
    }

    private val MIGRATION_4_5 = object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `routine_card` ADD COLUMN `todoSettledDate` TEXT")
            // 以前代办写下来就带完成时间。迁到办结日上，避免被当成未办结而出现在之后每一天。
            db.execSQL(
                """
                UPDATE routine_card
                SET todoSettledDate = singleEventDate
                WHERE singleEventDate IS NOT NULL
                  AND (
                    LOWER(cardText) = 'todo'
                    OR cardText = '代办'
                    OR cardText = '待办'
                    OR cardText = 'To-do'
                  )
                """.trimIndent()
            )
        }
    }

    private val MIGRATION_5_6 = object : Migration(5, 6) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `routine_card` ADD COLUMN `todoDate` TEXT")
            // 旧代办只在标题里写过“代办”。迁完以后用 todoDate 区分，不再看标题。
            db.execSQL(
                """
                UPDATE routine_card
                SET todoDate = singleEventDate,
                    singleEventDate = NULL
                WHERE singleEventDate IS NOT NULL
                  AND (
                    LOWER(cardText) = 'todo'
                    OR cardText = '代办'
                    OR cardText = '待办'
                    OR cardText = 'To-do'
                  )
                """.trimIndent()
            )
        }
    }

    private val MIGRATION_6_7 = object : Migration(6, 7) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `routine_card` ADD COLUMN `sortOrder` INTEGER NOT NULL DEFAULT 0")
            // 原先没有排序字段，查询顺序跟自增 id 一致。迁过去以后换位才有稳定位置。
            db.execSQL("UPDATE `routine_card` SET `sortOrder` = `id`")
        }
    }

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "mydaily_database"
        )
            .addMigrations(
                MIGRATION_1_2,
                MIGRATION_2_3,
                MIGRATION_3_4,
                MIGRATION_4_5,
                MIGRATION_5_6,
                MIGRATION_6_7,
            )
            .fallbackToDestructiveMigration(true)
            .build()
    }

    @Provides
    fun provideUserDataDao(database: AppDatabase): UserDataDao {
        return database.userDataDao()
    }
}
