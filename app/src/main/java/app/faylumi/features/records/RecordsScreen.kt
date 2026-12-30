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
import androidx.compose.material.icons.rounded.Edit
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
    var editingExpense by remember { mutableStateOf<ExpenseEntity?>(null) }
    var editingIncome by remember { mutableStateOf<IncomeEntity?>(null) }
    var editingBudget by remember { mutableStateOf<BudgetEntity?>(null) }
    var editingGoal by remember { mutableStateOf<SavingsGoalEntity?>(null) }

    val clearEditing = {
        editingExpense = null
        editingIncome = null
        editingBudget = null
        editingGoal = null
    }

    val totalSpent = remember(expenses) { expenses.sumOf { it.amountMinor } }
    val totalIncome = remember(income) { income.sumOf { it.amountMinor } }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            FaylumiSubTopBar(title = stringResource(R.string.module_records), onBack = onBack)
            ScrollableTabRow(selectedTabIndex = tab, edgePadding = 16.dp) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text(stringResource(R.string.records_tab_expenses)) })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text(stringResource(R.string.records_tab_income)) })
                Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text(stringResource(R.string.records_tab_budgets)) })
                Tab(selected = tab == 3, onClick = { tab = 3 }, text = { Text(stringResource(R.string.records_tab_goals)) })
            }
            LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    FaylumiPageContainer {
                        Column(modifier = Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            FaylumiCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                                Text(stringResource(R.string.records_disclaimer), style = MaterialTheme.typography.bodySmall)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    stringResource(
                                        R.string.records_summary_line,
                                        FaylumiLogic.formatMoneyMinor(totalIncome),
                                        FaylumiLogic.formatMoneyMinor(totalSpent)
                                    ),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
                when (tab) {
                    0 -> if (expenses.isEmpty()) item {
                        FaylumiPageContainer { FaylumiEmptyState(stringResource(R.string.records_empty_expenses_title), stringResource(R.string.records_empty_expenses_body)) }
                    } else items(expenses, key = { it.id }) { e ->
                        FaylumiPageContainer {
                            FaylumiCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(e.description, style = MaterialTheme.typography.titleMedium)
                                        Text("${app.faylumi.core.common.LocalizedLabels.category(e.category)} • ${e.date}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(FaylumiLogic.formatMoneyMinor(e.amountMinor, e.currencyCode), style = MaterialTheme.typography.titleMedium)
                                    IconButton(onClick = { clearEditing(); editingExpense = e; showAdd = true }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit))
                                    }
                                    IconButton(onClick = { scope.launch { repo.deleteExpense(e.id) } }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                    1 -> if (income.isEmpty()) item {
                        FaylumiPageContainer { FaylumiEmptyState(stringResource(R.string.records_empty_income_title), stringResource(R.string.records_empty_income_body)) }
                    } else items(income, key = { it.id }) { inc ->
                        FaylumiPageContainer {
                            FaylumiCard {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(inc.description, style = MaterialTheme.typography.titleMedium)
                                        Text("${app.faylumi.core.common.LocalizedLabels.category(inc.category)} • ${inc.date}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Text(FaylumiLogic.formatMoneyMinor(inc.amountMinor, inc.currencyCode), style = MaterialTheme.typography.titleMedium)
                                    IconButton(onClick = { clearEditing(); editingIncome = inc; showAdd = true }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit))
                                    }
                                    IconButton(onClick = { scope.launch { repo.deleteIncome(inc.id) } }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                    2 -> if (budgets.isEmpty()) item {
                        FaylumiPageContainer { FaylumiEmptyState(stringResource(R.string.records_empty_budgets_title), stringResource(R.string.records_empty_budgets_body)) }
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
                                            stringResource(
                                                R.string.records_spent_of,
                                                FaylumiLogic.formatMoneyMinor(spentForBudget, b.currencyCode),
                                                FaylumiLogic.formatMoneyMinor(b.limitMinor, b.currencyCode)
                                            ),
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Text(
                                            stringResource(R.string.records_remaining, FaylumiLogic.formatMoneyMinor(remaining, b.currencyCode)),
                                            color = if (remaining < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                    IconButton(onClick = { clearEditing(); editingBudget = b; showAdd = true }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit))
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
                        FaylumiPageContainer { FaylumiEmptyState(stringResource(R.string.records_empty_goals_title), stringResource(R.string.records_empty_goals_body)) }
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
                                    IconButton(onClick = { clearEditing(); editingGoal = g; showAdd = true }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.action_edit))
                                    }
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
            onClick = { clearEditing(); showAdd = true },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) { Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.action_add)) }
    }

    if (showAdd) {
        val errValidAmt = stringResource(R.string.err_valid_title_amount)
        val isEditing = (tab == 0 && editingExpense != null) ||
            (tab == 1 && editingIncome != null) ||
            (tab == 2 && editingBudget != null) ||
            (tab == 3 && editingGoal != null)
        val dialogKey = listOf(tab, editingExpense?.id, editingIncome?.id, editingBudget?.id, editingGoal?.id)
        val formatMinor = { minor: Long -> "%.2f".format(minor / 100.0) }

        var title by remember(dialogKey) {
            mutableStateOf(
                when (tab) {
                    0 -> editingExpense?.description ?: ""
                    1 -> editingIncome?.description ?: ""
                    2 -> editingBudget?.title ?: ""
                    else -> editingGoal?.title ?: ""
                }
            )
        }
        var amount by remember(dialogKey) {
            mutableStateOf(
                when (tab) {
                    0 -> editingExpense?.let { formatMinor(it.amountMinor) } ?: ""
                    1 -> editingIncome?.let { formatMinor(it.amountMinor) } ?: ""
                    2 -> editingBudget?.let { formatMinor(it.limitMinor) } ?: ""
                    else -> editingGoal?.let { formatMinor(it.targetMinor) } ?: ""
                }
            )
        }
        var currentSaved by remember(dialogKey) {
            mutableStateOf(editingGoal?.let { formatMinor(it.currentMinor) } ?: "0.00")
        }
        var category by remember(dialogKey) {
            mutableStateOf(
                when (tab) {
                    0 -> editingExpense?.category ?: "General"
                    1 -> editingIncome?.category ?: "Income"
                    2 -> editingBudget?.category ?: "General"
                    else -> "General"
                }
            )
        }
        var dateOrMonth by remember(dialogKey) {
            mutableStateOf(
                when (tab) {
                    0 -> editingExpense?.date ?: LocalDate.now().toString()
                    1 -> editingIncome?.date ?: LocalDate.now().toString()
                    2 -> editingBudget?.monthKey ?: YearMonth.now().toString()
                    else -> ""
                }
            )
        }
        var err by remember { mutableStateOf<String?>(null) }

        val addTitleRes = listOf(R.string.records_dlg_add_expense, R.string.records_dlg_add_income, R.string.records_dlg_add_budget, R.string.records_dlg_add_goal)
        val editTitleRes = listOf(R.string.records_dlg_edit_expense, R.string.records_dlg_edit_income, R.string.records_dlg_edit_budget, R.string.records_dlg_edit_goal)

        AlertDialog(
            onDismissRequest = { showAdd = false; clearEditing() },
            title = { Text(stringResource((if (isEditing) editTitleRes else addTitleRes)[tab])) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it; err = null }, label = { Text(stringResource(R.string.records_desc_title_req)) }, singleLine = true)
                    OutlinedTextField(value = amount, onValueChange = { amount = it; err = null }, label = { Text(stringResource(if (tab == 3) R.string.records_target_amount_req else R.string.records_amount_req)) }, singleLine = true)
                    if (tab == 3) {
                        OutlinedTextField(value = currentSaved, onValueChange = { currentSaved = it; err = null }, label = { Text(stringResource(R.string.records_current_saved)) }, singleLine = true)
                    } else {
                        OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text(stringResource(R.string.label_category)) }, singleLine = true)
                        OutlinedTextField(value = dateOrMonth, onValueChange = { dateOrMonth = it }, label = { Text(stringResource(if (tab == 2) R.string.label_month_format else R.string.label_date_format)) }, singleLine = true)
                    }
                    err?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val minor = FaylumiLogic.parseMoneyToMinor(amount)
                    val savedMinor = if (tab == 3) FaylumiLogic.parseMoneyToMinor(currentSaved) ?: 0L else 0L
                    if (title.isBlank() || minor == null) {
                        err = errValidAmt
                    } else {
                        val now = System.currentTimeMillis()
                        scope.launch {
                            when (tab) {
                                0 -> repo.saveExpense(
                                    editingExpense?.copy(
                                        amountMinor = minor,
                                        description = title.trim(),
                                        category = category.trim().ifEmpty { "General" },
                                        date = dateOrMonth.trim().ifEmpty { LocalDate.now().toString() }
                                    ) ?: ExpenseEntity(UUID.randomUUID().toString(), minor, "INR", title.trim(), category.trim().ifEmpty { "General" }, dateOrMonth.trim().ifEmpty { LocalDate.now().toString() }, "", now)
                                )
                                1 -> repo.saveIncome(
                                    editingIncome?.copy(
                                        amountMinor = minor,
                                        description = title.trim(),
                                        category = category.trim().ifEmpty { "Income" },
                                        date = dateOrMonth.trim().ifEmpty { LocalDate.now().toString() }
                                    ) ?: IncomeEntity(UUID.randomUUID().toString(), minor, "INR", title.trim(), category.trim().ifEmpty { "Income" }, dateOrMonth.trim().ifEmpty { LocalDate.now().toString() }, now)
                                )
                                2 -> repo.saveBudget(
                                    editingBudget?.copy(
                                        title = title.trim(),
                                        category = category.trim().ifEmpty { null },
                                        monthKey = dateOrMonth.trim().ifEmpty { YearMonth.now().toString() },
                                        limitMinor = minor
                                    ) ?: BudgetEntity(UUID.randomUUID().toString(), title.trim(), category.trim().ifEmpty { null }, dateOrMonth.trim().ifEmpty { YearMonth.now().toString() }, minor, "INR")
                                )
                                3 -> repo.saveGoal(
                                    editingGoal?.copy(
                                        title = title.trim(),
                                        targetMinor = minor,
                                        currentMinor = savedMinor
                                    ) ?: SavingsGoalEntity(UUID.randomUUID().toString(), title.trim(), minor, savedMinor, "INR", null, now)
                                )
                            }
                        }
                        showAdd = false
                        clearEditing()
                    }
                }) { Text(stringResource(R.string.action_save)) }
            },
            dismissButton = { TextButton(onClick = { showAdd = false; clearEditing() }) { Text(stringResource(R.string.action_cancel)) } }
        )
    }
}
