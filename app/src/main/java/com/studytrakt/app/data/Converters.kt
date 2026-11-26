package com.studytrakt.app.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromStatus(status: LectureStatus): String = status.name

    @TypeConverter
    fun toStatus(value: String): LectureStatus =
        LectureStatus.entries.firstOrNull { it.name == value } ?: LectureStatus.PLAN_TO_STUDY
}
