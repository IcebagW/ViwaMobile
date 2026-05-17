package com.viwa.mobile.data.repository

import com.viwa.mobile.data.local.AppDatabase
import com.viwa.mobile.data.local.dao.AnniversaryDao
import com.viwa.mobile.data.local.dao.MoodRecordDao
import com.viwa.mobile.data.local.dao.TodoDao
import com.viwa.mobile.data.local.entity.AnniversaryEntity
import com.viwa.mobile.data.local.entity.MoodRecordEntity
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class HomeRepository(private val database: AppDatabase) {

    private val anniversaryDao: AnniversaryDao = database.anniversaryDao()
    private val moodRecordDao: MoodRecordDao = database.moodRecordDao()
    private val todoDao: TodoDao = database.todoDao()

    fun getEarliestAnniversary(): Flow<AnniversaryEntity?> =
        anniversaryDao.getEarliestAnniversary()

    fun getActiveTodos(limit: Int = 5) = todoDao.getActiveTodos(limit)

    fun getTodayMood(todayTimestamp: Long) = moodRecordDao.observeMoodByDate(todayTimestamp)

    suspend fun getTodayMoodSnapshot(todayTimestamp: Long) = moodRecordDao.getMoodByDate(todayTimestamp)

    suspend fun saveMood(moodType: String, date: Long) {
        moodRecordDao.insertOrUpdate(
            MoodRecordEntity(moodType = moodType, date = date)
        )
    }

    suspend fun seedDefaultAnniversaryIfNeeded() {
        val existing = anniversaryDao.getAllAnniversaries()
        // This is a one-shot query in our code, but DAO returns Flow
        // We check via snapshot approach in ViewModel
    }

    suspend fun insertAnniversary(title: String, date: Long) {
        anniversaryDao.insert(AnniversaryEntity(title = title, date = date))
    }
}
