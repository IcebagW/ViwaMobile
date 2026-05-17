package com.viwa.mobile.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.viwa.mobile.data.local.entity.AnniversaryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AnniversaryDao {
    @Query("SELECT * FROM anniversaries ORDER BY date ASC LIMIT 1")
    fun getEarliestAnniversary(): Flow<AnniversaryEntity?>

    @Query("SELECT * FROM anniversaries ORDER BY date ASC")
    fun getAllAnniversaries(): Flow<List<AnniversaryEntity>>

    @Insert
    suspend fun insert(anniversary: AnniversaryEntity)

    @Query("DELETE FROM anniversaries WHERE id = :id")
    suspend fun deleteById(id: Long)
}
