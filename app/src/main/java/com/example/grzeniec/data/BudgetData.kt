package com.example.grzeniec.data

import android.content.Context
import androidx.core.content.edit

class BudgetData(context: Context) {
    private val prefs = context.getSharedPreferences("budget", Context.MODE_PRIVATE)

    fun saveMonthlyBudget(amount: Double)
    {
        prefs.edit { putFloat("monthly_budget", amount.toFloat()) }
    }

    fun getMonthlyBudget(): Double {
        return prefs.getFloat("monthly_budget", 0f).toDouble()
    }
}