package com.example.grzeniec.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.grzeniec.data.RoutineSpending
import com.example.grzeniec.data.RoutineSpendingDao
import com.example.grzeniec.data.RoutineType
import com.example.grzeniec.data.SpendingDao
import com.example.grzeniec.data.SpendingEntity
import com.example.grzeniec.data.dueDates
import com.example.grzeniec.data.SpendingEntity
import com.example.grzeniec.data.SpendingRepository
import com.example.grzeniec.data.BudgetData
import com.example.grzeniec.data.CategoryDao
import com.example.grzeniec.data.CategoryEntity
import com.example.grzeniec.data.SpendingDao
import com.example.grzeniec.data.SpendingEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

class SpendingViewModel(private val repository: SpendingRepository) : ViewModel() {

    val allSpendings: StateFlow<List<SpendingEntity>> = repository.allSpendings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val routineSpendings: StateFlow<List<RoutineSpending>> = routineDao.getAll()
    val categories: StateFlow<List<CategoryEntity>> = categoryDao.getAllCategories()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        processRoutineSpendings()
    }

    fun addSpending(
        name: String,
        price: Double,
        category: String,
        date: Long = System.currentTimeMillis()
    ) {
        viewModelScope.launch {
        viewModelScope.launch {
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
    }

    fun addSpending(name: String, price: Double, category: String )
    {
        viewModelScope.launch()
        {
            val newSpanding = SpendingEntity(
                name = name,
                amount = price,
                category = category,
                date = date
            )
            repository.addSpending(newSpanding)
        }
    }


    fun addRoutineSpending(name: String, amount: Double, type: RoutineType, day: Int) {
        viewModelScope.launch {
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
    }

    fun processRoutineSpendings() {
        viewModelScope.launch {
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
    }

    companion object {
        fun provideFactory(
            dao: SpendingDao,
            routineDao: RoutineSpendingDao
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                SpendingViewModel(dao, routineDao)
    private val _monthlyBudget = MutableStateFlow(budgetData.getMonthlyBudget())
    val monthlyBudget: StateFlow<Double> = _monthlyBudget.asStateFlow()
    val currentMonthSpent: StateFlow<Double> = allSpendings.map { list ->
        val currentCalendar = Calendar.getInstance()
        val currentMonth = currentCalendar.get(Calendar.MONTH)
        val currentYear = currentCalendar.get(Calendar.YEAR)

        list.filter { spend ->
            val spendCalendar = Calendar.getInstance().apply { timeInMillis = spend.date }
            spendCalendar.get(Calendar.MONTH) == currentMonth &&
                    spendCalendar.get(Calendar.YEAR) == currentYear
        }.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val remainingBudget: StateFlow<Double> = combine(monthlyBudget, currentMonthSpent) { budget, spent ->
        budget - spent
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    fun setMonthlyBudget(amount: Double) {
        budgetData.saveMonthlyBudget(amount)
        _monthlyBudget.value = amount
    }
    
    fun addCategory(name: String, color: Int) {
        val trimmed = name.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            categoryDao.insertCategory(CategoryEntity(name = trimmed, color = color))
        }
    }
    
    companion object{
        fun provideFactory(repository: SpendingRepository): ViewModelProvider.Factory = viewModelFactory{
            initializer {
                SpendingViewModel(repository)
            }
        }
    }

    fun deleteRoutineSpending(routine: RoutineSpending) {
        viewModelScope.launch {
            routineDao.delete(routine)
        }
    }

    fun deleteSpendingById(id: Long) {
        viewModelScope.launch {
            dao.deleteSpending(
                SpendingEntity(id = id, name = "", amount = 0.0, category = "")
            )
        }
    }
}