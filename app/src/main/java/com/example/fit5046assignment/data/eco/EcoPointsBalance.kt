package com.example.fit5046assignment.data.eco

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "eco_points_balance")
data class EcoPointsBalance(
    @PrimaryKey val userId: String,
    val points: Int
)
