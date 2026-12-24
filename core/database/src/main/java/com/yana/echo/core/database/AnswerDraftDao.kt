package com.yana.echo.core.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface AnswerDraftDao {
    @Query("SELECT * FROM answer_drafts WHERE accountId = :accountId AND day = :day")
    fun observe(accountId: String, day: String): Flow<AnswerDraftEntity?>

    @Upsert
    suspend fun upsert(draft: AnswerDraftEntity)

    @Query("DELETE FROM answer_drafts WHERE accountId = :accountId AND day = :day")
    suspend fun delete(accountId: String, day: String)

    @Query("DELETE FROM answer_drafts WHERE accountId = :accountId")
    suspend fun deleteForAccount(accountId: String)
}
