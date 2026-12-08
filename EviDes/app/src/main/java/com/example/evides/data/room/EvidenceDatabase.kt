package com.example.evides.data.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [EvidenceEntity::class, CiFolderEntity::class],
    version = 1,
    exportSchema = false
)
abstract class EvidenceDatabase : RoomDatabase() {

    abstract fun evidenceDao(): EvidenceDao

    abstract fun ciFolderDao(): CiFolderDao

    companion object {
        private var instance: EvidenceDatabase? = null

        fun getInstance(context: Context): EvidenceDatabase {
            if (instance == null) {
                instance = Room.databaseBuilder(
                    context.applicationContext,
                    EvidenceDatabase::class.java,
                    "evides.db"
                ).allowMainThreadQueries().build()
            }
            return instance!!
        }
    }
}