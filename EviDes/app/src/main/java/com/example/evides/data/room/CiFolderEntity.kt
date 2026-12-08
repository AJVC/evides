package com.example.evides.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ci_folder")
data class CiFolderEntity(
    @PrimaryKey val number: String,
    val createdAt: Long
)