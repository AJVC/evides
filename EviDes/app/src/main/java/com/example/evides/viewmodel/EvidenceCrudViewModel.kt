package com.example.evides.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import com.example.evides.data.room.RoomEvidenceRepository
import com.example.evides.domain.model.CiFolder
import com.example.evides.domain.model.Evidence
import com.example.evides.domain.model.EvidenceType
import com.example.evides.domain.repository.EvidenceRepository

class EvidenceCrudViewModel : ViewModel() {
    companion object {
        private lateinit var repository: EvidenceRepository

        fun init(context: Context) {
            if (!::repository.isInitialized) {
                repository = RoomEvidenceRepository(context)
            }
        }

        fun getFolder(number: String): CiFolder? {
            return repository.getFolder(number)
        }

        fun createFolder(number: String): CiFolder {
            return repository.createFolder(number)
        }

        fun getEvidenceById(id: Long): Evidence? {
            return repository.getEvidenceById(id)
        }
        fun getEvidencesByCi(ci: String): List<Evidence> {
            return repository.getEvidences(ci)
        }

        fun getEvidencesByCiAndType(ci: String, type: EvidenceType?): List<Evidence> {
            return repository.getEvidences(ci, type)
        }

        fun saveEvidence(evidence: Evidence): Evidence {
            return repository.addEvidence(evidence)
        }

        fun updateEvidence(evidence: Evidence): Boolean {
            return repository.updateEvidence(evidence)
        }

        fun removeEvidence(id: Long): Boolean {
            return repository.deleteEvidence(id)
        }
    }
}