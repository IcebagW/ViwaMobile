package com.viwa.mobile.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.viwa.mobile.data.local.dao.AnniversaryDao
import com.viwa.mobile.data.local.dao.MoodRecordDao
import com.viwa.mobile.data.local.dao.PeriodDayDao
import com.viwa.mobile.data.local.dao.TodoDao
import com.viwa.mobile.data.local.entity.AnniversaryEntity
import com.viwa.mobile.data.local.entity.MoodRecordEntity
import com.viwa.mobile.data.local.entity.PeriodDayEntity
import com.viwa.mobile.data.local.entity.TodoEntity
import com.viwa.mobile.data.local.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        AnniversaryEntity::class,
        MoodRecordEntity::class,
        TodoEntity::class,
        PeriodDayEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun anniversaryDao(): AnniversaryDao
    abstract fun moodRecordDao(): MoodRecordDao
    abstract fun todoDao(): TodoDao
    abstract fun periodDayDao(): PeriodDayDao
}
