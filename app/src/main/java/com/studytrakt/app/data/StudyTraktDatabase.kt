package com.studytrakt.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        SubjectEntity::class,
        SeasonEntity::class,
        LectureEntity::class,
        SourceLinkEntity::class,
        StudyHistoryEntity::class,
        StudySessionEntity::class
    ],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class StudyTraktDatabase : RoomDatabase() {
    abstract fun dao(): StudyTraktDao

    companion object {
        @Volatile
        private var instance: StudyTraktDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE subjects ADD COLUMN posterUri TEXT")
                db.execSQL("ALTER TABLE subjects ADD COLUMN backdropUri TEXT")
                db.execSQL("ALTER TABLE subjects ADD COLUMN assistantName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE subjects ADD COLUMN department TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE subjects ADD COLUMN rating REAL")
                db.execSQL("ALTER TABLE subjects ADD COLUMN notes TEXT NOT NULL DEFAULT ''")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `seasons` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `subjectId` INTEGER NOT NULL,
                        `number` INTEGER NOT NULL,
                        `title` TEXT NOT NULL,
                        `description` TEXT NOT NULL DEFAULT '',
                        `posterUri` TEXT,
                        `startDate` INTEGER,
                        `completedDate` INTEGER,
                        `sortOrder` INTEGER NOT NULL DEFAULT 0,
                        `createdAt` INTEGER NOT NULL,
                        FOREIGN KEY(`subjectId`) REFERENCES `subjects`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_seasons_subjectId` ON `seasons` (`subjectId`)")

                db.execSQL(
                    """
                    INSERT INTO seasons (subjectId, number, title, description, sortOrder, createdAt)
                    SELECT id, 1, 'Season 1', '', 0, createdAt FROM subjects
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `lectures_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `subjectId` INTEGER NOT NULL,
                        `seasonId` INTEGER NOT NULL,
                        `number` INTEGER NOT NULL,
                        `title` TEXT NOT NULL,
                        `durationMinutes` INTEGER,
                        `status` TEXT NOT NULL,
                        `sortOrder` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        `thumbnailUri` TEXT,
                        `overview` TEXT NOT NULL DEFAULT '',
                        `instructorName` TEXT NOT NULL DEFAULT '',
                        `assistantName` TEXT NOT NULL DEFAULT '',
                        `lectureDate` INTEGER,
                        `rating` REAL,
                        `notes` TEXT NOT NULL DEFAULT '',
                        `attachmentNote` TEXT NOT NULL DEFAULT '',
                        `createdAt` INTEGER NOT NULL,
                        FOREIGN KEY(`subjectId`) REFERENCES `subjects`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`seasonId`) REFERENCES `seasons`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    INSERT INTO lectures_new (
                        id, subjectId, seasonId, number, title, durationMinutes, status, sortOrder, updatedAt, createdAt
                    )
                    SELECT
                        l.id, l.subjectId, s.id, l.number, l.title, l.durationMinutes, l.status, l.sortOrder, l.updatedAt, l.updatedAt
                    FROM lectures l
                    INNER JOIN seasons s ON s.subjectId = l.subjectId AND s.number = 1
                    """.trimIndent()
                )

                db.execSQL("DROP TABLE lectures")
                db.execSQL("ALTER TABLE lectures_new RENAME TO lectures")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_lectures_subjectId` ON `lectures` (`subjectId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_lectures_seasonId` ON `lectures` (`seasonId`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `source_links` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `subjectId` INTEGER,
                        `lectureId` INTEGER,
                        `title` TEXT NOT NULL,
                        `url` TEXT NOT NULL,
                        `kind` TEXT NOT NULL DEFAULT 'LINK',
                        `createdAt` INTEGER NOT NULL,
                        FOREIGN KEY(`subjectId`) REFERENCES `subjects`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`lectureId`) REFERENCES `lectures`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_source_links_subjectId` ON `source_links` (`subjectId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_source_links_lectureId` ON `source_links` (`lectureId`)")

                db.execSQL("ALTER TABLE study_history ADD COLUMN seasonId INTEGER")
                db.execSQL("ALTER TABLE study_history ADD COLUMN seasonNumber INTEGER")
                db.execSQL("ALTER TABLE study_history ADD COLUMN seasonTitle TEXT NOT NULL DEFAULT ''")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `study_sessions` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `subjectId` INTEGER NOT NULL,
                        `lectureId` INTEGER,
                        `startedAt` INTEGER NOT NULL,
                        `endedAt` INTEGER,
                        `durationSeconds` INTEGER NOT NULL DEFAULT 0,
                        FOREIGN KEY(`subjectId`) REFERENCES `subjects`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`lectureId`) REFERENCES `lectures`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_study_sessions_subjectId` ON `study_sessions` (`subjectId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_study_sessions_lectureId` ON `study_sessions` (`lectureId`)")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE seasons ADD COLUMN rating REAL")
                db.execSQL("ALTER TABLE seasons ADD COLUMN review TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE seasons ADD COLUMN notes TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE source_links ADD COLUMN seasonId INTEGER")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE lectures ADD COLUMN completedAt INTEGER")
                db.execSQL("UPDATE lectures SET completedAt = updatedAt WHERE status = 'COMPLETED'")
                db.execSQL("UPDATE lectures SET status = 'NOT_STARTED' WHERE status = 'PLAN_TO_STUDY'")
                db.execSQL("UPDATE lectures SET status = 'DONE' WHERE status IN ('COMPLETED', 'WATCHED', 'STUDIED')")
                db.execSQL("UPDATE lectures SET status = 'UP_TO' WHERE status = 'REWATCH'")
                // study_history rows are preserved untouched with their original status strings
            }
        }

        fun getInstance(context: Context): StudyTraktDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudyTraktDatabase::class.java,
                    "studytrakt.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
