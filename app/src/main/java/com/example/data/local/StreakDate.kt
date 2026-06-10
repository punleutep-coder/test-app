package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "streak_dates")
data class StreakDate(
    @PrimaryKey val dateString: String // "yyyy-MM-dd"
)
