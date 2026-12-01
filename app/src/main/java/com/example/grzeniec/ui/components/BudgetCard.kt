package com.example.grzeniec.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.grzeniec.ui.theme.PlaceHolderColorForSpending
import java.util.Locale

@Composable
fun BudgetCard(
    budget: Double,
    spent: Double,
    remaining: Double,
    onEditBudgetClick: () -> Unit
) {
    val locale = Locale("pl", "PL")
    val progress = if (budget > 0) (spent / budget).toFloat().coerceIn(0f, 1f) else 0f
    val progressColor = when {
        remaining < 0 -> Color.Red
        progress > 0.8f -> Color(0xFFFF9800)
        else -> Color(0xFF4CAF50)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(PlaceHolderColorForSpending)
            .clickable { onEditBudgetClick() }
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Pozostały budżet", fontWeight = FontWeight.Bold)
            Text(text = "Zmień", color = MaterialTheme.colorScheme.primary)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = String.format(locale, "%.2f zł", remaining),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = if (remaining < 0) Color.Red else Color.Unspecified
        )

        Text(
            text = String.format(locale, "Wydano %.2f zł z %.2f zł", spent, budget),
            style = MaterialTheme.typography.bodySmall,
            color = Color.DarkGray
        )

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = progressColor,
            trackColor = Color.LightGray,
        )
    }
}