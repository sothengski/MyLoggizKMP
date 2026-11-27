package com.sothengski.myloggiz.core.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlin.time.Clock

/** The app's only database. Bump [Database.version] with a migration on any schema change. */
@Database(entities = [NoteEntity::class], version = 1, exportSchema = true)
@ConstructedBy(MyLoggizDatabaseConstructor::class)
abstract class MyLoggizDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
}

/** Room's compiler generates the `actual` for each target. */
@Suppress("KotlinNoActualForExpect")
expect object MyLoggizDatabaseConstructor : RoomDatabaseConstructor<MyLoggizDatabase> {
    override fun initialize(): MyLoggizDatabase
}

internal const val DATABASE_FILE_NAME = "myloggiz.db"

/**
 * Builds the database on the bundled SQLite driver, running queries on
 * [Dispatchers.IO]. A newly created database gets the sample notes, timed by [clock].
 */
fun createMyLoggizDatabase(builder: RoomDatabase.Builder<MyLoggizDatabase>, clock: Clock): MyLoggizDatabase = builder
    .setDriver(BundledSQLiteDriver())
    .setQueryCoroutineContext(Dispatchers.IO)
    .addCallback(SampleNotesCallback(clock))
    .build()
