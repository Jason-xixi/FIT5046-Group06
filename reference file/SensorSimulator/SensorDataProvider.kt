package com.example.sensorsimulator

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlin.random.Random

class SensorDataProvider {
    private val refreshIntervalMs: Long = 1000

    fun sensorDataFlow(): Flow<Int> {
        val tempFlow: Flow<Int> = flow {
        while (true) {
            val randomValue = Random.nextInt(5, 40)
            emit(randomValue)
            delay(refreshIntervalMs)
        }
         }
        return tempFlow
    }
}
