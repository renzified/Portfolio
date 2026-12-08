package com.rsalanga.roadmap.shared.data.plan.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
internal interface SessionDao {

    @Insert
    suspend fun insert(item: SessionEntity): Long

    @Query("SELECT * FROM ${SessionEntity.TABLE_NAME} WHERE ${SessionEntity.PLAN_ID} = :planId")
    fun getByPlanId(planId: Long): Flow<SessionEntity?>

    @Update
    suspend fun update(item: SessionEntity): Int

    @Query("DELETE FROM ${SessionEntity.TABLE_NAME} WHERE ${SessionEntity.ID} = :id")
    suspend fun deleteById(id: Long): Int
}
