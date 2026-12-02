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
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

class SpendingViewModel(
    private val dao: SpendingDao,
    private val routineDao: RoutineSpendingDao
) : ViewModel() {

    val allSpendings: StateFlow<List<SpendingEntity>> = dao.getAllSpending()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val routineSpendings: StateFlow<List<RoutineSpending>> = routineDao.getAll()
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
            val newSpanding = SpendingEntity(
                name = name,
                amount = price,
                category = category,
                date = date
            )
            dao.insertSpending(newSpanding)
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