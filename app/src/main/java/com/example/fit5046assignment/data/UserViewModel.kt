package com.example.fit5046assignment.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel

class ProfileViewModel(app: Application) : AndroidViewModel(app) {
    private val repo by lazy {
        val db = AppDatabase.getDatabase(app)
        UserRepository(db.userDao())
    }

    suspend fun load(uid: String) = repo.loadByUid(uid)
    suspend fun save(user: User) = repo.save(user)
}