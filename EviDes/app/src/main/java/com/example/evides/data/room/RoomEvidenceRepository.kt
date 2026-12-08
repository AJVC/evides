package com.example.evides.data.room

import android.content.Context
import com.example.evides.domain.model.CiFolder
import com.example.evides.domain.model.Evidence
import com.example.evides.domain.model.EvidenceType
import com.example.evides.domain.repository.EvidenceRepository

class RoomEvidenceRepository(context: Context) : EvidenceRepository {

    private val database = EvidenceDatabase.getInstance(context)
    private val evidenceDao = database.evidenceDao()
    private val folderDao = database.ciFolderDao()

    override fun getFolder(number: String): CiFolder? {
        val entity = folderDao.getByNumber(number) ?: return null
        return CiFolder(entity.number, entity.createdAt)
    }

    override fun createFolder(number: String): CiFolder {
        val createdAt = System.currentTimeMillis()
        folderDao.insert(CiFolderEntity(number, createdAt))
        return getFolder(number) ?: CiFolder(number, createdAt)
    }

    override fun getEvidences(number: String, type: EvidenceType?): List<Evidence> {
        val list = if (type == null) {
            evidenceDao.getByCi(number)
        } else {
            evidenceDao.getByCiAndType(number, type.name)
        }
        return list.map { toDomain(it) }
    }

    override fun addEvidence(evidence: Evidence): Evidence {
        val newId = evidenceDao.insert(toEntity(evidence.copy(id = 0)))
        return evidence.copy(id = newId)
    }

    override fun getEvidenceById(id: Long): Evidence? =
        evidenceDao.getById(id)?.let { toDomain(it) }

    override fun updateEvidence(evidence: Evidence): Boolean =
        evidenceDao.update(toEntity(evidence)) > 0

    override fun deleteEvidence(id: Long): Boolean =
        evidenceDao.deleteById(id) > 0

    private fun toDomain(entity: EvidenceEntity): Evidence = Evidence(
        id = entity.id,
        ciNumber = entity.ciNumber,
        type = EvidenceType.valueOf(entity.type),
        uri = entity.uri,
        latitude = entity.latitude,
        longitude = entity.longitude,
        createdAt = entity.createdAt,
        note = entity.note
    )

    private fun toEntity(evidence: Evidence): EvidenceEntity = EvidenceEntity(
        id = evidence.id,
        ciNumber = evidence.ciNumber,
        type = evidence.type.name,
        uri = evidence.uri,
        latitude = evidence.latitude,
        longitude = evidence.longitude,
        createdAt = evidence.createdAt,
        note = evidence.note
    )
}