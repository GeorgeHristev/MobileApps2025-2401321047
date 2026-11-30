package com.example.mobileapps2025_2401321047.data.repository

import com.example.mobileapps2025_2401321047.data.local.dao.GoalDao
import com.example.mobileapps2025_2401321047.data.local.dao.SavingsBucketDao
import com.example.mobileapps2025_2401321047.data.local.entity.Goal
import com.example.mobileapps2025_2401321047.data.local.entity.SavingsBucket
import com.example.mobileapps2025_2401321047.domain.model.BucketType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** The goal and the allocation order of savings – both are edited on the "Цел" screen. */
interface GoalRepository {
    fun observeGoal(): Flow<Goal?>
    suspend fun saveGoal(goal: Goal)

    /** Bucket types in allocation order (first = filled first). */
    fun observePriorityOrder(): Flow<List<BucketType>>

    /** Saves a new order; [order] must contain every BucketType exactly once. */
    suspend fun savePriorityOrder(order: List<BucketType>)
}

class RoomGoalRepository @Inject constructor(
    private val goalDao: GoalDao,
    private val bucketDao: SavingsBucketDao,
) : GoalRepository {

    override fun observeGoal(): Flow<Goal?> = goalDao.observeFirst()

    override suspend fun saveGoal(goal: Goal) {
        require(goal.targetAmountCents > 0) { "Goal amount must be positive" }
        goalDao.upsert(goal.copy(currency = goal.currency.uppercase()))
    }

    override fun observePriorityOrder(): Flow<List<BucketType>> =
        bucketDao.observeAll().map { buckets -> buckets.map { it.type } }

    override suspend fun savePriorityOrder(order: List<BucketType>) {
        require(order.toSet() == BucketType.entries.toSet() && order.size == BucketType.entries.size) {
            "Order must contain every bucket type exactly once: $order"
        }
        // Position in the list → priority 1, 2, 3
        bucketDao.upsertAll(order.mapIndexed { index, type -> SavingsBucket(type, priority = index + 1) })
    }
}
