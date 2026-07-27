package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "winners")
data class WinnerEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val monthYear: String, // e.g., "July 2026"
    val memberId: Long,
    val memberName: String,
    val amount: Double = 200000.0,
    val winDate: String,
    val notes: String = ""
)
