package com.example.sherlock.data.local.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cases")
data class CaseEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val imageName: String,
    val status: String,
    val cluesFound: Int = 0,
    val totalClues: Int = 0
)