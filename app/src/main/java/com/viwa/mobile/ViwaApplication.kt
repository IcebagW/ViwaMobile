package com.viwa.mobile

import android.app.Application
import androidx.room.Room
import com.viwa.mobile.data.local.AppDatabase
import com.viwa.mobile.data.repository.DataSeeder

class ViwaApplication : Application() {

    lateinit var database: AppDatabase
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "viwa_database.db"
        ).fallbackToDestructiveMigration()
         .build()
        DataSeeder.seed(database)
    }

    companion object {
        lateinit var instance: ViwaApplication
            private set
    }
}
