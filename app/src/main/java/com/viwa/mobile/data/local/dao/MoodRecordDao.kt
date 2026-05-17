package com.viwa.mobile.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.viwa.mobile.data.local.entity.MoodRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MoodRecordDao {
    @Query("SELECT * FROM mood_records WHERE date = :date LIMIT 1")
    suspend fun getMoodByDate(date: Long): MoodRecordEntity?

    @Query("SELECT * FROM mood_records WHERE date = :date LIMIT 1")
    fun observeMoodByDate(date: Long): Flow<MoodRecordEntity?>

    @Query("SELECT * FROM mood_records ORDER BY date DESC")
    fun getAllRecords(): Flow<List<MoodRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(record: MoodRecordEntity)

    @Query("DELETE FROM mood_records WHERE id = :id")
    suspend fun deleteById(id: Long)
}
