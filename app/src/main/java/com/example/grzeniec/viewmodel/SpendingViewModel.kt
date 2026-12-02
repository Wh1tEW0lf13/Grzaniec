package com.example.grzeniec.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.grzeniec.data.CategoryEntity
import com.example.grzeniec.data.RoutineSpending
import com.example.grzeniec.data.RoutineType
import com.example.grzeniec.data.SpendingEntity
import com.example.grzeniec.data.SpendingRepository
import java.util.Calendar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SpendingViewModel(
    private val repository: SpendingRepository
) : ViewModel() {

    val allSpendings: StateFlow<List<SpendingEntity>> = repository.allSpendings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val routineSpendings: StateFlow<List<RoutineSpending>> = repository.routineSpendings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val categories: StateFlow<List<CategoryEntity>> = repository.categories
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _monthlyBudget = MutableStateFlow(repository.getMonthlyBudget())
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

    val remainingBudget: StateFlow<Double> =
        combine(monthlyBudget, currentMonthSpent) { budget, spent ->
            budget - spent
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    init {
        viewModelScope.launch {
            repository.ensureDefaultCategories()
            repository.processRoutineSpendings()
        }
    }

    fun addSpending(
        name: String,
        price: Double,
        category: String,
        date: Long = System.currentTimeMillis()
    ) {
        viewModelScope.launch {
            repository.addSpending(name, price, category, date)
        }
    }

    fun deleteSpendingById(id: Long) {
        viewModelScope.launch {
            repository.deleteSpendingById(id)
        }
    }

    fun setMonthlyBudget(amount: Double) {
        repository.saveMonthlyBudget(amount)
        _monthlyBudget.value = amount
    }

    fun addCategory(name: String, color: Int) {
        viewModelScope.launch {
            repository.addCategory(name, color)
        }
    }

    fun addRoutineSpending(name: String, amount: Double, type: RoutineType, day: Int) {
        viewModelScope.launch {
            repository.addRoutineSpending(name, amount, type, day)
        }
    }

    fun processRoutineSpendings() {
        viewModelScope.launch {
            repository.processRoutineSpendings()
        }
    }

    fun deleteRoutineSpending(routine: RoutineSpending) {
        viewModelScope.launch {
            repository.deleteRoutineSpending(routine)
        }
    }

    companion object {
        fun provideFactory(
            repository: SpendingRepository
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                SpendingViewModel(repository)
            }
        }
    }
}