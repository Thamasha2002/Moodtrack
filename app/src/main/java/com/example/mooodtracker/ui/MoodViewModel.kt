package com.example.mooodtracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.mooodtracker.data.MoodEntry
import com.example.mooodtracker.data.MoodRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MoodViewModel(private val repository: MoodRepository) : ViewModel() {

    private val _moodEntries = MutableStateFlow<List<MoodEntry>>(emptyList())
    val moodEntries: StateFlow<List<MoodEntry>> = _moodEntries.asStateFlow()

    val availableMoods = listOf(
        "Happy 😊",
        "Calm 🙂",
        "Neutral 😐",
        "Sad 😟",
        "Anxious 😬"
    )

    init {
        loadMoods()
    }

    private fun loadMoods() {
        viewModelScope.launch {
            repository.allMoods.collect { moods ->
                _moodEntries.value = moods
            }
        }
    }

    fun addMoodEntry(mood: String) {
        viewModelScope.launch {
            val newEntry = MoodEntry(mood = mood)
            repository.insert(newEntry)
        }
    }

    fun deleteMoodEntry(moodEntry: MoodEntry) {
        viewModelScope.launch {
            repository.delete(moodEntry)
        }
    }

    suspend fun getMoodById(id: Long): MoodEntry? {
        return repository.getMoodById(id)
    }

    fun updateMoodEntry(moodEntry: MoodEntry) {
        viewModelScope.launch {
            repository.update(moodEntry)
        }
    }

    fun getMoodStats(): Map<String, Int> {
        val sevenDaysAgo = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000)
        val recentMoods = _moodEntries.value.filter { it.timestamp >= sevenDaysAgo }

        return availableMoods.associate { mood ->
            mood to recentMoods.count { it.mood == mood }
        }
    }
}

class MoodViewModelFactory(private val repository: MoodRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MoodViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MoodViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}