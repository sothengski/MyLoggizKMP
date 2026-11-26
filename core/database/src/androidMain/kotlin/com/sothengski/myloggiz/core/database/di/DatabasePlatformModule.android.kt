package com.sothengski.myloggiz.core.database.di

import androidx.room.Room
import androidx.room.RoomDatabase
import com.sothengski.myloggiz.core.database.DATABASE_FILE_NAME
import com.sothengski.myloggiz.core.database.MyLoggizDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

/** The database file lives in the app's private database folder. */
internal actual val databasePlatformModule: Module = module {
    single<RoomDatabase.Builder<MyLoggizDatabase>> {
        val context = androidContext().applicationContext
        Room.databaseBuilder<MyLoggizDatabase>(
            context = context,
            name = context.getDatabasePath(DATABASE_FILE_NAME).absolutePath,
        )
    }
}
