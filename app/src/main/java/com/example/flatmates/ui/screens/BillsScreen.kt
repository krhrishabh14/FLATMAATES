package com.example.flatmates.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flatmates.data.entity.BillReminderEntity
import com.example.flatmates.ui.components.CategoryChip
import com.example.flatmates.ui.components.formatCurrency

@Composable
fun BillsScreen(
    bills: List<BillReminderEntity>,
    onAddBill: (String, Double, Int, String) -> Unit,
    onTogglePaid: (BillReminderEntity) -> Unit,
    onDeleteBill: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier.testTag("add_bill_fab"),
                containerColor = Color(0xFF06B6D4),
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Bill")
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
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = Color(0xFF06B6D4))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Recurring Bill Payment Tracker", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Text("Never miss rent, electricity, or WiFi due dates again.", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }

            if (bills.isEmpty()) {
                item { Text("No upcoming bill reminders.", color = Color.Gray) }
            } else {
                items(bills, key = { it.id }) { bill ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (bill.isPaid) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = bill.isPaid,
                                onCheckedChange = { onTogglePaid(bill) }
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(bill.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    CategoryChip(category = bill.category)
                                }
                                Text("Monthly • Due soon", fontSize = 12.sp, color = Color.Gray)
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(formatCurrency(bill.amount), fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = if (bill.isPaid) Color(0xFFD1FAE5) else Color(0xFFFFE4E6)
                                ) {
                                    Text(
                                        text = if (bill.isPaid) "Paid ✅" else "Pending ⏰",
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (bill.isPaid) Color(0xFF047857) else Color(0xFFBE123C)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var amountText by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Rent") }
        var daysFromNowText by remember { mutableStateOf("5") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Bill Reminder", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Bill Title (e.g. WiFi Bill)") },
                        modifier = Modifier.fillMaxWidth().testTag("bill_title_input")
                    )
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("Bill Amount ($)") },
                        modifier = Modifier.fillMaxWidth().testTag("bill_amount_input")
                    )
                    OutlinedTextField(
                        value = daysFromNowText,
                        onValueChange = { daysFromNowText = it },
                        label = { Text("Due in (Days)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amountText.toDoubleOrNull() ?: 0.0
                        val days = daysFromNowText.toIntOrNull() ?: 5
                        if (title.isNotBlank() && amt > 0) {
                            onAddBill(title.trim(), amt, days, "Rent")
                            showAddDialog = false
                        }
                    },
                    modifier = Modifier.testTag("save_bill_btn")
                ) {
                    Text("Add Bill")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}
