package com.studytrakt.app.data

enum class LectureStatus(val label: String) {
    PLAN_TO_STUDY("Plan to Study"),
    WATCHED("Watched"),
    STUDIED("Studied"),
    COMPLETED("Completed"),
    REWATCH("Rewatch");

    val isActivityFilterable: Boolean
        get() = this != PLAN_TO_STUDY
}
