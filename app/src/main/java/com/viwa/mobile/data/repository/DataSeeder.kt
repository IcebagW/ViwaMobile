package com.viwa.mobile.data.repository

import com.viwa.mobile.data.local.AppDatabase
import com.viwa.mobile.data.local.entity.AnniversaryEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

object DataSeeder {

    fun seed(database: AppDatabase) {
        CoroutineScope(Dispatchers.IO).launch {
            val count = database.anniversaryDao().getAllAnniversaries().first().size
            if (count == 0) {
                database.anniversaryDao().insert(
                    AnniversaryEntity(
                        title = "在一起的日子",
                        date = Calendar.getInstance().apply {
                            set(2024, Calendar.OCTOBER, 9, 0, 0, 0)
                            set(Calendar.MILLISECOND, 0)
                        }.timeInMillis,
                        type = "ANNIVERSARY"
                    )
                )
            }
        }
    }
}
