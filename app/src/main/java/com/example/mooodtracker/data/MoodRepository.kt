package com.example.mooodtracker.data

import kotlinx.coroutines.flow.Flow

class MoodRepository(private val moodDao: MoodDao) {
    val allMoods: Flow<List<MoodEntry>> = moodDao.getAllMoods()

    suspend fun insert(moodEntry: MoodEntry) {
        moodDao.insert(moodEntry)
    }

    suspend fun update(moodEntry: MoodEntry) {
        moodDao.update(moodEntry)
    }

    suspend fun delete(moodEntry: MoodEntry) {
        moodDao.delete(moodEntry)
    }

    suspend fun getMoodById(id: Long): MoodEntry? {
        return moodDao.getMoodById(id)
    }

    fun getMoodsAfter(startTime: Long): Flow<List<MoodEntry>> {
        return moodDao.getMoodsAfter(startTime)
    }
}