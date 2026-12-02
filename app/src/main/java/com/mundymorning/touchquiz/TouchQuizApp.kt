package com.mundymorning.touchquiz

import android.app.Application
import com.mundymorning.touchquiz.data.AppDatabase
import com.mundymorning.touchquiz.data.Repository

class TouchQuizApp : Application() {
    lateinit var repository: Repository
    override fun onCreate() {
        super.onCreate()
        val db = AppDatabase.get(this)
        repository = Repository(db)
    }
}
