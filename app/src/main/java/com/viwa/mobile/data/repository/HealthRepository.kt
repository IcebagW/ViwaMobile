package com.viwa.mobile.data.repository

import com.viwa.mobile.data.local.AppDatabase
import com.viwa.mobile.data.local.dao.MoodRecordDao
import com.viwa.mobile.data.local.dao.PeriodDayDao
import com.viwa.mobile.data.local.entity.MoodRecordEntity
import com.viwa.mobile.data.local.entity.PeriodDayEntity
import kotlinx.coroutines.flow.Flow

class HealthRepository(private val database: AppDatabase) {

    private val periodDao: PeriodDayDao = database.periodDayDao()
    private val moodDao: MoodRecordDao = database.moodRecordDao()

    // ── Period Days ──
    fun getPeriodDaysInRange(monthStart: Long, monthEnd: Long): Flow<List<PeriodDayEntity>> =
        periodDao.getInRange(monthStart, monthEnd)

    suspend fun getPeriodDayByDate(date: Long): PeriodDayEntity? =
        periodDao.getByDate(date)

    suspend fun savePeriodDay(day: PeriodDayEntity) {
        periodDao.insert(day)
    }

    suspend fun updatePeriodDay(day: PeriodDayEntity) {
        periodDao.update(day)
    }

    suspend fun deletePeriodDay(id: Long) {
        periodDao.deleteById(id)
    }

    suspend fun getAllPeriodDays(): List<PeriodDayEntity> =
        periodDao.getAllSync()

    // ── Mood ──
    fun getMoodRecords(): Flow<List<MoodRecordEntity>> =
        moodDao.getAllRecords()

    suspend fun getMoodByDate(date: Long) = moodDao.getMoodByDate(date)

    suspend fun saveMood(moodType: String, date: Long, note: String? = null) {
        moodDao.insertOrUpdate(
            MoodRecordEntity(moodType = moodType, date = date, note = note)
        )
    }
}
