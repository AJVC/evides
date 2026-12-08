package com.example.evides.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface CiFolderDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insert(folder: CiFolderEntity): Long

    @Query("SELECT * FROM ci_folder WHERE number = :number")
    fun getByNumber(number: String): CiFolderEntity?
}