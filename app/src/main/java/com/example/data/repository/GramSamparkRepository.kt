package com.example.data.repository

import com.example.data.database.ComplaintDao
import com.example.data.database.PollDao
import com.example.data.model.Complaint
import com.example.data.model.PollState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class GramSamparkRepository(
    private val complaintDao: ComplaintDao,
    private val pollDao: PollDao
) {
    val allComplaints: Flow<List<Complaint>> = complaintDao.getAllComplaints()

    suspend fun insertComplaint(complaint: Complaint) {
        complaintDao.insertComplaint(complaint)
    }

    suspend fun updateComplaintStatus(id: Int, status: String) {
        complaintDao.updateComplaintStatus(id, status)
    }

    suspend fun deleteComplaintById(id: Int) {
        complaintDao.deleteComplaintById(id)
    }

    fun getPoll(question: String): Flow<PollState?> {
        return pollDao.getPoll(question)
    }

    suspend fun initDefaultPoll(question: String, startYes: Int, startNo: Int) {
        // Collect once or query once
        val existing = pollDao.getPoll(question).firstOrNull()
        if (existing == null) {
            pollDao.insertOrUpdatePoll(
                PollState(
                    question = question,
                    yesCount = startYes,
                    noCount = startNo,
                    userVote = null
                )
            )
        }
    }

    suspend fun submitVote(question: String, voteOption: String) {
        // Retrieve current state or create new
        val currentPoll = pollDao.getPoll(question).firstOrNull() ?: PollState(
            question = question,
            yesCount = 24, // custom seed
            noCount = 11,
            userVote = null
        )

        val previousVote = currentPoll.userVote
        var yesDiff = 0
        var noDiff = 0
        var newVote: String? = voteOption

        if (previousVote == voteOption) {
            // User click same option -> remove vote (toggle off)
            if (voteOption == "YES") yesDiff = -1 else noDiff = -1
            newVote = null
        } else {
            // User changes vote or votes first time
            if (previousVote == "YES") yesDiff = -1
            if (previousVote == "NO") noDiff = -1

            if (voteOption == "YES") yesDiff += 1
            if (voteOption == "NO") noDiff += 1
        }

        val updatedPoll = currentPoll.copy(
            yesCount = (currentPoll.yesCount + yesDiff).coerceAtLeast(0),
            noCount = (currentPoll.noCount + noDiff).coerceAtLeast(0),
            userVote = newVote
        )
        pollDao.insertOrUpdatePoll(updatedPoll)
    }
}
