package com.example.sherlock.ui.screens.cases

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sherlock.SherlockApplication
import com.example.sherlock.data.local.db.entities.CaseEntity
import com.example.sherlock.data.repository.CaseRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class CaseViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: CaseRepository
    init {
        val database = (application as SherlockApplication).database
        repository = CaseRepository(database.caseDao())
    }

    val cases: StateFlow<List<CaseEntity>> = repository.allCases
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
}