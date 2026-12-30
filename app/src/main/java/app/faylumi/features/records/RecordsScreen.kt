package app.faylumi.features.records

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.faylumi.R
import app.faylumi.core.di.AppContainer
import app.faylumi.data.database.entities.BudgetEntity
import app.faylumi.data.database.entities.ExpenseEntity
import app.faylumi.data.database.entities.IncomeEntity
import app.faylumi.data.database.entities.SavingsGoalEntity
import app.faylumi.design.components.FaylumiCard
import app.faylumi.design.components.FaylumiEmptyState
import app.faylumi.design.components.FaylumiPageContainer
import app.faylumi.design.components.FaylumiSubTopBar
import app.faylumi.domain.usecase.FaylumiLogic
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID

@Composable
fun RecordsScreen(
    container: AppContainer,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val repo = container.repository
    val scope = rememberCoroutineScope()
    val expenses by repo.observeExpenses().collectAsStateWithLifecycle(initialValue = emptyList())
    val income by repo.observeIncome().collectAsStateWithLifecycle(initialValue = emptyList())
    val budgets by repo.observeBudgets().collectAsStateWithLifecycle(initialValue = emptyList())
    val goals by repo.observeGoals().collectAsStateWithLifecycle(initialValue = emptyList())

    var tab by remember { mutableIntStateOf(0) }
    var showAdd by remember { mutableStateOf(false) }

    val totalSpent = remember(expenses) { expenses.sumOf { it.amountMinor } }
    val totalIncome = remember(income) { income.sumOf { it.amountMinor } }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            FaylumiSubTopBar(title = stringResource(R.string.module_records), onBack = onBack)
            ScrollableTabRow(selectedTabIndex = tab, edgePadding = 16.dp) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Expenses") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Income") })
                Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Budgets") })
                Tab(selected = tab == 3, onClick = { tab = 3 }, text = { Text("Goals") })
            }
            LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    FaylumiPageContainer {
                        Column(modifier = Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            FaylumiCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                                Text(stringResource(R.string.records_disclaimer), style = MaterialTheme.typography.bodySmall)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    "Total income: ${FaylumiLogic.formatMoneyMinor(totalIncome)}  •  Total expenses: ${FaylumiLogic.formatMoneyMinor(totalSpent)}",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
                when (tab) {
                    0 -> if (expenses.isEmpty()) item {
                        FaylumiPageContainer { FaylumiEmptyState("No expenses yet", "Record everyday spending locally.") }
                    } else items(expenses, key = { it.id }) { e ->
                        FaylumiPageContainer {
                            FaylumiCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(e.description, style = MaterialTheme.typography.titleMedium)
                                        Text("${e.category} • ${e.date}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(FaylumiLogic.formatMoneyMinor(e.amountMinor, e.currencyCode), style = MaterialTheme.typography.titleMedium)
                                    IconButton(onClick = { scope.launch { repo.deleteExpense(e.id) } }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                    1 -> if (income.isEmpty()) item {
                        FaylumiPageContainer { FaylumiEmptyState("No income entries", "Log local income records cleanly.") }
                    } else items(income, key = { it.id }) { inc ->
                        FaylumiPageContainer {
                            FaylumiCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(inc.description, style = MaterialTheme.typography.titleMedium)
                                        Text("${inc.category} • ${inc.date}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(FaylumiLogic.formatMoneyMinor(inc.amountMinor, inc.currencyCode), style = MaterialTheme.typography.titleMedium)
                                    IconButton(onClick = { scope.launch { repo.deleteIncome(inc.id) } }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                    2 -> if (budgets.isEmpty()) item {
                        FaylumiPageContainer { FaylumiEmptyState("No budgets yet", "Set monthly limits and track remaining balance automatically.") }
                    } else items(budgets, key = { it.id }) { b ->
                        val spentForBudget = expenses.filter {
                            it.date.startsWith(b.monthKey) && (b.category.isNullOrBlank() || it.category.equals(b.category, true))
                        }.sumOf { it.amountMinor }
                        val remaining = FaylumiLogic.remainingBudgetMinor(b.limitMinor, spentForBudget)
                        FaylumiPageContainer {
                            FaylumiCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("${b.title} (${b.monthKey})", style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            "Spent ${FaylumiLogic.formatMoneyMinor(spentForBudget, b.currencyCode)} of ${FaylumiLogic.formatMoneyMinor(b.limitMinor, b.currencyCode)}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Text(
                                            "Remaining: ${FaylumiLogic.formatMoneyMinor(remaining, b.currencyCode)}",
                                            color = if (remaining < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                    IconButton(onClick = { scope.launch { repo.deleteBudget(b.id) } }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { FaylumiLogic.progressFraction(spentForBudget.toInt(), b.limitMinor.toInt().coerceAtLeast(1)) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                    3 -> if (goals.isEmpty()) item {
                        FaylumiPageContainer { FaylumiEmptyState("No savings goals", "Set simple targets and track progress locally.") }
                    } else items(goals, key = { it.id }) { g ->
                        FaylumiPageContainer {
                            FaylumiCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(g.title, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            "${FaylumiLogic.formatMoneyMinor(g.currentMinor, g.currencyCode)} / ${FaylumiLogic.formatMoneyMinor(g.targetMinor, g.currencyCode)}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    OutlinedButton(onClick = {
                                        scope.launch { repo.saveGoal(g.copy(currentMinor = g.currentMinor + 10000L)) }
                                    }) { Text("+100") }
                                    IconButton(onClick = { scope.launch { repo.deleteGoal(g.id) } }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { FaylumiLogic.progressFraction(g.currentMinor.toInt(), g.targetMinor.toInt().coerceAtLeast(1)) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(88.dp)) }
            }
        }
        FloatingActionButton(
            onClick = { showAdd = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) { Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.action_add)) }
    }

    if (showAdd) {
        var title by remember { mutableStateOf("") }
        var amount by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("General") }
        var err by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text(listOf("Add expense", "Add income", "Add monthly budget", "Add savings goal")[tab]) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it; err = null }, label = { Text("Description / Title *") }, singleLine = true)
                    OutlinedTextField(value = amount, onValueChange = { amount = it; err = null }, label = { Text("Amount * (e.g. 250.50)") }, singleLine = true)
                    if (tab in 0..2) {
                        OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true)
                    }
                    err?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val minor = FaylumiLogic.parseMoneyToMinor(amount)
                    if (title.isBlank() || minor == null) {
                        err = "Enter a valid title and positive amount."
                    } else {
                        val now = System.currentTimeMillis()
                        scope.launch {
                            when (tab) {
                                0 -> repo.saveExpense(ExpenseEntity(UUID.randomUUID().toString(), minor, "INR", title.trim(), category.trim().ifEmpty { "General" }, LocalDate.now().toString(), "", now))
                                1 -> repo.saveIncome(IncomeEntity(UUID.randomUUID().toString(), minor, "INR", title.trim(), category.trim().ifEmpty { "Income" }, LocalDate.now().toString(), now))
                                2 -> repo.saveBudget(BudgetEntity(UUID.randomUUID().toString(), title.trim(), category.trim().ifEmpty { null }, YearMonth.now().toString(), minor, "INR"))
                                3 -> repo.saveGoal(SavingsGoalEntity(UUID.randomUUID().toString(), title.trim(), minor, 0L, "INR", null, now))
                            }
                        }
                        showAdd = false
                    }
                }) { Text(stringResource(R.string.action_save)) }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }
}
