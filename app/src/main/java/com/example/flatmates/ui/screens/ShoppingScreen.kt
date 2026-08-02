package com.example.flatmates.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flatmates.data.entity.ShoppingItemEntity
import com.example.flatmates.ui.components.CategoryChip
import com.example.flatmates.ui.components.formatCurrency

@Composable
fun ShoppingScreen(
    shoppingItems: List<ShoppingItemEntity>,
    onAddItem: (String, Double, String) -> Unit,
    onToggleBought: (ShoppingItemEntity, Boolean) -> Unit,
    onDeleteItem: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Need to Buy, 1 = Already Bought

    val needToBuy = shoppingItems.filter { !it.isBought }
    val alreadyBought = shoppingItems.filter { it.isBought }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier.testTag("add_shopping_fab"),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Item")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("🛒 Needed (${needToBuy.size})", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("✅ Purchased (${alreadyBought.size})", fontWeight = FontWeight.Bold) }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            val displayList = if (selectedTab == 0) needToBuy else alreadyBought

            if (displayList.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(if (selectedTab == 0) "Shopping list is clear!" else "No items bought yet.", color = Color.Gray)
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(displayList, key = { it.id }) { item ->
                        ShoppingCard(
                            item = item,
                            onToggle = { convertExpense -> onToggleBought(item, convertExpense) },
                            onDelete = { onDeleteItem(item.id) }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var estPriceText by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Household") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Shopping Request", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Item Name (e.g. Paper Towels)") },
                        modifier = Modifier.fillMaxWidth().testTag("shopping_name_input")
                    )
                    OutlinedTextField(
                        value = estPriceText,
                        onValueChange = { estPriceText = it },
                        label = { Text("Estimated Price ($)") },
                        modifier = Modifier.fillMaxWidth().testTag("shopping_price_input")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Household", "Kitchen", "Snacks", "Toiletries").forEach { c ->
                            FilterChip(
                                selected = category == c,
                                onClick = { category = c },
                                label = { Text(c, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val price = estPriceText.toDoubleOrNull() ?: 0.0
                        if (title.isNotBlank()) {
                            onAddItem(title.trim(), price, "Household")
                            showAddDialog = false
                        }
                    },
                    modifier = Modifier.testTag("save_shopping_btn")
                ) {
                    Text("Add to List")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun ShoppingCard(
    item: ShoppingItemEntity,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    var showExpensePrompt by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (item.isBought) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = item.isBought,
                onCheckedChange = { checked ->
                    if (checked) {
                        showExpensePrompt = true
                    } else {
                        onToggle(false)
                    }
                }
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (item.isBought) TextDecoration.LineThrough else TextDecoration.None
                )
                Text(
                    text = "Requested by ${item.requestedByName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }

            if (item.estimatedPrice > 0) {
                Text(
                    text = formatCurrency(item.estimatedPrice),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            IconButton(onClick = onDelete) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = Color.Gray)
            }
        }
    }

    if (showExpensePrompt) {
        AlertDialog(
            onDismissRequest = {
                onToggle(false)
                showExpensePrompt = false
            },
            title = { Text("Bought Item!") },
            text = { Text("Do you want to automatically add '${item.title}' (${formatCurrency(item.estimatedPrice)}) to shared flat expenses?") },
            confirmButton = {
                Button(onClick = {
                    onToggle(true)
                    showExpensePrompt = false
                }) {
                    Text("Yes, Split Expense")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    onToggle(false)
                    showExpensePrompt = false
                }) {
                    Text("Just Mark Bought")
                }
            }
        )
    }
}
