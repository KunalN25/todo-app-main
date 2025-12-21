package com.example.todoapp.data

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * AppDatabase is the main database class for the application.
 * 
 * Room Database setup:
 * - @Database annotation marks this as a Room database
 * - version: Database schema version (increment when you change the schema)
 * - exportSchema: Set to false for simplicity (set to true in production to track schema changes)
 */
@Database(
    entities = [TodoEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun todoDao(): TodoDao
}

