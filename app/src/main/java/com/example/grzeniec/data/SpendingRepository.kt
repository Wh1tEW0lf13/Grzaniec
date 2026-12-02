package com.example.grzeniec.data

import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class SpendingRepository(
    private val dao: SpendingDao,
    private val routineDao: RoutineSpendingDao,
    private val categoryDao: CategoryDao,
    private val budgetData: BudgetData
) {
    val allSpendings: Flow<List<SpendingEntity>> = dao.getAllSpending()
    val routineSpendings: Flow<List<RoutineSpending>> = routineDao.getAll()
    val categories: Flow<List<CategoryEntity>> = categoryDao.getAllCategories()

    fun getMonthlyBudget(): Double = budgetData.getMonthlyBudget()

    fun saveMonthlyBudget(amount: Double) {
        budgetData.saveMonthlyBudget(amount)
    }

    suspend fun addSpending(spending: SpendingEntity) {
        dao.insertSpending(spending)
    }

    suspend fun addSpending(
        name: String,
        amount: Double,
        category: String,
        date: Long = System.currentTimeMillis()
    ) {
        dao.insertSpending(
            SpendingEntity(
                name = name,
                amount = amount,
                category = category,
                date = date
            )
        )
    }

    suspend fun deleteSpending(spending: SpendingEntity) {
        dao.deleteSpending(spending)
    }

    suspend fun deleteSpendingById(id: Long) {
        dao.deleteSpending(
            SpendingEntity(id = id, name = "", amount = 0.0, category = "")
        )
    }

    suspend fun ensureDefaultCategories() {
        if (categoryDao.count() == 0) {
            listOf(
                "Jedzenie" to 0xFF5A9BE1,
                "Transport" to 0xFFBD5AE1,
                "Rozrywka" to 0xFF7EE15A,
                "Rachunki" to 0xFFE1A75A
            ).forEach { (name, color) ->
                categoryDao.insertCategory(CategoryEntity(name = name, color = color.toInt()))
            }
        }
    }

    suspend fun addCategory(name: String, color: Int) {
        val trimmed = name.trim()
        if (trimmed.isBlank()) return
        categoryDao.insertCategory(CategoryEntity(name = trimmed, color = color))
    }

    suspend fun addRoutineSpending(name: String, amount: Double, type: RoutineType, day: Int) {
        routineDao.insert(
            RoutineSpending(
                name = name,
                amount = amount,
                type = type,
                day = day,
                lastProcessedEpochDay = LocalDate.now().minusDays(1).toEpochDay()
            )
        )
        processRoutineSpendings()
    }

    private val routineMutex = Mutex()
    suspend fun processRoutineSpendings() = routineMutex.withLock{
        val today = LocalDate.now()
        routineDao.getAllOnce().forEach { r ->
            r.dueDates(
                after = LocalDate.ofEpochDay(r.lastProcessedEpochDay),
                until = today
            ).forEach { date ->
                val millis = date.atStartOfDay(ZoneId.systemDefault())
                    .toInstant().toEpochMilli()
                addSpending(r.name, r.amount, "Stałe wydatki", millis)
            }
            routineDao.update(r.copy(lastProcessedEpochDay = today.toEpochDay()))
        }
    }

    suspend fun deleteRoutineSpending(routine: RoutineSpending) {
        routineDao.delete(routine)
    }
}