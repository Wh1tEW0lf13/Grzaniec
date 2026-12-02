package com.example.grzeniec.data

import kotlinx.coroutines.flow.Flow

class SpendingRepository(private val dao: SpendingDao) {
    val allSpendings: Flow<List<SpendingEntity>> = dao.getAllSpending()

    suspend fun addSpending(spending : SpendingEntity){
        dao.insertSpending(spending)
    }

    suspend fun deleteSpending(spending: SpendingEntity)
    {
        dao.deleteSpending(spending)
    }
}