package com.example.fit5046assignment

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fit5046assignment.data.User
import com.example.fit5046assignment.data.plant.PlantedTreeRecord
import com.example.fit5046assignment.data.plant.PlantedTreeRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PlantRecordViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PlantedTreeRepository(application)
    private val _records = MutableStateFlow<List<PlantedTreeRecord>>(emptyList())
    val records: StateFlow<List<PlantedTreeRecord>> = _records.asStateFlow()

    private var currentUserId: String? = null
    private var observeJob: Job? = null

    fun onUserChanged(user: User?) {
        currentUserId = user?.uid
        observeJob?.cancel()
        if (user == null) {
            _records.value = emptyList()
            return
        }
        observeJob = viewModelScope.launch {
            repository.observeRecords(user.uid).collect { list ->
                _records.value = list
            }
        }
    }

    fun addRecord(treeName: String, points: Int) {
        val uid = currentUserId ?: return
        viewModelScope.launch {
            repository.insertRecord(uid, treeName, points)
        }
    }

    fun deleteRecord(recordId: Long) {
        val uid = currentUserId ?: return
        viewModelScope.launch {
            repository.deleteRecord(uid, recordId)
        }
    }
}
