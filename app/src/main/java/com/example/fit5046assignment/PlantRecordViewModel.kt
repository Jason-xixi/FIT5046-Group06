package com.example.fit5046assignment

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel

data class PlantRecord(
    val timestamp: Long,
    val treeName: String,
    val points: Int
)

class PlantRecordViewModel : ViewModel() {
    private val _records = mutableStateListOf<PlantRecord>()
    val records: List<PlantRecord> get() = _records

    fun addRecord(treeName: String, points: Int) {
        _records.add(
            PlantRecord(
                timestamp = System.currentTimeMillis(),
                treeName = treeName,
                points = points
            )
        )
    }
}
