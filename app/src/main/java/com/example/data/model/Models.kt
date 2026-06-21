package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "complaints")
data class Complaint(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String, // Water Supply, Road Infrastructure, Waste Management, Electrical, etc.
    val description: String,
    val landmark: String = "",
    val status: String = "Submitted", // Submitted, Under Review, In Progress, Resolved
    val timestamp: Long = System.currentTimeMillis(),
    val citizenName: String = "Citizen"
) {
    // Unique readable complaint ID format, e.g. GS-2026-042
    val formattedId: String
        get() = "GS-${1000 + id}"
}

@Entity(tableName = "polls")
data class PollState(
    @PrimaryKey val question: String,
    val yesCount: Int = 0,
    val noCount: Int = 0,
    val userVote: String? = null // "YES", "NO", or null
)
