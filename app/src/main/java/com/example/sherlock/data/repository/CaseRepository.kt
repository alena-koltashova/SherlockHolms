package com.example.sherlock.data.repository

import com.example.sherlock.data.local.db.dao.CaseDao
import com.example.sherlock.data.local.db.entities.CaseEntity
import kotlinx.coroutines.flow.Flow

class CaseRepository(private val caseDao: CaseDao) {
    val allCases: Flow<List<CaseEntity>> = caseDao.getAllCasesFlow()
}