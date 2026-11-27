package com.example.sherlock.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.sherlock.data.local.db.entities.VersionEntity

@Dao
interface VersionDao {
    @Query("SELECT * FROM versions WHERE caseId = :caseId")
    suspend fun getVersionsByCase(caseId: Int): List<VersionEntity>

    @Insert
    suspend fun insertVersion(version: VersionEntity): Long
}