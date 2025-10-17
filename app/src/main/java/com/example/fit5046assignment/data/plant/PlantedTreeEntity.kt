package com.example.fit5046assignment.data.plant

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "planted_trees")
data class PlantedTreeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val treeName: String,
    val points: Int,
    val plantedAt: Long
)
