package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.model.Complaint
import com.example.data.model.PollState
import com.example.data.repository.GramSamparkRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GramSamparkViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GramSamparkRepository
    val allComplaints: StateFlow<List<Complaint>>
    val activePoll: StateFlow<PollState?>

    val pollQuestion = "Should we install new solar street lights in all major village junctions?"

    init {
        val database = AppDatabase.getDatabase(application)
        repository = GramSamparkRepository(database.complaintDao(), database.pollDao())
        allComplaints = repository.allComplaints.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        activePoll = repository.getPoll(pollQuestion).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        // Seed default poll counts and demo complaints if DB is empty
        viewModelScope.launch {
            repository.initDefaultPoll(pollQuestion, 42, 18)
            seedDemoComplaintsIfNeed()
        }
    }

    private suspend fun seedDemoComplaintsIfNeed() {
        // Collect complaints from database to check if empty
        // We'll just check once
        val db = AppDatabase.getDatabase(getApplication())
        val currentSize = db.complaintDao().getAllComplaints().stateIn(viewModelScope).value.size
        if (currentSize == 0) {
            repository.insertComplaint(
                Complaint(
                    category = "Water Supply",
                    description = "Leakage detected in the pipeline near Panchayat Bhavan. Water is being wasted since morning.",
                    landmark = "Opposite Panchayat Bhavan",
                    status = "Under Review",
                    citizenName = "Ramesh Kumar"
                )
            )
            repository.insertComplaint(
                Complaint(
                    category = "Waste Management",
                    description = "Garbage piling up outside the local primary school. Smells terrible and needs clearing immediately.",
                    landmark = "Primary School Main Entrance",
                    status = "Submitted",
                    citizenName = "Sita Devi"
                )
            )
            repository.insertComplaint(
                Complaint(
                    category = "Road Infrastructure",
                    description = "Potholes on the main connector road entering the village. Dangerous for motorbikes.",
                    landmark = "Near Village Arch Entrance",
                    status = "Resolved",
                    citizenName = "Rajesh Patel"
                )
            )
        }
    }

    fun submitComplaint(category: String, description: String, landmark: String, citizenName: String) {
        viewModelScope.launch {
            repository.insertComplaint(
                Complaint(
                    category = category,
                    description = description,
                    landmark = landmark,
                    status = "Submitted",
                    citizenName = citizenName.ifBlank { "Anonymous Citizen" }
                )
            )
        }
    }

    fun updateStatus(id: Int, status: String) {
        viewModelScope.launch {
            repository.updateComplaintStatus(id, status)
        }
    }

    fun deleteComplaint(id: Int) {
        viewModelScope.launch {
            repository.deleteComplaintById(id)
        }
    }

    fun voteYes() {
        viewModelScope.launch {
            repository.submitVote(pollQuestion, "YES")
        }
    }

    fun voteNo() {
        viewModelScope.launch {
            repository.submitVote(pollQuestion, "NO")
        }
    }
}

class GramSamparkViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GramSamparkViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GramSamparkViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
