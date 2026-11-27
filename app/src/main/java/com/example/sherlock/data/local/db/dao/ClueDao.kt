package com.example.sherlock.data.local.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.sherlock.data.local.db.entities.ClueEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ClueDao {
    @Query("SELECT * FROM clues WHERE caseId = :caseId")
    fun getCluesByCaseFlow(caseId: Int): Flow<List<ClueEntity>>
    @Query("SELECT * FROM clues WHERE isFound = 1")
    fun getAllFoundCluesFlow(): Flow<List<ClueEntity>>
    @Query("SELECT * FROM clues WHERE id = :clueId")
    suspend fun getClueById(clueId: Int): ClueEntity?

    @Insert
    suspend fun insertClue(clue: ClueEntity): Long

    @Update
    suspend fun updateClue(clue: ClueEntity)

    @Delete
    suspend fun deleteClue(clue: ClueEntity)
}