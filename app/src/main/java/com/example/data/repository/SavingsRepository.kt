package com.example.data.repository

import com.example.data.local.*
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.*

class SavingsRepository(
    private val savedSquareDao: SavedSquareDao,
    private val archiveBoxDao: ArchiveBoxDao,
    private val streakDateDao: StreakDateDao
) {
    val allSquares: Flow<List<SavedSquare>> = savedSquareDao.getAllSquares()
    val archives: Flow<List<ArchiveBox>> = archiveBoxDao.getAllArchives()
    val streakDates: Flow<List<StreakDate>> = streakDateDao.getAllStreakDates()

    private fun getTodayDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    suspend fun getSquaresDirect(): List<SavedSquare> {
        return savedSquareDao.getAllSquaresDirect()
    }

    suspend fun setupNewBoard(values: List<Int>) {
        savedSquareDao.clearAll()
        val squares = values.mapIndexed { index, value ->
            SavedSquare(
                index = index,
                value = value,
                isCompleted = false,
                completedAt = null
            )
        }
        savedSquareDao.insertAll(squares)
    }

    suspend fun insertCustomSquares(squares: List<SavedSquare>) {
        savedSquareDao.clearAll()
        savedSquareDao.insertAll(squares)
    }

    suspend fun toggleSquare(index: Int, value: Int, isCompleted: Boolean) {
        val completedAt = if (isCompleted) System.currentTimeMillis() else null
        savedSquareDao.updateSquareStatus(index, isCompleted, completedAt)
        
        if (isCompleted) {
            val dateStr = getTodayDateString()
            streakDateDao.insertDate(StreakDate(dateStr))
        }
    }

    suspend fun markSquareDirect(index: Int, isCompleted: Boolean) {
        val completedAt = if (isCompleted) System.currentTimeMillis() else null
        savedSquareDao.updateSquareStatus(index, isCompleted, completedAt)
        if (isCompleted) {
            val dateStr = getTodayDateString()
            streakDateDao.insertDate(StreakDate(dateStr))
        }
    }

    suspend fun bulkDeposit(indicesToMark: List<Int>) {
        val dateStr = getTodayDateString()
        indicesToMark.forEach { index ->
            savedSquareDao.updateSquareStatus(index, true, System.currentTimeMillis())
        }
        if (indicesToMark.isNotEmpty()) {
            streakDateDao.insertDate(StreakDate(dateStr))
        }
    }

    suspend fun archiveActiveBox(target: Int, currency: String, count: Int) {
        val archive = ArchiveBox(
            archivedDate = getTodayDateString(),
            target = target,
            currency = currency,
            squaresCount = count
        )
        archiveBoxDao.insertArchive(archive)
        savedSquareDao.clearAll()
    }

    suspend fun clearCurrentBoard() {
        // Keeps the same squares but resets completed flags
        val current = savedSquareDao.getAllSquaresDirect()
        val resetSquares = current.map {
            it.copy(isCompleted = false, completedAt = null)
        }
        savedSquareDao.clearAll()
        savedSquareDao.insertAll(resetSquares)
    }

    suspend fun clearHistoryAndProgress() {
        savedSquareDao.clearAll()
        archiveBoxDao.clearAllArchives()
        streakDateDao.clearAllStreakDates()
    }
}
