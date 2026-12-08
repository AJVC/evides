package com.example.evides.data.room

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "evidence", indices = [Index("ciNumber")])
data class EvidenceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ciNumber: String,
    val type: String,
    val uri: String,
    val latitude: Double?,
    val longitude: Double?,
    val createdAt: Long,
    val note: String
)