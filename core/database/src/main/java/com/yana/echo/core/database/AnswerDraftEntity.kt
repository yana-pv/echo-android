package com.yana.echo.core.database

import androidx.room.Entity

@Entity(tableName = "answer_drafts", primaryKeys = ["accountId", "day"])
data class AnswerDraftEntity(
    val accountId: String,
    val day: String,
    val body: String
)
