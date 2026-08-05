package com.example.flatmates.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flatmates.data.entity.ExpenseEntity
import com.example.flatmates.data.entity.MemberEntity
import com.example.flatmates.ui.components.*
import com.example.flatmates.ui.viewmodel.DebtSettlement
import com.example.flatmates.ui.viewmodel.MemberBalance

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpensesScreen(
    expenses: List<ExpenseEntity>,
    memberBalances: List<MemberBalance>,
    settlements: List<DebtSettlement>,
    members: List<MemberEntity>,
    activeMember: MemberEntity?,
    onAddExpense: (String, Double, String, String) -> Unit,
    onSettleAll: () -> Unit,
    onDeleteExpense: (String) -> Unit,
    onNavigateToAnalytics: (() -> Unit)? = null
) {
    var selectedCategoryFilter by remember { mutableStateOf("All") }
    var showAddDialog by remember { mutableStateOf(false) }
    var showSettlementSheet by remember { mutableStateOf(false) }

    val categories = listOf("All", "Rent", "Electricity", "Water", "WiFi", "Furniture", "Groceries", "Other")

    val filteredExpenses = expenses.filter {
        if (selectedCategoryFilter == "All") true
        else it.category.equals(selectedCategoryFilter, ignoreCase = true)
    }

    val totalAmount = filteredExpenses.sumOf { it.amount }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier.testTag("add_expense_fab"),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Expense")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 80.dp)
        ) {
            // Header summary
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Expense Ledger", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatCurrency(totalAmount), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (onNavigateToAnalytics != null) {
                                    OutlinedButton(
                                        onClick = onNavigateToAnalytics,
                                        modifier = Modifier.testTag("open_analytics_btn")
                                    ) {
                                        Icon(Icons.Default.PieChart, contentDescription = "Analytics", modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Analytics", fontSize = 13.sp)
                                    }
                                }

                                Button(
                                    onClick = { showSettlementSheet = true },
                                    modifier = Modifier.testTag("settle_up_btn"),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669))
                                ) {
                                    Icon(Icons.Default.Handshake, contentDescription = "Settle Up", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Settle Up", fontSize = 13.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Individual Member Net Balances Row
                        Text("Member Balances", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(memberBalances) { mb ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (mb.netBalance >= 0) Color(0xFFD1FAE5) else Color(0xFFFFE4E6)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("${mb.member.avatarSymbol} ${mb.member.name.split(" ").first()}: ", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                        Text(
                                            text = if (mb.netBalance >= 0) "+${formatCurrency(mb.netBalance)}" else formatCurrency(mb.netBalance),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (mb.netBalance >= 0) Color(0xFF047857) else Color(0xFFBE123C)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Category Filters
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategoryFilter == cat,
                            onClick = { selectedCategoryFilter = cat },
                            label = { Text(cat) },
                            leadingIcon = if (selectedCategoryFilter == cat) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                            } else null
                        )
                    }
                }
            }

            // Expense Items
            if (filteredExpenses.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.ReceiptLong, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.Gray)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No expenses logged for this category.", color = Color.Gray)
                        }
                    }
                }
            } else {
                items(filteredExpenses, key = { it.id }) { expense ->
                    ExpenseItemCard(
                        expense = expense,
                        onDelete = { onDeleteExpense(expense.id) }
                    )
                }
            }
        }
    }

    // Add Expense Dialog
    if (showAddDialog) {
        AddExpenseModalDialog(
            activeMemberName = activeMember?.name ?: "Flatmate",
            onDismiss = { showAddDialog = false },
            onConfirm = { title, amount, category, notes ->
                onAddExpense(title, amount, category, notes)
                showAddDialog = false
            }
        )
    }

    // Settlement Bottom Sheet
    if (showSettlementSheet) {
        ModalBottomSheet(onDismissRequest = { showSettlementSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text("Smart Debt Settlement", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Calculates minimal payment transfers to balance the flat.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)

                Spacer(modifier = Modifier.height(16.dp))

                if (settlements.isEmpty()) {
                    Text("🎉 All flat balances are zero!", fontWeight = FontWeight.Bold, color = Color(0xFF059669))
                } else {
                    settlements.forEach { s ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("🔴 ${s.debtorName} pays", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                                    Text("🟢 ${s.creditorName}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                                Text(formatCurrency(s.amount), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        onSettleAll()
                        showSettlementSheet = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669))
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Mark All Settled & Clear Balances")
                }
            }
        }
    }
}

@Composable
fun ExpenseItemCard(
    expense: ExpenseEntity,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val (icon, color) = getCategoryMeta(expense.category)
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = expense.category, tint = color)
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = expense.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Paid by ${expense.paidByName} • ${expense.category}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (expense.notes.isNotBlank()) {
                    Text(text = expense.notes, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatCurrency(expense.amount),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (expense.isSettled) {
                    Text("Settled", style = MaterialTheme.typography.labelSmall, color = Color(0xFF059669))
                } else {
                    Text("Pending Settle", style = MaterialTheme.typography.labelSmall, color = Color(0xFFE11D48))
                }
            }
        }
    }
}

@Composable
fun AddExpenseModalDialog(
    activeMemberName: String,
    onDismiss: () -> Unit,
    onConfirm: (String, Double, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Groceries") }
    var notes by remember { mutableStateOf("") }

    val categoryList = listOf("Rent", "Electricity", "Water", "WiFi", "Furniture", "Groceries", "Other")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Shared Expense", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Expense Title (e.g. WiFi Bill)") },
                    modifier = Modifier.fillMaxWidth().testTag("expense_title_input")
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount ($)") },
                    modifier = Modifier.fillMaxWidth().testTag("expense_amount_input")
                )
                Text("Category:", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categoryList) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat, fontSize = 12.sp) }
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes / Landlord receipt info") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Payer: $activeMemberName (You)", fontSize = 12.sp, color = Color.Gray)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    if (title.isNotBlank() && amt > 0) {
                        onConfirm(title.trim(), amt, category, notes.trim())
                    }
                },
                modifier = Modifier.testTag("save_expense_btn")
            ) {
                Text("Add Expense")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
