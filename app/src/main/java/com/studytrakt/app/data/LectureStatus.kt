package com.studytrakt.app.data

enum class LectureStatus(val label: String) {
    NOT_STARTED("Not Started"),
    UP_TO("Up To"),
    DONE("Done"),
    CANCELED("Canceled");

    val isActivityFilterable: Boolean
        get() = this != NOT_STARTED

    companion object {
        fun fromRaw(raw: String?): LectureStatus = when (raw) {
            "UP_TO", "REWATCH" -> UP_TO
            "DONE", "COMPLETED", "WATCHED", "STUDIED" -> DONE
            "CANCELED" -> CANCELED
            else -> NOT_STARTED
        }

        fun displayLabel(raw: String?): String = when (raw) {
            "UP_TO" -> UP_TO.label
            "DONE" -> DONE.label
            "CANCELED" -> CANCELED.label
            "NOT_STARTED" -> NOT_STARTED.label
            "PLAN_TO_STUDY" -> "Plan to Study"
            "WATCHED" -> "Watched"
            "STUDIED" -> "Studied"
            "COMPLETED" -> "Completed"
            "REWATCH" -> "Rewatch"
            else -> raw ?: NOT_STARTED.label
        }
    }
}
