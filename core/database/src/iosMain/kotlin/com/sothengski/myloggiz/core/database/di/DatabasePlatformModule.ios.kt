package com.sothengski.myloggiz.core.database.di

import androidx.room.Room
import androidx.room.RoomDatabase
import com.sothengski.myloggiz.core.database.DATABASE_FILE_NAME
import com.sothengski.myloggiz.core.database.MyLoggizDatabase
import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

/** The database file lives in the app's Documents folder. */
internal actual val databasePlatformModule: Module = module {
    single<RoomDatabase.Builder<MyLoggizDatabase>> {
        Room.databaseBuilder<MyLoggizDatabase>(name = "${documentDirectory()}/$DATABASE_FILE_NAME")
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun documentDirectory(): String {
    val directory = NSFileManager.defaultManager.URLForDirectory(
        directory = NSDocumentDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = false,
        error = null,
    )
    return requireNotNull(directory?.path) { "No Documents directory" }
}
