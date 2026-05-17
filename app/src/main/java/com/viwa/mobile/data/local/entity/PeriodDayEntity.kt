package com.viwa.mobile.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Day-as-object model for period tracking.
 * dayType: 0=NONE(非经期) 1=ONSET(来潮) 2=MID(经期中) 3=END(退潮)
 */
@Entity(tableName = "period_days")
data class PeriodDayEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: Long,  // normalized to midnight
    @ColumnInfo(name = "day_type") val dayType: Int = 0,
    @ColumnInfo(name = "flow_level") val flowLevel: Int = 0,    // 0=未设置 1=少量 2=中量 3=大量
    @ColumnInfo(name = "cramp_level") val crampLevel: Int = -1, // -1=未设置 0-5
    @ColumnInfo(name = "symptom_tags") val symptomTags: String? = null,
    val notes: String? = null
)
