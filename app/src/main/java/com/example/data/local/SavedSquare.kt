package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_squares")
data class SavedSquare(
    @PrimaryKey val index: Int,
    val value: Int,
    val isCompleted: Boolean,
    val completedAt: Long? = null
)
