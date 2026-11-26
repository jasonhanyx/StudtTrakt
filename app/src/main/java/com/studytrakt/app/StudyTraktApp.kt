package com.studytrakt.app

import android.app.Application
import com.studytrakt.app.data.StudyRepository
import com.studytrakt.app.data.StudyTraktDatabase

class StudyTraktApp : Application() {
    val database: StudyTraktDatabase by lazy { StudyTraktDatabase.getInstance(this) }
    val repository: StudyRepository by lazy { StudyRepository(database.dao()) }
}
