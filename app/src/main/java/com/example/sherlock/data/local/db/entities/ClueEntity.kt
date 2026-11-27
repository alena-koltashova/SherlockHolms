package com.example.sherlock.data.local.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "clues")
data class ClueEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val caseId: Int,
    val title: String,
    val description: String,
    val details: String,
    val imageName: String,
    val isFound: Boolean = false,
    val isAddedToCase: Boolean = false,
    val isChecked: Boolean = false,
    val isImportant: Boolean = false
)