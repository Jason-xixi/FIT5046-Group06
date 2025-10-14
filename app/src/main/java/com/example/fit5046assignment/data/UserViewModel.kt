package com.example.fit5046assignment.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel

@Suppress("unused")
class ProfileViewModel(app: Application) : AndroidViewModel(app) {
    private val repo by lazy {
        val db = AppDatabase.getDatabase(app)
        UserRepository(db.userDao())
    }

    @Suppress("unused")
    suspend fun load(uid: String) = repo.loadByUid(uid)

    @Suppress("unused")
    suspend fun save(user: User) = repo.save(user)
}
