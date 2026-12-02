package com.example.grzeniec

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.grzeniec.data.AppDatabase
import com.example.grzeniec.ui.theme.GrzeniecTheme
import com.example.grzeniec.viewmodel.SpendingViewModel

class RoutineSpendingsActivity : ComponentActivity() {

    private val viewModel: SpendingViewModel by viewModels {
        val db = AppDatabase.getDatabase(applicationContext)
        SpendingViewModel.provideFactory(db.spendingDao(), db.routineSpendingDao())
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