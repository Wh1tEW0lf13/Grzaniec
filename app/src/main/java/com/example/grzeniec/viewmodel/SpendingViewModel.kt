package com.example.grzeniec.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.grzeniec.data.SpendingEntity
import com.example.grzeniec.data.SpendingRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SpendingViewModel(private val repository: SpendingRepository) : ViewModel() {

    val allSpendings: StateFlow<List<SpendingEntity>> = repository.allSpendings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addSpending(name: String, price: Double, category: String )
    {
        viewModelScope.launch()
        {
            val newSpanding = SpendingEntity(
                name = name,
                amount = price,
                category = category
            )
            repository.addSpending(newSpanding)
        }
    }

    companion object{
        fun provideFactory(repository: SpendingRepository): ViewModelProvider.Factory = viewModelFactory{
            initializer {
                SpendingViewModel(repository)
            }
        }
    }
}
