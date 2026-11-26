package com.studytrakt.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [SubjectEntity::class, LectureEntity::class, StudyHistoryEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class StudyTraktDatabase : RoomDatabase() {
    abstract fun dao(): StudyTraktDao

    companion object {
        @Volatile
        private var instance: StudyTraktDatabase? = null

        fun getInstance(context: Context): StudyTraktDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    StudyTraktDatabase::class.java,
                    "studytrakt.db"
                ).build().also { instance = it }
            }
        }
    }
}
