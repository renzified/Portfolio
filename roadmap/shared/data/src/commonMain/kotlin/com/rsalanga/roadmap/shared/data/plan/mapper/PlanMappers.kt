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

// MVVM-R7 / O5: every entity <-> domain conversion of the plan area. Pure and total: each enum
// is mapped with an exhaustive `when`, never with `valueOf` or `ordinal`.

// ---- Plan -------------------------------------------------------------------------------------

internal fun PlanEntity.Occurrence.toDomain() = when (this) {
    PlanEntity.Occurrence.DAY -> Occurrence.DAY
    PlanEntity.Occurrence.WEEK -> Occurrence.WEEK
    PlanEntity.Occurrence.MONTH -> Occurrence.MONTH
}

internal fun Occurrence.toEntity() = when (this) {
    Occurrence.DAY -> PlanEntity.Occurrence.DAY
    Occurrence.WEEK -> PlanEntity.Occurrence.WEEK
    Occurrence.MONTH -> PlanEntity.Occurrence.MONTH
}

internal fun PlanEntity.toDomain() = Plan(
    id = PlanId(id),
    name = name,
    occurrence = occurrence.toDomain(),
    commitmentPerOccurrence = commitmentPerOccurrence
)

internal fun PlanDraft.toEntity() = PlanEntity(
    name = name,
    occurrence = occurrence.toEntity(),
    commitmentPerOccurrence = commitmentPerOccurrence
)

// ---- PlanDay ----------------------------------------------------------------------------------

internal fun PlanDayEntity.toDomain() = PlanDay(
    id = PlanDayId(id),
    planId = PlanId(planId),
    dayOfWeek = dayOfWeek
)

internal fun PlanDayDraft.toEntity() = PlanDayEntity(
    planId = planId.value,
    dayOfWeek = dayOfWeek
)

// ---- Session ----------------------------------------------------------------------------------

internal fun SessionEntity.toDomain() = Session(
    id = SessionId(id),
    planId = PlanId(planId),
    preferredTime = preferredTime,
    sessionLength = sessionLength
)

internal fun Session.toEntity() = SessionEntity(
    id = id.value,
    planId = planId.value,
    preferredTime = preferredTime,
    sessionLength = sessionLength
)

internal fun SessionDraft.toEntity() = SessionEntity(
    planId = planId.value,
    preferredTime = preferredTime,
    sessionLength = sessionLength
)

// ---- Task -------------------------------------------------------------------------------------

internal fun TaskEntity.Status.toDomain() = when (this) {
    TaskEntity.Status.PENDING -> TaskStatus.PENDING
    TaskEntity.Status.DONE -> TaskStatus.DONE
}

internal fun TaskStatus.toEntity() = when (this) {
    TaskStatus.PENDING -> TaskEntity.Status.PENDING
    TaskStatus.DONE -> TaskEntity.Status.DONE
}

internal fun TaskEntity.toDomain() = Task(
    id = TaskId(id),
    status = status.toDomain(),
    details = details
)

internal fun TaskDraft.toEntity() = TaskEntity(
    topicId = topicId.value,
    status = status.toEntity(),
    details = details
)

// ---- Topic ------------------------------------------------------------------------------------

internal fun TopicEntity.Status.toDomain() = when (this) {
    TopicEntity.Status.PENDING -> TopicStatus.PENDING
    TopicEntity.Status.DONE -> TopicStatus.DONE
}

internal fun TopicStatus.toEntity() = when (this) {
    TopicStatus.PENDING -> TopicEntity.Status.PENDING
    TopicStatus.DONE -> TopicEntity.Status.DONE
}

internal fun TopicEntity.toDomain(tasks: List<Task>) = Topic(
    id = TopicId(id),
    status = status.toDomain(),
    name = name,
    tasks = tasks
)

internal fun TopicWithTasks.toDomain() = topic.toDomain(tasks.map { it.toDomain() })

internal fun TopicDraft.toEntity() = TopicEntity(
    planId = planId.value,
    status = status.toEntity(),
    name = name
)
