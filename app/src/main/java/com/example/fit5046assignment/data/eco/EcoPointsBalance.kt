package com.example.fit5046assignment.data.eco

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "eco_points_balance")
data class EcoPointsBalance(
    @PrimaryKey val id: Int = 0,
    val points: Int
)
