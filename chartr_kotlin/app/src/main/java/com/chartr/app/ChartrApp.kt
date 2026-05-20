package com.chartr.app

import android.app.Application
import androidx.room.Room
import com.chartr.app.data.local.AppDatabase
import com.chartr.app.data.local.UserDataStore
import com.chartr.app.data.repository.AppRepository

class ChartrApp : Application() {
    val database by lazy {
        Room.databaseBuilder(this, AppDatabase::class.java, AppDatabase.DATABASE_NAME).build()
    }
    val userDataStore by lazy { UserDataStore(this) }
    val repository by lazy { AppRepository(database, userDataStore) }
}
