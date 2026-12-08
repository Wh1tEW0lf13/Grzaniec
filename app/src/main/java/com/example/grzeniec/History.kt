package com.example.grzeniec

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.grzeniec.ui.components.TransactionCard
import com.example.grzeniec.ui.theme.PlaceHolderColorForSpending
import com.example.grzeniec.viewmodel.SpendingViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun Long.toFormattedDate(): String {
    val formatter = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
    return formatter.format(Date(this))
}

private fun Long.toMonthHeader(): String {
    val formatter = SimpleDateFormat("LLLL yyyy", Locale("pl", "PL"))
    return formatter.format(Date(this)).replaceFirstChar { it.uppercase() }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun History(
    viewModel: SpendingViewModel,
    onNavigateToProfile: () -> Unit = {},
    onNavigateToDetail: (id: Long, title: String, category: String, date: String, amount: String) -> Unit = { _, _, _, _, _ -> }
) {
    val spendings by viewModel.allSpendings.collectAsState()
    val grouped = remember(spendings) {
        spendings.groupBy { it.date.toMonthHeader() }
    }

    val categories by viewModel.categories.collectAsState()
    val categoryColors = remember(categories) {
        categories.associate { it.name to Color(it.color) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Historia") }
            )
        }
    ) { paddingValues ->
        if (spendings.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Brak wydatków",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            grouped.forEach { (month, itemsInMonth) ->
                stickyHeader(key = month) {
                    Text(
                        text = month,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.background)
                            .padding(vertical = 8.dp)
                    )
                }

                items(
                    items = itemsInMonth,
                    key = { item -> item.id }
                ) { item ->
                    val formattedAmount = String.format(
                        Locale.forLanguageTag("pl-PL"),
                        "%.2f zł",
                        item.amount
                    )
                    val formattedDate = item.date.toFormattedDate()

                    TransactionCard(
                        title = item.name,
                        amount = formattedAmount,
                        color = categoryColors[item.category] ?: PlaceHolderColorForSpending,
                        onClick = {
                            onNavigateToDetail(item.id, item.name, item.category, formattedDate, formattedAmount)
                        }
                    )
                }
            }
        }
    }
}