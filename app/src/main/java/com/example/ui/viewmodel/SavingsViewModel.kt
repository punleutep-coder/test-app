package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.util.Base64
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.local.ArchiveBox
import com.example.data.local.SavedSquare
import com.example.data.local.StreakDate
import com.example.data.repository.SavingsRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

data class UserConfig(
    val lang: String = "en",
    val cur: String = "EUR",
    val target: Int = 10000,
    val freq: String = "daily",
    val theme: String = "light"
)

data class CurrencyInfo(
    val code: String,
    val symbol: String,
    val isAfter: Boolean,
    val separator: String
)

class SavingsViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = SavingsRepository(
        db.savedSquareDao(),
        db.archiveBoxDao(),
        db.streakDateDao()
    )

    private val prefs = application.getSharedPreferences("sparbox_prefs", Context.MODE_PRIVATE)

    // Expose config state
    private val _config = MutableStateFlow(loadConfig())
    val config: StateFlow<UserConfig> = _config.asStateFlow()

    // Database Flows
    val squares: StateFlow<List<SavedSquare>> = repository.allSquares
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val archives: StateFlow<List<ArchiveBox>> = repository.archives
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val streakDates: StateFlow<List<StreakDate>> = repository.streakDates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Cache state for suggested random square index
    private val _suggestedIndex = MutableStateFlow<Int?>(null)
    val suggestedIndex: StateFlow<Int?> = _suggestedIndex.asStateFlow()

    // Currency metadata mapping
    val currencies = mapOf(
        "EUR" to CurrencyInfo("EUR", "€", true, "."),
        "USD" to CurrencyInfo("USD", "$", false, ","),
        "GBP" to CurrencyInfo("GBP", "£", false, ","),
        "KHR" to CurrencyInfo("KHR", "៛", true, ","),
        "JPY" to CurrencyInfo("JPY", "¥", false, ",")
    )

    // Save Frequency Days Multipliers
    val freqDays = mapOf(
        "daily" to 1,
        "weekly" to 7,
        "monthly" to 30
    )

    private val BASE_VALUES = listOf(
        200,5,10,10,5,100,5,20,5,100,20,5,20,50,50,5,10,100,5,20,10,5,20,5,10,20,10,20,5,50,20,20,100,5,10,5,50,20,20,200,5,200,5,10,20,5,100,50,50,20,200,200,100,20,10,20,10,50,5,10,20,5,10,5,5,10,20,10,10,5,50,5,50,5,5,200,10,20,5,50,20,5,10,20,10,5,20,10,100,50,100,50,50,20,5,100,50,100,20,5,20,500,10,5,10,20,5,100,5,20,100,5,10,5,50,100,5,20,50,50,20,50,10,20,200,5,50,10,10,10,5,5,10,20,20,10,500,5,10,20,500,20,5,50,5,20,20,200,5,20,20,5,10,50,200,5,20,100,50,50,20,5,20,5,50,50,20,5,20,20,5,10,5,5,100,100,5,200,20,5,20,50,10,5,50,100,50,50,10,5,5,10,50,20,10,100,200,5,5,100,20,200,5,20,5,5,20,20,100,5,20,5,5,50,20,5,20,10,20,5,5,100,5,20,10,5,10,20,5,20,5,20,5,10,20,5,20,5,100,5,20,10,100,5,10,100,5,10,5,100,20,10,5,20
    )

    init {
        viewModelScope.launch {
            val existing = repository.getSquaresDirect()
            if (existing.isEmpty() && _config.value.target > 0) {
                regenerateBoard()
            }
        }

        // Observe squares to update suggested index automatically
        viewModelScope.launch {
            squares.collect { activeSquares ->
                if (activeSquares.isNotEmpty()) {
                    recalculateSuggestions(activeSquares)
                }
            }
        }
    }

    private fun loadConfig(): UserConfig {
        return UserConfig(
            lang = prefs.getString("lang", "en") ?: "en",
            cur = prefs.getString("cur", "EUR") ?: "EUR",
            target = prefs.getInt("target", 10000),
            freq = prefs.getString("freq", "daily") ?: "daily",
            theme = prefs.getString("theme", "light") ?: "light"
        )
    }

    private fun saveConfigValue(action: (UserConfig) -> UserConfig) {
        val updated = action(_config.value)
        _config.value = updated
        prefs.edit()
            .putString("lang", updated.lang)
            .putString("cur", updated.cur)
            .putInt("target", updated.target)
            .putString("freq", updated.freq)
            .putString("theme", updated.theme)
            .apply()
    }

    fun setTheme(theme: String) {
        saveConfigValue { it.copy(theme = theme) }
    }

    fun updateSetup(lang: String, cur: String, target: Int, freq: String) {
        val isTargetChanged = target != _config.value.target || freq != _config.value.freq
        saveConfigValue { it.copy(lang = lang, cur = cur, target = target, freq = freq) }
        
        if (isTargetChanged) {
            viewModelScope.launch {
                prefs.edit().remove("active_suggested_id").apply()
                _suggestedIndex.value = null
                regenerateBoard()
            }
        } else {
            // Recalculate if limit parameters changed (weekly/monthly -> daily cap updates)
            viewModelScope.launch {
                val current = repository.getSquaresDirect()
                recalculateSuggestions(current)
            }
        }
    }

    private suspend fun regenerateBoard() {
        val newValues = generateBoardValues(_config.value.target)
        repository.setupNewBoard(newValues)
    }

    private fun generateBoardValues(target: Int): List<Int> {
        val out = mutableListOf<Int>()
        var sum = 0
        var i = 0
        while (sum < target) {
            var v = BASE_VALUES[i % BASE_VALUES.size]
            if (sum + v > target) {
                v = target - sum
            }
            out.add(v)
            sum += v
            i++
            if (out.size > 6000) break
        }
        return out
    }

    fun formatMoney(amount: Double): String {
        val info = currencies[_config.value.cur] ?: CurrencyInfo("EUR", "€", true, ".")
        val formattedNumber = String.format(Locale.US, "%,.0f", amount)
            .replace(",", info.separator)
        return if (info.isAfter) {
            "$formattedNumber\u202F${info.symbol}"
        } else {
            "${info.symbol}$formattedNumber"
        }
    }

    fun toggleSquare(index: Int, blockIfInvalid: () -> Unit, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val list = squares.value
            val item = list.find { it.index == index } ?: return@launch
            val nextComp = !item.isCompleted

            // Validate smart cap (Daily is capped at 100 max)
            if (nextComp && _config.value.freq == "daily" && item.value > 100) {
                blockIfInvalid()
                return@launch
            }

            repository.toggleSquare(index, item.value, nextComp)
            val currentCachedSuggested = prefs.getInt("active_suggested_id", -1)
            if (index == currentCachedSuggested) {
                _suggestedIndex.value = null
                prefs.edit().remove("active_suggested_id").apply()
            }
            onSuccess()
        }
    }

    fun saveSuggestedSquare(onSuccess: () -> Unit) {
        val suggestedIdx = suggestedIndex.value ?: return
        toggleSquare(suggestedIdx, {}, onSuccess)
    }

    fun fillRandomSquare(onNoAvailable: () -> Unit, onSuccess: (Int) -> Unit) {
        viewModelScope.launch {
            val list = squares.value
            val unfilled = list.filter { !it.isCompleted }
            val allowed = if (_config.value.freq == "daily") {
                unfilled.filter { it.value <= 100 }
            } else {
                unfilled
            }

            if (allowed.isEmpty()) {
                onNoAvailable()
                return@launch
            }

            val pick = allowed.random()
            repository.toggleSquare(pick.index, pick.value, true)
            
            val currentCachedSuggested = prefs.getInt("active_suggested_id", -1)
            if (pick.index == currentCachedSuggested) {
                _suggestedIndex.value = null
                prefs.edit().remove("active_suggested_id").apply()
            }
            onSuccess(pick.value)
        }
    }

    fun bulkDeposit(amount: Int, onBlockInvalid: () -> Unit, onSuccess: (Int) -> Unit) {
        viewModelScope.launch {
            if (_config.value.freq == "daily" && amount > 100) {
                onBlockInvalid()
                return@launch
            }

            val list = squares.value
            val unfilledAndAllowed = list.filter { !it.isCompleted }.filter {
                if (_config.value.freq == "daily") it.value <= 100 else true
            }.sortedByDescending { it.value }

            var remainingAmount = amount
            val indicesToMark = mutableListOf<Int>()
            var totalFilledVal = 0

            for (sq in unfilledAndAllowed) {
                if (remainingAmount >= sq.value) {
                    remainingAmount -= sq.value
                    indicesToMark.add(sq.index)
                    totalFilledVal += sq.value
                }
            }

            if (indicesToMark.isNotEmpty()) {
                repository.bulkDeposit(indicesToMark)
                
                val currentCachedSuggested = prefs.getInt("active_suggested_id", -1)
                if (indicesToMark.contains(currentCachedSuggested)) {
                    _suggestedIndex.value = null
                    prefs.edit().remove("active_suggested_id").apply()
                }
                
                onSuccess(totalFilledVal)
            } else {
                onSuccess(0)
            }
        }
    }

    fun resetBoard() {
        viewModelScope.launch {
            prefs.edit().remove("active_suggested_id").apply()
            _suggestedIndex.value = null
            repository.clearCurrentBoard()
        }
    }

    fun archiveBoard(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val list = squares.value
            if (list.all { it.isCompleted }) {
                val totalValue = list.sumOf { it.value }
                repository.archiveActiveBox(
                    target = totalValue,
                    currency = _config.value.cur,
                    count = list.size
                )
                prefs.edit().remove("active_suggested_id").apply()
                _suggestedIndex.value = null
                regenerateBoard()
                onSuccess()
            }
        }
    }

    private fun recalculateSuggestions(activeSquares: List<SavedSquare>) {
        if (activeSquares.isEmpty()) {
            _suggestedIndex.value = null
            return
        }

        val openSquares = activeSquares.filter { !it.isCompleted }
        if (openSquares.isEmpty()) {
            _suggestedIndex.value = null
            prefs.edit().remove("active_suggested_id").apply()
            return
        }

        val filteredOpen = if (_config.value.freq == "daily") {
            openSquares.filter { it.value <= 100 }
        } else {
            openSquares
        }

        if (filteredOpen.isEmpty()) {
            _suggestedIndex.value = null
            return
        }

        val lastSuggestedId = prefs.getInt("active_suggested_id", -1)
        val isSuggestedStillValid = lastSuggestedId != -1 && filteredOpen.any { it.index == lastSuggestedId }

        if (isSuggestedStillValid) {
            _suggestedIndex.value = lastSuggestedId
        } else {
            val newSelection = filteredOpen.random()
            _suggestedIndex.value = newSelection.index
            prefs.edit().putInt("active_suggested_id", newSelection.index).apply()
        }
    }

    // Streak calculation algorithm mirroring JS exactly
    fun computeStreak(dates: List<StreakDate>): Int {
        if (dates.isEmpty()) return 0
        val dateSet = dates.map { it.dateString }.toSet()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val todayStr = sdf.format(Date())
        
        val calendar = Calendar.getInstance()
        var checkStr = todayStr
        
        if (!dateSet.contains(checkStr)) {
            // Check yesterday
            calendar.add(Calendar.DAY_OF_YEAR, -1)
            checkStr = sdf.format(calendar.time)
            if (!dateSet.contains(checkStr)) {
                return 0
            }
        }
        
        var streak = 0
        while (dateSet.contains(checkStr)) {
            streak++
            calendar.add(Calendar.DAY_OF_YEAR, -1)
            checkStr = sdf.format(calendar.time)
        }
        return streak
    }

    // Backup & Restore Base64 utilities
    fun generateBackupString(activeSquares: List<SavedSquare>, archivesList: List<ArchiveBox>, streaksList: List<StreakDate>): String {
        return try {
            val root = JSONObject()
            
            // Config
            val cfgObj = JSONObject().apply {
                put("lang", _config.value.lang)
                put("cur", _config.value.cur)
                put("target", _config.value.target)
                put("freq", _config.value.freq)
                put("theme", _config.value.theme)
            }
            root.put("cfg", cfgObj)
            
            // Values
            val valArr = JSONArray()
            activeSquares.forEach { valArr.put(it.value) }
            root.put("values", valArr)
            
            // Done
            val doneArr = JSONArray()
            activeSquares.filter { it.isCompleted }.forEach { doneArr.put(it.index) }
            root.put("done", doneArr)
            
            // Streak Dates
            val streakArr = JSONArray()
            streaksList.forEach { streakArr.put(it.dateString) }
            root.put("saveDays", streakArr)
            
            // Archive List
            val arcArr = JSONArray()
            archivesList.forEach {
                val arcObj = JSONObject().apply {
                    put("date", it.archivedDate)
                    put("target", it.target)
                    put("currency", it.currency)
                    put("squares", it.squaresCount)
                }
                arcArr.put(arcObj)
            }
            root.put("archive", arcArr)
            
            _suggestedIndex.value?.let { root.put("activeSuggestedId", it) }

            val jsonStr = root.toString()
            Base64.encodeToString(jsonStr.toByteArray(Charsets.UTF_8), Base64.NO_WRAP or Base64.URL_SAFE)
        } catch (e: Exception) {
            ""
        }
    }

    fun restoreBackupString(backupStr: String, onSuccess: () -> Unit, onError: () -> Unit) {
        viewModelScope.launch {
            try {
                val decodedBytes = Base64.decode(backupStr, Base64.NO_WRAP or Base64.URL_SAFE)
                val jsonStr = String(decodedBytes, Charsets.UTF_8)
                val root = JSONObject(jsonStr)

                // 1. Parse Config
                val cfgObj = root.getJSONObject("cfg")
                val rLang = cfgObj.optString("lang", "en")
                val rCur = cfgObj.optString("cur", "EUR")
                val rTarget = cfgObj.optInt("target", 10000)
                val rFreq = cfgObj.optString("freq", "daily")
                val rTheme = cfgObj.optString("theme", "light")

                saveConfigValue {
                    it.copy(lang = rLang, cur = rCur, target = rTarget, freq = rFreq, theme = rTheme)
                }

                // 2. Parse Values and Done lists
                val valArr = root.getJSONArray("values")
                val doneSet = mutableSetOf<Int>()
                val doneArr = root.optJSONArray("done")
                if (doneArr != null) {
                    for (i in 0 until doneArr.length()) {
                        doneSet.add(doneArr.getInt(i))
                    }
                }

                val savedSquares = mutableListOf<SavedSquare>()
                for (i in 0 until valArr.length()) {
                    val value = valArr.getInt(i)
                    val completed = doneSet.contains(i)
                    savedSquares.add(
                        SavedSquare(
                            index = i,
                            value = value,
                            isCompleted = completed,
                            completedAt = if (completed) System.currentTimeMillis() else null
                        )
                    )
                }

                // Clean-up and insert squares
                repository.insertCustomSquares(savedSquares)

                // 3. Parse Streaks saveDays
                repository.clearHistoryAndProgress() // Clear prior streak-dates and archives to start fresh with backed up history
                repository.insertCustomSquares(savedSquares) // Insert restored squares

                val saveDaysArr = root.optJSONArray("saveDays")
                if (saveDaysArr != null) {
                    for (i in 0 until saveDaysArr.length()) {
                        val dateStr = saveDaysArr.getString(i)
                        db.streakDateDao().insertDate(StreakDate(dateStr))
                    }
                }

                // 4. Parse Archives
                val archiveArr = root.optJSONArray("archive")
                if (archiveArr != null) {
                    for (i in 0 until archiveArr.length()) {
                        val arcObj = archiveArr.getJSONObject(i)
                        val dateStr = arcObj.optString("date", "")
                        val rArcTarget = arcObj.optInt("target", 0)
                        val rArcCur = arcObj.optString("currency", "EUR")
                        val rArcSquares = arcObj.optInt("squares", 0)

                        db.archiveBoxDao().insertArchive(
                            ArchiveBox(
                                id = 0,
                                archivedDate = dateStr,
                                target = rArcTarget,
                                currency = rArcCur,
                                squaresCount = rArcSquares
                            )
                        )
                    }
                }

                // 5. Suggested Id restoration
                val activeSug = root.optInt("activeSuggestedId", -1)
                if (activeSug != -1) {
                    _suggestedIndex.value = activeSug
                    prefs.edit().putInt("active_suggested_id", activeSug).apply()
                } else {
                    _suggestedIndex.value = null
                    prefs.edit().remove("active_suggested_id").apply()
                }

                onSuccess()
            } catch (e: Exception) {
                onError()
            }
        }
    }
}
