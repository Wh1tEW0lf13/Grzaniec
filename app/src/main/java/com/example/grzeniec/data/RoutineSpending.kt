package com.example.grzeniec.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

enum class RoutineType(val label: String) {
    WEEKLY("Tygodniowo"),
    MONTHLY("Miesięcznie")
}

@Entity(tableName = "routine_spending")
data class RoutineSpending(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val amount: Double,
    val type: RoutineType,
    val day: Int,
    val lastProcessedEpochDay: Long
)

fun RoutineSpending.isDueOn(date: LocalDate): Boolean = when (type) {
    RoutineType.WEEKLY -> date.dayOfWeek.value == day
    RoutineType.MONTHLY -> date.dayOfMonth == minOf(day, date.lengthOfMonth())
}

fun RoutineSpending.dueDates(after: LocalDate, until: LocalDate): List<LocalDate> =
    generateSequence(after.plusDays(1)) { it.plusDays(1) }
        .takeWhile { !it.isAfter(until) }
        .filter { isDueOn(it) }
        .toList()

@Dao
interface RoutineSpendingDao {
    @Query("SELECT * FROM routine_spending")
    fun getAll(): Flow<List<RoutineSpending>>

    @Query("SELECT * FROM routine_spending")
    suspend fun getAllOnce(): List<RoutineSpending>

    @Insert
    suspend fun insert(routine: RoutineSpending)

    @Update
    suspend fun update(routine: RoutineSpending)

    @Delete
    suspend fun delete(routine: RoutineSpending)
}