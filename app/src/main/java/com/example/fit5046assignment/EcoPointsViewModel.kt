package com.example.fit5046assignment

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fit5046assignment.data.eco.EcoPointsRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

class EcoPointsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = EcoPointsRepository(application)
    private val _events = MutableSharedFlow<EcoPointsEvent>(extraBufferCapacity = 1)
    val events: SharedFlow<EcoPointsEvent> = _events.asSharedFlow()

    fun setEcoPoints(userId: String, points: Int) {
        viewModelScope.launch {
            runCatching {
                repository.setEcoPoints(userId, points)
            }.onSuccess {
                _events.tryEmit(EcoPointsEvent.Success(points))
            }.onFailure { error ->
                _events.tryEmit(EcoPointsEvent.Error(error))
            }
        }
    }

    sealed interface EcoPointsEvent {
        data class Success(val points: Int) : EcoPointsEvent
        data class Error(val throwable: Throwable) : EcoPointsEvent
    }
}
