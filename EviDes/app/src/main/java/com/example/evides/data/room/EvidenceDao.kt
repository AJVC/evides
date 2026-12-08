package com.example.evides.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface EvidenceDao {

    @Insert
    fun insert(evidence: EvidenceEntity): Long

    @Query("SELECT * FROM evidence WHERE ciNumber = :ci ORDER BY id")
    fun getByCi(ci: String): List<EvidenceEntity>

    @Query("SELECT * FROM evidence WHERE ciNumber = :ci AND type = :type ORDER BY id")
    fun getByCiAndType(ci: String, type: String): List<EvidenceEntity>

    @Query("SELECT * FROM evidence WHERE id = :id")
    fun getById(id: Long): EvidenceEntity?

    @Update
    fun update(evidence: EvidenceEntity): Int

    @Query("DELETE FROM evidence WHERE id = :id")
    fun deleteById(id: Long): Int
}