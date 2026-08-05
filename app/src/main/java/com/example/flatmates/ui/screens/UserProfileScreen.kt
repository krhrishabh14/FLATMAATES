package com.example.flatmates.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flatmates.data.entity.*
import com.example.flatmates.ui.components.MemberAvatar
import com.example.flatmates.ui.components.formatCurrency
import com.example.flatmates.ui.viewmodel.DebtSettlement
import com.example.flatmates.ui.viewmodel.MemberBalance
import java.text.SimpleDateFormat
import java.util.*

data class UserActivityItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val timestamp: Long,
    val type: ActivityType,
    val amount: Double? = null
)

enum class ActivityType {
    EXPENSE, SHOPPING_REQUESTED, SHOPPING_BOUGHT, MEAL_PROPOSED, CHORE_COMPLETED, CHAT
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileScreen(
    activeMember: MemberEntity?,
    members: List<MemberEntity>,
    chores: List<ChoreEntity>,
    expenses: List<ExpenseEntity>,
    shoppingItems: List<ShoppingItemEntity>,
    meals: List<MealOptionEntity>,
    chatMessages: List<ChatMessageEntity>,
    memberBalances: List<MemberBalance>,
    settlements: List<DebtSettlement>,
    isDarkTheme: Boolean = false,
    onToggleTheme: ((Boolean) -> Unit)? = null,
    onToggleChore: (ChoreEntity) -> Unit,
    onSelectMember: (String) -> Unit,
    onSettleUp: () -> Unit
) {
    // Roommate profile currently being viewed (defaults to active member)
    var viewedMemberId by remember(activeMember) {
        mutableStateOf(activeMember?.id ?: members.firstOrNull()?.id ?: "")
    }

    val viewedMember = remember(viewedMemberId, members) {
        members.find { it.id == viewedMemberId } ?: activeMember ?: members.firstOrNull()
    }

    val isSelf = viewedMember?.id == activeMember?.id

    // Member balance stats
    val balanceObj = remember(viewedMemberId, memberBalances) {
        memberBalances.find { it.member.id == viewedMemberId }
    }
    val netBalance = balanceObj?.netBalance ?: 0.0

    // Detailed settlements for viewed member
    val relevantSettlements = remember(viewedMember, settlements) {
        if (viewedMember == null) emptyList()
        else settlements.filter { it.debtorName == viewedMember.name || it.creditorName == viewedMember.name }
    }

    // Expenses paid by this member
    val memberExpenses = remember(viewedMemberId, expenses) {
        expenses.filter { it.paidById == viewedMemberId }
    }
    val totalPaidUpfront = remember(memberExpenses) { memberExpenses.sumOf { it.amount } }

    // Chores assigned to this member
    val assignedChores = remember(viewedMemberId, chores) {
        chores.filter { it.assignedMemberId == viewedMemberId }
    }

    var choreFilter by remember { mutableStateOf("All") } // All, Pending, Completed
    val filteredChores = remember(assignedChores, choreFilter) {
        when (choreFilter) {
            "Pending" -> assignedChores.filter { !it.isCompleted }
            "Completed" -> assignedChores.filter { it.isCompleted }
            else -> assignedChores
        }
    }

    // Aggregate recent activity for this member
    val recentActivities = remember(viewedMemberId, expenses, shoppingItems, meals, chores, chatMessages) {
        val list = mutableListOf<UserActivityItem>()
        val memberName = viewedMember?.name ?: ""

        // 1. Expenses paid
        expenses.filter { it.paidById == viewedMemberId }.forEach { exp ->
            list.add(
                UserActivityItem(
                    id = "exp_${exp.id}",
                    title = "Paid for ${exp.title}",
                    subtitle = "Category: ${exp.category} • ${if (exp.isSettled) "Settled" else "Active"}",
                    timestamp = exp.dateTimestamp,
                    type = ActivityType.EXPENSE,
                    amount = exp.amount
                )
            )
        }

        // 2. Shopping items requested or bought
        shoppingItems.forEach { item ->
            if (item.requestedById == viewedMemberId) {
                list.add(
                    UserActivityItem(
                        id = "shop_req_${item.id}",
                        title = "Requested ${item.title}",
                        subtitle = "Shopping List (${item.category})",
                        timestamp = System.currentTimeMillis() - 86400000L, // approximate fallback
                        type = ActivityType.SHOPPING_REQUESTED,
                        amount = item.estimatedPrice
                    )
                )
            }
            if (item.boughtById == viewedMemberId) {
                list.add(
                    UserActivityItem(
                        id = "shop_bought_${item.id}",
                        title = "Bought ${item.title}",
                        subtitle = "Purchased for Flat",
                        timestamp = System.currentTimeMillis() - 43200000L,
                        type = ActivityType.SHOPPING_BOUGHT,
                        amount = item.estimatedPrice
                    )
                )
            }
        }

        // 3. Meals proposed
        meals.filter { it.proposedById == viewedMemberId }.forEach { meal ->
            list.add(
                UserActivityItem(
                    id = "meal_${meal.id}",
                    title = "Proposed ${meal.mealName}",
                    subtitle = "${meal.mealType} (${meal.dayOfWeek}) • ${meal.votesCount} votes",
                    timestamp = System.currentTimeMillis() - 172800000L,
                    type = ActivityType.MEAL_PROPOSED
                )
            )
        }

        // 4. Chores assigned/completed
        chores.filter { it.assignedMemberId == viewedMemberId && it.isCompleted }.forEach { chore ->
            list.add(
                UserActivityItem(
                    id = "chore_${chore.id}",
                    title = "Completed Chore: ${chore.title}",
                    subtitle = "+${chore.points} Karma Points earned",
                    timestamp = chore.dueDate,
                    type = ActivityType.CHORE_COMPLETED
                )
            )
        }

        // 5. Chat messages
        chatMessages.filter { it.senderId == viewedMemberId }.take(5).forEach { chat ->
            list.add(
                UserActivityItem(
                    id = "chat_${chat.id}",
                    title = "Posted in Flat Chat",
                    subtitle = "\"${chat.message}\"",
                    timestamp = chat.timestamp,
                    type = ActivityType.CHAT
                )
            )
        }

        list.sortedByDescending { it.timestamp }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (isSelf) "My Roommate Profile" else "${viewedMember?.name}'s Profile",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Personal tasks, balances & activity",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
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
            // 1. Roommate Profile Selector Chips
            item {
                Column {
                    Text(
                        text = "Select Roommate Profile:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp)
                    ) {
                        items(members) { member ->
                            val isSelected = member.id == viewedMemberId
                            Surface(
                                onClick = {
                                    viewedMemberId = member.id
                                    onSelectMember(member.id)
                                },
                                shape = RoundedCornerShape(20.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                                modifier = Modifier.testTag("select_profile_${member.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    MemberAvatar(
                                        symbol = member.avatarSymbol,
                                        colorHex = member.avatarColorHex,
                                        sizeDp = 24
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = member.name.split(" ").first() + if (member.id == activeMember?.id) " (You)" else "",
                                        fontSize = 13.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Main Profile Header Card
            item {
                if (viewedMember != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_header_card"),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(contentAlignment = Alignment.BottomEnd) {
                                MemberAvatar(
                                    symbol = viewedMember.avatarSymbol,
                                    colorHex = viewedMember.avatarColorHex,
                                    sizeDp = 72
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFF10B981),
                                    modifier = Modifier.size(20.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Default.Check,
                                            contentDescription = "Active",
                                            tint = Color.White,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = viewedMember.name,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                ) {
                                    Text(
                                        text = viewedMember.role,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0xFFF59E0B).copy(alpha = 0.15f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.Star,
                                            contentDescription = null,
                                            tint = Color(0xFFD97706),
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "${viewedMember.karmaPoints} Karma",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFB45309)
                                        )
                                    }
                                }
                            }

                            if (viewedMember.phone.isNotEmpty() || viewedMember.upiId.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    if (viewedMember.phone.isNotEmpty()) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Default.Phone,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = viewedMember.phone,
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    if (viewedMember.upiId.isNotEmpty()) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Default.QrCode,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "UPI: ${viewedMember.upiId}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2b. App Appearance & Theme Preference Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_theme_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isDarkTheme) Icons.Default.DarkMode else Icons.Default.LightMode,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "App Theme & Appearance",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isDarkTheme) "Dark Mode Active (Warm Charcoal)" else "Light Mode Active (Warm Milk & Oat)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (onToggleTheme != null) {
                                Switch(
                                    checked = isDarkTheme,
                                    onCheckedChange = { onToggleTheme(it) },
                                    thumbContent = {
                                        Icon(
                                            imageVector = if (isDarkTheme) Icons.Default.DarkMode else Icons.Default.LightMode,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    },
                                    modifier = Modifier.testTag("profile_theme_switch")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Theme Mode Segmented Selector Chips
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                onClick = { onToggleTheme?.invoke(false) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (!isDarkTheme) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.LightMode,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = if (!isDarkTheme) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Light Mode",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (!isDarkTheme) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Surface(
                                onClick = { onToggleTheme?.invoke(true) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isDarkTheme) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.DarkMode,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = if (isDarkTheme) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Dark Mode",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDarkTheme) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Outstanding Balances Section
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_balance_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Outstanding Balance",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Flat expense sharing status",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Button(
                                onClick = onSettleUp,
                                modifier = Modifier.testTag("profile_settle_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669))
                            ) {
                                Icon(Icons.Default.Handshake, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Settle Up", fontSize = 12.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Net Balance Banner
                        val balanceColor = when {
                            netBalance > 0.05 -> Color(0xFF059669)
                            netBalance < -0.05 -> Color(0xFFDC2626)
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                        val balanceStatusText = when {
                            netBalance > 0.05 -> "Flatmates owe ${viewedMember?.name?.split(" ")?.first()}"
                            netBalance < -0.05 -> "${viewedMember?.name?.split(" ")?.first()} owes flatmates"
                            else -> "All Settled Up!"
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = balanceColor.copy(alpha = 0.12f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, balanceColor.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = balanceStatusText,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = balanceColor
                                    )
                                    Text(
                                        text = formatCurrency(kotlin.math.abs(netBalance)),
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = balanceColor
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "Paid Upfront: ${formatCurrency(totalPaidUpfront)}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${memberExpenses.size} expenses logged",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Detailed Peer-to-Peer Debts for this roommate
                        if (relevantSettlements.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Peer-to-Peer Breakdown:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            relevantSettlements.forEach { item ->
                                val isDebtor = item.debtorName == viewedMember?.name
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = if (isDebtor) Icons.Default.ArrowForward else Icons.Default.ArrowBack,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp),
                                            tint = if (isDebtor) Color(0xFFEF4444) else Color(0xFF10B981)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isDebtor) "Owes ${item.creditorName}" else "${item.debtorName} owes",
                                            fontSize = 13.sp
                                        )
                                    }

                                    Text(
                                        text = formatCurrency(item.amount),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDebtor) Color(0xFFDC2626) else Color(0xFF059669)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Personal Chore & Task Section
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_chores_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Assigned Chores & Tasks",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${assignedChores.count { !it.isCompleted }} pending • ${assignedChores.count { it.isCompleted }} done",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // Filter Chips
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf("All", "Pending", "Completed").forEach { filter ->
                                    val isSelected = choreFilter == filter
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { choreFilter = filter },
                                        label = { Text(filter, fontSize = 10.sp) },
                                        modifier = Modifier.height(28.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (filteredChores.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (assignedChores.isEmpty()) "No chores currently assigned to ${viewedMember?.name?.split(" ")?.first()} 🎉" else "No $choreFilter chores found.",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            filteredChores.forEach { chore ->
                                ChoreItemRow(
                                    chore = chore,
                                    canToggle = isSelf,
                                    onToggle = { onToggleChore(chore) }
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }
            }

            // 5. Personal Recent Activity Log
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_activity_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "Recent Activity Timeline",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Expenses, chores, and flat interactions by ${viewedMember?.name?.split(" ")?.first()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        if (recentActivities.isEmpty()) {
                            Text(
                                text = "No recent activity recorded.",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            recentActivities.take(8).forEach { activity ->
                                ActivityTimelineItem(activity = activity)
                                Spacer(modifier = Modifier.height(10.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChoreItemRow(
    chore: ChoreEntity,
    canToggle: Boolean,
    onToggle: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = canToggle, onClick = onToggle)
            .testTag("chore_item_${chore.id}"),
        color = if (chore.isCompleted) Color(0xFF10B981).copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (chore.isCompleted) Color(0xFF10B981).copy(alpha = 0.3f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = chore.isCompleted,
                onCheckedChange = if (canToggle) { _ -> onToggle() } else null,
                colors = CheckboxDefaults.colors(checkedColor = Color(0xFF10B981))
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = chore.title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = if (chore.isCompleted) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${chore.frequency} • ${chore.points} pts",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (chore.isCompleted) Color(0xFF10B981).copy(alpha = 0.15f) else MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = if (chore.isCompleted) "Done" else "Pending",
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (chore.isCompleted) Color(0xFF059669) else MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}

@Composable
fun ActivityTimelineItem(activity: UserActivityItem) {
    val (icon, iconColor) = when (activity.type) {
        ActivityType.EXPENSE -> Icons.Default.ReceiptLong to Color(0xFF6366F1)
        ActivityType.SHOPPING_REQUESTED -> Icons.Default.AddShoppingCart to Color(0xFF06B6D4)
        ActivityType.SHOPPING_BOUGHT -> Icons.Default.ShoppingBag to Color(0xFF10B981)
        ActivityType.MEAL_PROPOSED -> Icons.Default.Restaurant to Color(0xFFF59E0B)
        ActivityType.CHORE_COMPLETED -> Icons.Default.CheckCircle to Color(0xFF10B981)
        ActivityType.CHAT -> Icons.Default.ChatBubble to Color(0xFF8B5CF6)
    }

    val sdf = remember { SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = iconColor.copy(alpha = 0.15f),
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = activity.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = activity.subtitle,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (activity.amount != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = formatCurrency(activity.amount),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = iconColor
            )
        }
    }
}
