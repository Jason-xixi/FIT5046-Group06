package com.example.sensorsimulator

import kotlinx.coroutines.flow.Flow

class SensorRepository(private val dataProvider: SensorDataProvider) {

    //fun getSensorData(): Flow<Int> = dataProvider.sensorDataFlow()

    fun getSensorData(): Flow<Int> {
        return dataProvider.sensorDataFlow()
    }

}
