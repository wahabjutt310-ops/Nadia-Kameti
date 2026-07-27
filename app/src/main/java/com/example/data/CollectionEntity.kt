package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "collections")
data class CollectionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val memberId: Long,
    val monthYear: String, // e.g., "July 2026"
    val amount: Double = 10000.0,
    val isPaid: Boolean = false,
    val paymentDate: String = "",
    val paymentMethod: String = "Cash",
    val notes: String = ""
)
