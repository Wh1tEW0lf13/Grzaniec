package com.example.grzeniec.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.grzeniec.data.CategoryDao
import com.example.grzeniec.data.CategoryEntity
import com.example.grzeniec.data.SpendingDao
import com.example.grzeniec.data.SpendingEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SpendingViewModel(private val dao: SpendingDao, private val categoryDao: CategoryDao ) : ViewModel() {

    val allSpendings: StateFlow<List<SpendingEntity>> = dao.getAllSpending()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val categories: StateFlow<List<CategoryEntity>> = categoryDao.getAllCategories()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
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
                category = category
            )
            dao.insertSpending(newSpanding)
        }
    }

    fun addCategory(name: String, color: Int) {
        val trimmed = name.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            categoryDao.insertCategory(CategoryEntity(name = trimmed, color = color))
        }
    }

    companion object{
        fun provideFactory(dao: SpendingDao, categoryDao: CategoryDao): ViewModelProvider.Factory = viewModelFactory{
            initializer {
                SpendingViewModel(dao, categoryDao)
            }
        }
    }
}
