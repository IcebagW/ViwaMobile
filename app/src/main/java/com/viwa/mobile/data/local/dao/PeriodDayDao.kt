package com.viwa.mobile.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.viwa.mobile.data.local.entity.PeriodDayEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PeriodDayDao {

    @Query("SELECT * FROM period_days ORDER BY date DESC")
    fun getAll(): Flow<List<PeriodDayEntity>>

    @Query("SELECT * FROM period_days WHERE date BETWEEN :start AND :end ORDER BY date ASC")
    fun getInRange(start: Long, end: Long): Flow<List<PeriodDayEntity>>

    @Query("SELECT * FROM period_days WHERE date = :date")
    suspend fun getByDate(date: Long): PeriodDayEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(day: PeriodDayEntity)

    @Update
    suspend fun update(day: PeriodDayEntity)

    @Query("DELETE FROM period_days WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM period_days ORDER BY date ASC")
    suspend fun getAllSync(): List<PeriodDayEntity>
}
