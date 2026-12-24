package com.yana.echo.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [AnswerDraftEntity::class], version = 1, exportSchema = true)
abstract class EchoDatabase : RoomDatabase() {
    abstract fun answerDrafts(): AnswerDraftDao

    companion object {
        fun create(context: Context): EchoDatabase = Room.databaseBuilder(
            context.applicationContext,
            EchoDatabase::class.java,
            "echo.db"
        ).build()
    }
}
