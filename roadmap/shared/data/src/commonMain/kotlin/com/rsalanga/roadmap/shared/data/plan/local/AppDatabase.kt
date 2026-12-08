package com.rsalanga.roadmap.shared.data.plan.local

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        PlanDayEntity::class,
        PlanEntity::class,
        SessionEntity::class,
        TaskEntity::class,
        TopicEntity::class
    ],
    version = 2
)
@TypeConverters(Converters::class)
@ConstructedBy(AppDatabaseConstructor::class)
internal abstract class AppDatabase : RoomDatabase() {

    abstract fun getPlanDayDao(): PlanDayDao

    abstract fun getPlanDao(): PlanDao

    abstract fun getSessionDao(): SessionDao

    abstract fun getTaskDao(): TaskDao

    abstract fun getTopicDao(): TopicDao
}
