package com.example.sherlock.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.sherlock.data.local.db.entities.CaseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CaseDao {
    @Query("SELECT * FROM cases")
    fun getAllCasesFlow(): Flow<List<CaseEntity>>

    @Query("SELECT * FROM cases WHERE id = :caseId")
    suspend fun getCaseById(caseId: Int): CaseEntity?

    // Новый метод: ищет дело, которое сейчас в процессе
    @Query("SELECT * FROM cases WHERE status = 'IN_PROGRESS' LIMIT 1")
    suspend fun getActiveCase(): CaseEntity?

    @Insert
    suspend fun insertCase(caseEntity: CaseEntity): Long

    @Update
    suspend fun updateCase(caseEntity: CaseEntity)
}