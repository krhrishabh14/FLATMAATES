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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flatmates.data.entity.*
import com.example.flatmates.ui.components.*
import com.example.flatmates.ui.viewmodel.DebtSettlement
import com.example.flatmates.ui.viewmodel.MemberBalance

@Composable
fun DashboardScreen(
    flat: FlatEntity?,
    activeMember: MemberEntity?,
    members: List<MemberEntity>,
    totalSpend: Double,
    memberBalances: List<MemberBalance>,
    settlements: List<DebtSettlement>,
    expenses: List<ExpenseEntity>,
    chores: List<ChoreEntity>,
    meals: List<MealOptionEntity>,
    bills: List<BillReminderEntity>,
    onNavigateTo: (String) -> Unit,
    onQuickAddExpense: () -> Unit,
    onNudgeChore: (ChoreEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp)
    ) {
        // Flat Hero Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("flat_hero_card"),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = flat?.name ?: "Flatmaates Home",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = "ID: ${flat?.code ?: "FLAT402"}",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = "• ${members.size} Members",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }

                        Button(
                            onClick = onQuickAddExpense,
                            modifier = Modifier.testTag("quick_add_expense_btn"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Expense", modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Expense", fontSize = 13.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Total Shared Expenses",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                            )
                            Text(
                                text = formatCurrency(totalSpend),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }

                        // Logged in user balance summary
                        val myBalance = memberBalances.find { it.member.id == activeMember?.id }?.netBalance ?: 0.0
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Your Balance",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                            )
                            Text(
                                text = if (myBalance >= 0) "+${formatCurrency(myBalance)}" else formatCurrency(myBalance),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (myBalance >= 0) Color(0xFF059669) else Color(0xFFE11D48)
                            )
                        }
                    }
                }
            }
        }

        // Quick Navigation Pills
        item {
            Text(
                text = "Quick Flat Hub",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    QuickActionChip("My Profile", Icons.Default.Person, Color(0xFF6366F1)) { onNavigateTo("profile") }
                }
                item {
                    QuickActionChip("Analytics", Icons.Default.PieChart, Color(0xFF0284C7)) { onNavigateTo("analytics") }
                }
                item {
                    QuickActionChip("Expenses", Icons.Default.AccountBalanceWallet, Color(0xFF4F46E5)) { onNavigateTo("expenses") }
                }
                item {
                    QuickActionChip("Shopping List", Icons.Default.ShoppingCart, Color(0xFF10B981)) { onNavigateTo("shopping") }
                }
                item {
                    QuickActionChip("Meals & Plan", Icons.Default.Restaurant, Color(0xFFF59E0B)) { onNavigateTo("food") }
                }
                item {
                    QuickActionChip("Chores", Icons.Default.CleaningServices, Color(0xFFEC4899)) { onNavigateTo("chores") }
                }
                item {
                    QuickActionChip("Flat Chat", Icons.Default.Chat, Color(0xFF8B5CF6)) { onNavigateTo("chat") }
                }
                item {
                    QuickActionChip("Bill Reminders", Icons.Default.Notifications, Color(0xFF06B6D4)) { onNavigateTo("bills") }
                }
            }
        }

        // Debt Settlements Summary (Who owes whom)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateTo("expenses") },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.SwapHoriz, contentDescription = "Settlements", tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Pending Settle-Up Ledger", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        }
                        Text("View All >", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (settlements.isEmpty()) {
                        Text(
                            text = "🎉 Everyone is all settled up!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF059669)
                        )
                    } else {
                        settlements.take(3).forEach { s ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("🔴 ${s.debtorName}", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                                    Text(" owes ", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                                    Text("🟢 ${s.creditorName}", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                                }
                                Text(
                                    text = formatCurrency(s.amount),
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Today's Meals & Polls Banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.SoupKitchen, contentDescription = "Meals", tint = Color(0xFFF59E0B))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Tonight's Meal Voting", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        }
                        IconButton(onClick = { onNavigateTo("food") }) {
                            Icon(Icons.Default.ArrowForward, contentDescription = "Open Food")
                        }
                    }

                    val activeMeals = meals.filter { it.status == "PROPOSED" || it.status == "ACCEPTED" }
                    if (activeMeals.isEmpty()) {
                        Text("No meals proposed yet. Propose dinner in Food tab!", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    } else {
                        activeMeals.take(2).forEach { m ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .background(
                                        if (m.status == "ACCEPTED") Color(0xFFFEF3C7) else MaterialTheme.colorScheme.surfaceVariant,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(m.mealName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("Proposed by ${m.proposedByName} • ${m.mealType}", fontSize = 12.sp, color = Color.Gray)
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFFF59E0B),
                                    contentColor = Color.White
                                ) {
                                    Text("${m.votesCount} Votes", modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Pending Household Chores
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CleaningServices, contentDescription = "Chores", tint = Color(0xFFEC4899))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Pending Household Tasks", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        }
                        TextButton(onClick = { onNavigateTo("chores") }) {
                            Text("Chores Hub >")
                        }
                    }

                    val pendingChores = chores.filter { !it.isCompleted }
                    if (pendingChores.isEmpty()) {
                        Text("✨ All household tasks complete!", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF059669))
                    } else {
                        pendingChores.take(3).forEach { c ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Default.RadioButtonUnchecked, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(c.title, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                                        Text("Assigned: ${c.assignedMemberName}", fontSize = 11.sp, color = Color.Gray)
                                    }
                                }

                                TextButton(
                                    onClick = { onNudgeChore(c) },
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Text("⏰ Nudge", fontSize = 11.sp, color = Color(0xFFEC4899))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Upcoming Bill Reminders
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Notifications, contentDescription = "Bills", tint = Color(0xFF06B6D4))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Upcoming Bills Due", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        }
                        TextButton(onClick = { onNavigateTo("bills") }) {
                            Text("Bill Tracker >")
                        }
                    }

                    val unpaidBills = bills.filter { !it.isPaid }
                    if (unpaidBills.isEmpty()) {
                        Text("No upcoming unpaid bills.", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    } else {
                        unpaidBills.take(2).forEach { b ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CategoryChip(category = b.category)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(b.title, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                                }
                                Text(formatCurrency(b.amount), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuickActionChip(
    label: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = 0.12f),
        contentColor = color
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(imageVector = icon, contentDescription = label, modifier = Modifier.size(18.dp))
            Text(text = label, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}
