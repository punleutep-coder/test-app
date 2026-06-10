package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedSquareDao {
    @Query("SELECT * FROM saved_squares ORDER BY `index` ASC")
    fun getAllSquares(): Flow<List<SavedSquare>>
    
    @Query("SELECT * FROM saved_squares ORDER BY `index` ASC")
    suspend fun getAllSquaresDirect(): List<SavedSquare>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(squares: List<SavedSquare>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSquare(square: SavedSquare)

    @Query("UPDATE saved_squares SET isCompleted = :completed, completedAt = :completedAt WHERE `index` = :index")
    suspend fun updateSquareStatus(index: Int, completed: Boolean, completedAt: Long?)

    @Query("DELETE FROM saved_squares")
    suspend fun clearAll()
}

@Dao
interface ArchiveBoxDao {
    @Query("SELECT * FROM archive_boxes ORDER BY id DESC")
    fun getAllArchives(): Flow<List<ArchiveBox>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArchive(archive: ArchiveBox)

    @Query("DELETE FROM archive_boxes")
    suspend fun clearAllArchives()
}

@Dao
interface StreakDateDao {
    @Query("SELECT * FROM streak_dates ORDER BY dateString ASC")
    fun getAllStreakDates(): Flow<List<StreakDate>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDate(date: StreakDate)

    @Query("DELETE FROM streak_dates")
    suspend fun clearAllStreakDates()
}
