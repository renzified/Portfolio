package com.rsalanga.roadmap.shared.data.plan.mapper

import com.rsalanga.roadmap.shared.data.plan.local.PlanDayEntity
import com.rsalanga.roadmap.shared.data.plan.local.PlanEntity
import com.rsalanga.roadmap.shared.data.plan.local.SessionEntity
import com.rsalanga.roadmap.shared.data.plan.local.TaskEntity
import com.rsalanga.roadmap.shared.data.plan.local.TopicEntity
import com.rsalanga.roadmap.shared.data.plan.local.TopicWithTasks
import com.rsalanga.roadmap.shared.domain.plan.model.Occurrence
import com.rsalanga.roadmap.shared.domain.plan.model.Plan
import com.rsalanga.roadmap.shared.domain.plan.model.PlanDay
import com.rsalanga.roadmap.shared.domain.plan.model.PlanDayDraft
import com.rsalanga.roadmap.shared.domain.plan.model.PlanDayId
import com.rsalanga.roadmap.shared.domain.plan.model.PlanDraft
import com.rsalanga.roadmap.shared.domain.plan.model.PlanId
import com.rsalanga.roadmap.shared.domain.plan.model.Session
import com.rsalanga.roadmap.shared.domain.plan.model.SessionDraft
import com.rsalanga.roadmap.shared.domain.plan.model.SessionId
import com.rsalanga.roadmap.shared.domain.plan.model.Task
import com.rsalanga.roadmap.shared.domain.plan.model.TaskDraft
import com.rsalanga.roadmap.shared.domain.plan.model.TaskId
import com.rsalanga.roadmap.shared.domain.plan.model.TaskStatus
import com.rsalanga.roadmap.shared.domain.plan.model.Topic
import com.rsalanga.roadmap.shared.domain.plan.model.TopicDraft
import com.rsalanga.roadmap.shared.domain.plan.model.TopicId
import com.rsalanga.roadmap.shared.domain.plan.model.TopicStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.minutes
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalTime

/** MVVM-R7: mappers are pure and total, so every enum value and field is checked. */
class PlanMappersTest {

    @Test
    fun occurrenceMapsBothWaysForEveryValue() {
        Occurrence.entries.forEach { assertEquals(it, it.toEntity().toDomain()) }
        PlanEntity.Occurrence.entries.forEach { assertEquals(it, it.toDomain().toEntity()) }
    }

    @Test
    fun taskAndTopicStatusMapBothWaysForEveryValue() {
        TaskStatus.entries.forEach { assertEquals(it, it.toEntity().toDomain()) }
        TopicStatus.entries.forEach { assertEquals(it, it.toEntity().toDomain()) }
    }

    @Test
    fun planEntityToDomain() {
        val entity = PlanEntity(
            id = 3,
            name = "Spanish",
            occurrence = PlanEntity.Occurrence.WEEK,
            commitmentPerOccurrence = 90.minutes
        )

        assertEquals(Plan(PlanId(3), "Spanish", Occurrence.WEEK, 90.minutes), entity.toDomain())
    }

    @Test
    fun planDraftToEntityLetsTheDatabaseAssignTheId() {
        val entity = PlanDraft("Spanish", Occurrence.DAY, 30.minutes).toEntity()

        assertEquals(PlanEntity(0, "Spanish", PlanEntity.Occurrence.DAY, 30.minutes), entity)
    }

    @Test
    fun planDayMapsBothWays() {
        assertEquals(
            PlanDay(PlanDayId(1), PlanId(2), DayOfWeek.MONDAY),
            PlanDayEntity(id = 1, planId = 2, dayOfWeek = DayOfWeek.MONDAY).toDomain()
        )
        assertEquals(
            PlanDayEntity(planId = 2, dayOfWeek = DayOfWeek.FRIDAY),
            PlanDayDraft(PlanId(2), DayOfWeek.FRIDAY).toEntity()
        )
    }

    @Test
    fun sessionMapsBothWays() {
        val time = LocalTime(7, 30)
        val entity =
            SessionEntity(id = 4, planId = 2, preferredTime = time, sessionLength = 25.minutes)
        val session = Session(SessionId(4), PlanId(2), time, 25.minutes)

        assertEquals(session, entity.toDomain())
        assertEquals(entity, session.toEntity())
        assertEquals(
            entity.copy(id = 0, preferredTime = null),
            SessionDraft(PlanId(2), null, 25.minutes).toEntity()
        )
    }

    @Test
    fun taskMapsBothWays() {
        assertEquals(
            Task(TaskId(5), TaskStatus.DONE, "Read chapter 1"),
            TaskEntity(
                id = 5,
                topicId = 9,
                status = TaskEntity.Status.DONE,
                details = "Read chapter 1"
            )
                .toDomain()
        )
        assertEquals(
            TaskEntity(topicId = 9, status = TaskEntity.Status.PENDING, details = "Drill verbs"),
            TaskDraft(TopicId(9), "Drill verbs").toEntity()
        )
    }

    @Test
    fun topicWithTasksMapsTheTopicAndItsTasks() {
        val row = TopicWithTasks(
            topic = TopicEntity(
                id = 9,
                planId = 2,
                status = TopicEntity.Status.PENDING,
                name = "Verbs"
            ),
            tasks = listOf(
                TaskEntity(id = 5, topicId = 9, status = TaskEntity.Status.DONE, details = "Drill")
            )
        )

        assertEquals(
            Topic(
                TopicId(9),
                TopicStatus.PENDING,
                "Verbs",
                listOf(Task(TaskId(5), TaskStatus.DONE, "Drill"))
            ),
            row.toDomain()
        )
        assertEquals(
            TopicEntity(planId = 2, status = TopicEntity.Status.PENDING, name = "Verbs"),
            TopicDraft(PlanId(2), "Verbs").toEntity()
        )
    }
}
