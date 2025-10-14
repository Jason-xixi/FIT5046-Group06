package com.example.fit5046assignment.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// com.example.fit5046assignment.data.User
@Entity(tableName = "users")
data class User(
    @PrimaryKey val uid: String,        // Firebase Auth uid
    val name: String,
    val email: String,
    val nickname: String? = null,
    val gender: String? = null,
    val age: Int? = null,
    val height: Double? = null,
    val weight: Double? = null,
    val updatedAt: Long = System.currentTimeMillis()
)
