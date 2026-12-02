package com.example.grzeniec

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.grzeniec.data.AppDatabase
import com.example.grzeniec.data.BudgetData
import com.example.grzeniec.data.SpendingRepository
import com.example.grzeniec.ui.theme.GrzeniecTheme
import com.example.grzeniec.viewmodel.SpendingViewModel

class RoutineSpendingsActivity : ComponentActivity() {

    private val viewModel: SpendingViewModel by viewModels {
        val db = AppDatabase.getDatabase(applicationContext)
        val repository = SpendingRepository(
            dao = db.spendingDao(),
            routineDao = db.routineSpendingDao(),
            categoryDao = db.categoryDao(),
            budgetData = BudgetData(applicationContext)
        )
        SpendingViewModel.provideFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GrzeniecTheme {
                RoutineSpendings(
                    viewModel = viewModel,
                    onNavigateBack = { finish() }
                )
            }
        }
    }
}