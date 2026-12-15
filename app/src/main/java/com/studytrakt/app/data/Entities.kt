package com.studytrakt.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val teacherName: String = "",
    val semester: String = "",
    val coverColorHex: Long = 0xFFED1C24,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val posterUri: String? = null,
    val backdropUri: String? = null,
    val assistantName: String = "",
    val department: String = "",
    val rating: Float? = null,
    val notes: String = ""
)

@Entity(
    tableName = "seasons",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("subjectId")]
)
data class SeasonEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long,
    val number: Int,
    val title: String,
    val description: String = "",
    val posterUri: String? = null,
    val startDate: Long? = null,
    val completedDate: Long? = null,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val rating: Float? = null,
    val review: String = "",
    val notes: String = ""
)

@Entity(
    tableName = "lectures",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = SeasonEntity::class,
            parentColumns = ["id"],
            childColumns = ["seasonId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("subjectId"), Index("seasonId")]
)
data class LectureEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long,
    val seasonId: Long,
    val number: Int,
    val title: String,
    val durationMinutes: Int? = null,
    val status: LectureStatus = LectureStatus.NOT_STARTED,
    val sortOrder: Int = 0,
    val updatedAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null,
    val thumbnailUri: String? = null,
    val overview: String = "",
    val instructorName: String = "",
    val assistantName: String = "",
    val lectureDate: Long? = null,
    val rating: Float? = null,
    val notes: String = "",
    val attachmentNote: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "source_links",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = LectureEntity::class,
            parentColumns = ["id"],
            childColumns = ["lectureId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("subjectId"), Index("lectureId")]
)
data class SourceLinkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long? = null,
    val seasonId: Long? = null,
    val lectureId: Long? = null,
    val title: String,
    val url: String,
    val kind: String = "LINK",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "study_history",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = LectureEntity::class,
            parentColumns = ["id"],
            childColumns = ["lectureId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("subjectId"), Index("lectureId"), Index("timestamp")]
)
data class StudyHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long,
    val lectureId: Long,
    val subjectName: String,
    val lectureTitle: String,
    val lectureNumber: Int,
    val previousStatus: String?,
    val newStatus: String,
    val timestamp: Long = System.currentTimeMillis(),
    val seasonId: Long? = null,
    val seasonNumber: Int? = null,
    val seasonTitle: String = ""
)

@Entity(
    tableName = "study_sessions",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = LectureEntity::class,
            parentColumns = ["id"],
            childColumns = ["lectureId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("subjectId"), Index("lectureId")]
)
data class StudySessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long,
    val lectureId: Long? = null,
    val startedAt: Long,
    val endedAt: Long? = null,
    val durationSeconds: Long = 0L
)
