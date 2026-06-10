package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "archive_boxes")
data class ArchiveBox(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val archivedDate: String, // "yyyy-MM-dd"
    val target: Int,
    val currency: String,
    val squaresCount: Int
)
