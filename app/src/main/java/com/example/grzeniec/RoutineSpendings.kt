package com.example.grzeniec

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.grzeniec.viewmodel.SpendingViewModel
import com.example.grzeniec.data.RoutineType
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import com.example.grzeniec.data.RoutineSpending

private val weekDays = listOf(
    "Poniedziałek", "Wtorek", "Środa", "Czwartek", "Piątek", "Sobota", "Niedziela"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineSpendings(
    viewModel: SpendingViewModel,
    onNavigateBack: () -> Unit = {}
) {
    var showBottomSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    var newRoutineSpendName by remember { mutableStateOf("") }
    var newRoutineSpendAmount by remember { mutableStateOf("") }
    var newRoutineSpendingType by remember { mutableStateOf("") }
    var newRoutineSpendingDate by remember { mutableStateOf("") }

    val routineSpendings by viewModel.routineSpendings.collectAsState()
    var routineToDelete by remember { mutableStateOf<RoutineSpending?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Stałe wydatki") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Wróć"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (routineSpendings.isEmpty()) {
                Text(
                    text = "Brak stałych wydatków",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(32.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(routineSpendings, key = { it.id }) { r ->
                        val whenText = if (r.type == RoutineType.WEEKLY)
                            "Co tydzień, ${weekDays[r.day - 1]}"
                        else
                            "Co miesiąc, ${r.day}. dnia"
                        ListItem(
                            headlineContent = { Text(r.name) },
                            supportingContent = { Text(whenText) },
                            trailingContent = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("%.2f zł".format(r.amount))
                                    IconButton(onClick = { routineToDelete = r }) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = "Usuń"
                                        )
                                    }
                                }
                            }
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp)
            ) {
                AddButton { showBottomSheet = true }
            }
        }

        if (showBottomSheet) {
            var expanded by remember { mutableStateOf(false) }
            var expandedDate by remember { mutableStateOf(false) }

            val routineSpendingTypes = listOf("Tygodniowo", "Miesięcznie")
            val dayOptions = when (newRoutineSpendingType) {
                "Tygodniowo" -> weekDays
                "Miesięcznie" -> (1..31).map { it.toString() }
                else -> emptyList()
            }

            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                sheetState = sheetState
            ) {
                Column(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Dodaj nowy stały wydatek",
                        style = MaterialTheme.typography.titleLarge
                    )

                    OutlinedTextField(
                        value = newRoutineSpendName,
                        onValueChange = { newRoutineSpendName = it },
                        label = { Text("Nazwa np. Czynsz") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newRoutineSpendAmount,
                        onValueChange = { newRoutineSpendAmount = it },
                        label = { Text("Cena np. 950.0") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = newRoutineSpendingType,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Częstotliwość") },
                            placeholder = { Text("Wybierz...") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                            },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )

                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            routineSpendingTypes.forEach { type ->
                                DropdownMenuItem(
                                    text = { Text(type) },
                                    onClick = {
                                        newRoutineSpendingType = type
                                        newRoutineSpendingDate = ""
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    if (newRoutineSpendingType.isNotBlank()) {
                        ExposedDropdownMenuBox(
                            expanded = expandedDate,
                            onExpandedChange = { expandedDate = !expandedDate },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = newRoutineSpendingDate,
                                onValueChange = {},
                                readOnly = true,
                                label = {
                                    Text(
                                        if (newRoutineSpendingType == "Tygodniowo") "Dzień tygodnia"
                                        else "Dzień miesiąca"
                                    )
                                },
                                placeholder = { Text("Wybierz dzień...") },
                                supportingText = {
                                    if ((newRoutineSpendingDate.toIntOrNull() ?: 0) > 28) {
                                        Text("W krótszych miesiącach wydatek będzie przypisany do ostatniego dnia miesiąca.")
                                    }
                                },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDate)
                                },
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                    .fillMaxWidth()
                            )

                            ExposedDropdownMenu(
                                expanded = expandedDate,
                                onDismissRequest = { expandedDate = false }
                            ) {
                                dayOptions.forEach { dayOption ->
                                    DropdownMenuItem(
                                        text = { Text(dayOption) },
                                        onClick = {
                                            newRoutineSpendingDate = dayOption
                                            expandedDate = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val parsedPrice = newRoutineSpendAmount.replace(",", ".").toDoubleOrNull()

                    Button(
                        onClick = {
                            val isWeekly = newRoutineSpendingType == "Tygodniowo"
                            val day = if (isWeekly) weekDays.indexOf(newRoutineSpendingDate) + 1
                            else newRoutineSpendingDate.toInt()

                            viewModel.addRoutineSpending(
                                name = newRoutineSpendName.trim(),
                                amount = parsedPrice!!,
                                type = if (isWeekly) RoutineType.WEEKLY else RoutineType.MONTHLY,
                                day = day
                            )

                            newRoutineSpendName = ""
                            newRoutineSpendAmount = ""
                            newRoutineSpendingType = ""
                            newRoutineSpendingDate = ""
                            showBottomSheet = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = newRoutineSpendName.isNotBlank()
                                && parsedPrice != null
                                && newRoutineSpendingType.isNotBlank()
                                && newRoutineSpendingDate.isNotBlank()
                    ) {
                        Text("Zapisz")
                    }
                }
            }
        }
    }

    routineToDelete?.let { r ->
        AlertDialog(
            onDismissRequest = { routineToDelete = null },
            title = { Text("Usunąć wydatek?") },
            text = { Text("Stały wydatek „${r.name}” zostanie usunięty. Wydatki dodane wcześniej zostaną w historii.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteRoutineSpending(r)
                    routineToDelete = null
                }) { Text("Usuń") }
            },
            dismissButton = {
                TextButton(onClick = { routineToDelete = null }) { Text("Anuluj") }
            }
        )
    }
}