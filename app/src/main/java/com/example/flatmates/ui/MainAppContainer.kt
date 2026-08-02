package com.example.flatmates.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.flatmates.ui.components.MemberAvatar
import com.example.flatmates.ui.screens.*
import com.example.flatmates.ui.viewmodel.FlatViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContainer(
    viewModel: FlatViewModel
) {
    val flat by viewModel.currentFlat.collectAsStateWithLifecycle()
    val activeMember by viewModel.activeMember.collectAsStateWithLifecycle()
    val members by viewModel.members.collectAsStateWithLifecycle()
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()
    val memberBalances by viewModel.memberBalances.collectAsStateWithLifecycle()
    val settlements by viewModel.settlements.collectAsStateWithLifecycle()
    val totalSpend by viewModel.totalExpensesAmount.collectAsStateWithLifecycle()
    val shoppingItems by viewModel.shoppingItems.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val meals by viewModel.meals.collectAsStateWithLifecycle()
    val chores by viewModel.chores.collectAsStateWithLifecycle()
    val bills by viewModel.bills.collectAsStateWithLifecycle()
    val loginError by viewModel.loginErrorMessage.collectAsStateWithLifecycle()

    var currentScreen by remember { mutableStateOf("dashboard") }
    var showMemberSwitchMenu by remember { mutableStateOf(false) }
    var showLoginModal by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = flat?.name ?: "Flatmaates",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            maxLines = 1
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = flat?.code ?: "FLAT402",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                actions = {
                    // Profile Switcher Chip
                    Box {
                        Surface(
                            onClick = { showMemberSwitchMenu = true },
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.testTag("member_profile_switch_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MemberAvatar(
                                    symbol = activeMember?.avatarSymbol ?: "👤",
                                    colorHex = activeMember?.avatarColorHex ?: "#38BDF8",
                                    sizeDp = 26
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = activeMember?.name?.split(" ")?.first() ?: "User",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Switch")
                            }
                        }

                        DropdownMenu(
                            expanded = showMemberSwitchMenu,
                            onDismissRequest = { showMemberSwitchMenu = false }
                        ) {
                            Text(
                                text = "Switch Logged-in Profile:",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Gray
                            )
                            members.forEach { m ->
                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            MemberAvatar(symbol = m.avatarSymbol, colorHex = m.avatarColorHex, sizeDp = 24)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(m.name, fontWeight = if (m.id == activeMember?.id) FontWeight.Bold else FontWeight.Normal)
                                        }
                                    },
                                    onClick = {
                                        viewModel.setCurrentMember(m.id)
                                        showMemberSwitchMenu = false
                                    }
                                )
                            }
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("🔑 Switch / Join Flat") },
                                onClick = {
                                    showMemberSwitchMenu = false
                                    showLoginModal = true
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                NavigationBarItem(
                    selected = currentScreen == "dashboard",
                    onClick = { currentScreen = "dashboard" },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Overview", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_dashboard")
                )
                NavigationBarItem(
                    selected = currentScreen == "expenses",
                    onClick = { currentScreen = "expenses" },
                    icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Expenses") },
                    label = { Text("Expenses", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_expenses")
                )
                NavigationBarItem(
                    selected = currentScreen == "shopping",
                    onClick = { currentScreen = "shopping" },
                    icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Shopping") },
                    label = { Text("Shopping", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_shopping")
                )
                NavigationBarItem(
                    selected = currentScreen == "food",
                    onClick = { currentScreen = "food" },
                    icon = { Icon(Icons.Default.Restaurant, contentDescription = "Food") },
                    label = { Text("Meals", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_food")
                )
                NavigationBarItem(
                    selected = currentScreen == "chores",
                    onClick = { currentScreen = "chores" },
                    icon = { Icon(Icons.Default.CleaningServices, contentDescription = "Chores") },
                    label = { Text("Chores", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_chores")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                "dashboard" -> DashboardScreen(
                    flat = flat,
                    activeMember = activeMember,
                    members = members,
                    totalSpend = totalSpend,
                    memberBalances = memberBalances,
                    settlements = settlements,
                    expenses = expenses,
                    chores = chores,
                    meals = meals,
                    bills = bills,
                    onNavigateTo = { currentScreen = it },
                    onQuickAddExpense = { currentScreen = "expenses" },
                    onNudgeChore = { viewModel.nudgeMemberForChore(it) }
                )
                "expenses" -> ExpensesScreen(
                    expenses = expenses,
                    memberBalances = memberBalances,
                    settlements = settlements,
                    members = members,
                    activeMember = activeMember,
                    onAddExpense = { title, amt, cat, notes -> viewModel.addExpense(title, amt, cat, notes) },
                    onSettleAll = { viewModel.markAllExpensesSettled() },
                    onDeleteExpense = { viewModel.deleteExpense(it) }
                )
                "shopping" -> ShoppingScreen(
                    shoppingItems = shoppingItems,
                    onAddItem = { title, price, cat -> viewModel.addShoppingItem(title, price, cat) },
                    onToggleBought = { item, convertExpense -> viewModel.toggleShoppingBought(item, convertExpense) },
                    onDeleteItem = { viewModel.deleteShoppingItem(it) }
                )
                "food" -> FoodScreen(
                    meals = meals,
                    members = members,
                    activeMember = activeMember,
                    onProposeMeal = { name, type, day -> viewModel.addMealOption(name, type, day) },
                    onVoteMeal = { viewModel.voteForMeal(it) },
                    onDeleteMeal = { viewModel.deleteMealOption(it) }
                )
                "chores" -> ChoresScreen(
                    chores = chores,
                    members = members,
                    activeMember = activeMember,
                    onAddChore = { title, assId, assName, freq, pts -> viewModel.addChore(title, assId, assName, freq, pts) },
                    onToggleChore = { viewModel.toggleChoreCompletion(it) },
                    onNudge = { viewModel.nudgeMemberForChore(it) },
                    onDeleteChore = { viewModel.deleteChore(it) }
                )
                "chat" -> ChatScreen(
                    messages = chatMessages,
                    activeMember = activeMember,
                    onSendMessage = { txt, ann -> viewModel.sendChatMessage(txt, ann) }
                )
                "members" -> MembersScreen(
                    flat = flat,
                    members = members,
                    activeMemberId = activeMember?.id ?: "",
                    onSelectActiveMember = { viewModel.setCurrentMember(it) },
                    onAddMember = { n, r, p, u, s, c -> viewModel.addMember(n, r, p, u, s, c) },
                    onDeleteMember = { viewModel.deleteMember(it) }
                )
                "bills" -> BillsScreen(
                    bills = bills,
                    onAddBill = { t, a, d, c -> viewModel.addBillReminder(t, a, d, c) },
                    onTogglePaid = { viewModel.toggleBillPaid(it) },
                    onDeleteBill = { viewModel.deleteBill(it) }
                )
            }
        }
    }

    if (showLoginModal) {
        ModalBottomSheet(onDismissRequest = { showLoginModal = false }) {
            LoginFlatScreen(
                errorMessage = loginError,
                onJoinOrCreate = { name, code, isNew ->
                    viewModel.joinOrCreateFlat(name, code, isNew)
                    if (loginError == null) {
                        showLoginModal = false
                    }
                }
            )
        }
    }
}
