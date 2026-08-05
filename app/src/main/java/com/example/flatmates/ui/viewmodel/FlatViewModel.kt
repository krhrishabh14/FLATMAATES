package com.example.flatmates.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.flatmates.data.db.FlatDatabase
import com.example.flatmates.data.entity.*
import com.example.flatmates.data.repository.FlatRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

data class MemberBalance(
    val member: MemberEntity,
    val netBalance: Double // Positive = flat owes them, Negative = they owe flat
)

data class DebtSettlement(
    val debtorName: String,
    val creditorName: String,
    val amount: Double
)

class FlatViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FlatRepository
    private val _currentFlatId = MutableStateFlow("FLAT_DEFAULT_402")
    val currentFlatId: StateFlow<String> = _currentFlatId.asStateFlow()

    private val _currentMemberId = MutableStateFlow("m1") // Default logged in member
    val currentMemberId: StateFlow<String> = _currentMemberId.asStateFlow()

    private val _loginErrorMessage = MutableStateFlow<String?>(null)
    val loginErrorMessage: StateFlow<String?> = _loginErrorMessage.asStateFlow()

    private val _isDarkTheme = MutableStateFlow<Boolean?>(null)
    val isDarkTheme: StateFlow<Boolean?> = _isDarkTheme.asStateFlow()

    fun toggleTheme(isDark: Boolean) {
        _isDarkTheme.value = isDark
    }

    val currentFlat: StateFlow<FlatEntity?>
    val members: StateFlow<List<MemberEntity>>
    val expenses: StateFlow<List<ExpenseEntity>>
    val shoppingItems: StateFlow<List<ShoppingItemEntity>>
    val chatMessages: StateFlow<List<ChatMessageEntity>>
    val meals: StateFlow<List<MealOptionEntity>>
    val chores: StateFlow<List<ChoreEntity>>
    val bills: StateFlow<List<BillReminderEntity>>

    init {
        val db = FlatDatabase.getDatabase(application)
        repository = FlatRepository(db.flatDao())

        viewModelScope.launch {
            repository.seedSampleDataIfEmpty(_currentFlatId.value)
        }

        currentFlat = _currentFlatId.flatMapLatest { id ->
            repository.getFlat(id)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

        members = _currentFlatId.flatMapLatest { id ->
            repository.getMembers(id)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        expenses = _currentFlatId.flatMapLatest { id ->
            repository.getExpenses(id)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        shoppingItems = _currentFlatId.flatMapLatest { id ->
            repository.getShoppingItems(id)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        chatMessages = _currentFlatId.flatMapLatest { id ->
            repository.getChatMessages(id)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        meals = _currentFlatId.flatMapLatest { id ->
            repository.getMeals(id)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        chores = _currentFlatId.flatMapLatest { id ->
            repository.getChores(id)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        bills = _currentFlatId.flatMapLatest { id ->
            repository.getBills(id)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    // Current Logged In Member Object
    val activeMember: StateFlow<MemberEntity?> = combine(members, currentMemberId) { memList, activeId ->
        memList.find { it.id == activeId } ?: memList.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun setCurrentMember(memberId: String) {
        _currentMemberId.value = memberId
    }

    // Total Expenses
    val totalExpensesAmount: StateFlow<Double> = expenses.map { list ->
        list.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Calculate balances per member
    val memberBalances: StateFlow<List<MemberBalance>> = combine(members, expenses) { memList, expList ->
        if (memList.isEmpty()) return@combine emptyList()
        val equalShareRatio = 1.0 / memList.size
        val map = memList.associate { it.id to 0.0 }.toMutableMap()

        expList.forEach { exp ->
            if (!exp.isSettled) {
                // Paid by someone -> +exp.amount
                map[exp.paidById] = (map[exp.paidById] ?: 0.0) + exp.amount
                // Shared by everyone equally -> - (exp.amount / memberCount)
                val splitPerPerson = exp.amount * equalShareRatio
                memList.forEach { m ->
                    map[m.id] = (map[m.id] ?: 0.0) - splitPerPerson
                }
            }
        }

        memList.map { m ->
            MemberBalance(m, map[m.id] ?: 0.0)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Calculate Debt Settlements (Who owes whom)
    val settlements: StateFlow<List<DebtSettlement>> = memberBalances.map { balances ->
        val debtors = mutableListOf<Pair<String, Double>>() // (Name, AmountOwed positive)
        val creditors = mutableListOf<Pair<String, Double>>() // (Name, AmountToReceive positive)

        balances.forEach { mb ->
            if (mb.netBalance < -0.01) {
                debtors.add(mb.member.name to -mb.netBalance)
            } else if (mb.netBalance > 0.01) {
                creditors.add(mb.member.name to mb.netBalance)
            }
        }

        val result = mutableListOf<DebtSettlement>()
        var dIdx = 0
        var cIdx = 0

        val dList = debtors.toMutableList()
        val cList = creditors.toMutableList()

        while (dIdx < dList.size && cIdx < cList.size) {
            val debtor = dList[dIdx]
            val creditor = cList[cIdx]

            val transfer = minOf(debtor.second, creditor.second)
            if (transfer > 0.01) {
                result.add(DebtSettlement(debtor.first, creditor.first, transfer))
            }

            dList[dIdx] = debtor.copy(second = debtor.second - transfer)
            cList[cIdx] = creditor.copy(second = creditor.second - transfer)

            if (dList[dIdx].second <= 0.01) dIdx++
            if (cList[cIdx].second <= 0.01) cIdx++
        }

        result
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Actions: Login or Join Flat
    fun joinOrCreateFlat(flatName: String, flatCode: String, isNew: Boolean) {
        viewModelScope.launch {
            _loginErrorMessage.value = null
            if (flatName.isBlank() || flatCode.isBlank()) {
                _loginErrorMessage.value = "Please enter both Flat Name and Flat Code."
                return@launch
            }
            if (isNew) {
                val newFlat = repository.createFlat(flatName.trim(), flatCode.trim().uppercase())
                _currentFlatId.value = newFlat.id
                // Create admin member
                val adminMember = MemberEntity(
                    id = UUID.randomUUID().toString(),
                    flatId = newFlat.id,
                    name = "Admin Flatmate",
                    role = "Admin",
                    avatarColorHex = "#685D54",
                    avatarSymbol = "👑"
                )
                repository.insertMember(adminMember)
                _currentMemberId.value = adminMember.id
            } else {
                val existing = repository.findFlatByNameAndCode(flatName.trim(), flatCode.trim().uppercase())
                if (existing != null) {
                    _currentFlatId.value = existing.id
                } else {
                    _loginErrorMessage.value = "Flat not found! Check Name & Flat Code."
                }
            }
        }
    }

    fun signInUser(emailOrUser: String, pass: String, memberId: String?, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _loginErrorMessage.value = null
            if (memberId != null) {
                _currentMemberId.value = memberId
                onSuccess()
                return@launch
            }
            // Match against existing members by name/email
            val currentMembers = members.value
            val matched = currentMembers.find {
                it.name.equals(emailOrUser, ignoreCase = true) || it.name.startsWith(emailOrUser, ignoreCase = true)
            }
            if (matched != null) {
                _currentMemberId.value = matched.id
                onSuccess()
            } else if (currentMembers.isNotEmpty()) {
                // If no exact match, sign in as first member (or create match)
                _currentMemberId.value = currentMembers.first().id
                onSuccess()
            } else {
                _loginErrorMessage.value = "No account found. Please sign up."
            }
        }
    }

    fun signUpUser(
        name: String,
        email: String,
        phone: String,
        pass: String,
        flatName: String,
        flatCode: String,
        flatNo: String,
        isCreatingFlat: Boolean,
        avatarSymbol: String,
        role: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _loginErrorMessage.value = null
            if (isCreatingFlat) {
                val fullFlatName = if (flatNo.isNotBlank()) "${flatName.trim()} (${flatNo.trim()})" else flatName.trim()
                val codeToUse = if (flatCode.isNotBlank()) flatCode.trim().uppercase() else "FLAT-${(100..999).random()}"
                val newFlat = repository.createFlat(
                    if (fullFlatName.isBlank()) "Sunshine Flat" else fullFlatName,
                    codeToUse
                )
                _currentFlatId.value = newFlat.id
            } else {
                val existing = repository.findFlatByNameAndCode(flatName.trim(), flatCode.trim().uppercase())
                if (existing != null) {
                    _currentFlatId.value = existing.id
                } else {
                    val codeToUse = if (flatCode.isNotBlank()) flatCode.trim().uppercase() else "FLAT-101"
                    val newFlat = repository.createFlat(
                        if (flatName.isBlank()) "Shared Flat (${codeToUse})" else flatName.trim(),
                        codeToUse
                    )
                    _currentFlatId.value = newFlat.id
                }
            }

            // Create new member entity
            val newMember = MemberEntity(
                id = UUID.randomUUID().toString(),
                flatId = _currentFlatId.value,
                name = name,
                role = role,
                avatarColorHex = "#A39382",
                avatarSymbol = avatarSymbol,
                upiId = "$name@upi".lowercase().replace(" ", ""),
                phone = phone,
                email = email
            )
            repository.insertMember(newMember)
            _currentMemberId.value = newMember.id
            onSuccess()
        }
    }

    // Add Member
    fun addMember(name: String, role: String, phone: String, upiId: String, symbol: String, colorHex: String) {
        viewModelScope.launch {
            val newMember = MemberEntity(
                id = UUID.randomUUID().toString(),
                flatId = currentFlatId.value,
                name = name,
                role = role,
                avatarColorHex = colorHex,
                avatarSymbol = symbol,
                upiId = upiId,
                phone = phone
            )
            repository.insertMember(newMember)
        }
    }

    // Add Expense
    fun addExpense(title: String, amount: Double, category: String, notes: String) {
        viewModelScope.launch {
            val me = activeMember.value ?: return@launch
            val exp = ExpenseEntity(
                id = UUID.randomUUID().toString(),
                flatId = currentFlatId.value,
                title = title,
                amount = amount,
                category = category,
                paidById = me.id,
                paidByName = me.name,
                notes = notes,
                splitDetails = "Split equally among all members"
            )
            repository.insertExpense(exp)

            // Post system message to chat
            val sysMsg = ChatMessageEntity(
                id = UUID.randomUUID().toString(),
                flatId = currentFlatId.value,
                senderId = "system",
                senderName = "Expense Alert 💰",
                message = "${me.name} added expense: $title ($${String.format("%.2f", amount)})",
                isAnnouncement = true
            )
            repository.insertChatMessage(sysMsg)
        }
    }

    // Settle Expenses
    fun markAllExpensesSettled() {
        viewModelScope.launch {
            val currentExps = expenses.value
            currentExps.forEach { exp ->
                if (!exp.isSettled) {
                    repository.updateExpense(exp.copy(isSettled = true))
                }
            }
            val me = activeMember.value
            val sysMsg = ChatMessageEntity(
                id = UUID.randomUUID().toString(),
                flatId = currentFlatId.value,
                senderId = "system",
                senderName = "Settlement Alert 🤝",
                message = "${me?.name ?: "Someone"} marked all pending balances as SETTLED! 🎉",
                isAnnouncement = true
            )
            repository.insertChatMessage(sysMsg)
        }
    }

    // Shopping Items
    fun addShoppingItem(title: String, estimatedPrice: Double, category: String) {
        viewModelScope.launch {
            val me = activeMember.value ?: return@launch
            val item = ShoppingItemEntity(
                id = UUID.randomUUID().toString(),
                flatId = currentFlatId.value,
                title = title,
                estimatedPrice = estimatedPrice,
                requestedById = me.id,
                requestedByName = me.name,
                category = category
            )
            repository.insertShoppingItem(item)
        }
    }

    fun toggleShoppingBought(item: ShoppingItemEntity, convertToExpense: Boolean) {
        viewModelScope.launch {
            val me = activeMember.value ?: return@launch
            val updated = item.copy(
                isBought = !item.isBought,
                boughtById = if (!item.isBought) me.id else null
            )
            repository.updateShoppingItem(updated)

            if (!item.isBought && convertToExpense && item.estimatedPrice > 0) {
                // Add as expense
                addExpense(
                    title = "Purchased: ${item.title}",
                    amount = item.estimatedPrice,
                    category = "Groceries",
                    notes = "Bought from shopping list by ${me.name}"
                )
            }
        }
    }

    // Chat
    fun sendChatMessage(text: String, isAnnouncement: Boolean = false) {
        viewModelScope.launch {
            val me = activeMember.value ?: return@launch
            if (text.isNotBlank()) {
                val msg = ChatMessageEntity(
                    id = UUID.randomUUID().toString(),
                    flatId = currentFlatId.value,
                    senderId = me.id,
                    senderName = me.name,
                    message = text.trim(),
                    isAnnouncement = isAnnouncement
                )
                repository.insertChatMessage(msg)
            }
        }
    }

    fun togglePinChatMessage(message: ChatMessageEntity) {
        viewModelScope.launch {
            val updated = message.copy(isAnnouncement = !message.isAnnouncement)
            repository.updateChatMessage(updated)
        }
    }

    fun deleteChatMessage(messageId: String) {
        viewModelScope.launch {
            repository.deleteChatMessage(messageId)
        }
    }

    // Meal Options & Voting
    fun addMealOption(mealName: String, mealType: String, dayOfWeek: String) {
        viewModelScope.launch {
            val me = activeMember.value ?: return@launch
            val meal = MealOptionEntity(
                id = UUID.randomUUID().toString(),
                flatId = currentFlatId.value,
                mealName = mealName,
                mealType = mealType,
                dayOfWeek = dayOfWeek,
                proposedById = me.id,
                proposedByName = me.name,
                votesCount = 1,
                votedMemberIds = me.id
            )
            repository.insertMeal(meal)
        }
    }

    fun voteForMeal(meal: MealOptionEntity) {
        viewModelScope.launch {
            val me = activeMember.value ?: return@launch
            val votedSet = meal.votedMemberIds.split(",").filter { it.isNotBlank() }.toMutableSet()
            if (votedSet.contains(me.id)) {
                votedSet.remove(me.id)
            } else {
                votedSet.add(me.id)
            }
            val updated = meal.copy(
                votesCount = votedSet.size,
                votedMemberIds = votedSet.joinToString(",")
            )
            repository.updateMeal(updated)
        }
    }

    // Delete Helpers
    fun deleteExpense(id: String) { viewModelScope.launch { repository.deleteExpense(id) } }
    fun deleteShoppingItem(id: String) { viewModelScope.launch { repository.deleteShoppingItem(id) } }
    fun deleteMealOption(id: String) { viewModelScope.launch { repository.deleteMeal(id) } }
    fun deleteChore(id: String) { viewModelScope.launch { repository.deleteChore(id) } }
    fun deleteMember(id: String) { viewModelScope.launch { repository.deleteMember(id) } }
    fun deleteBill(id: String) { viewModelScope.launch { repository.deleteBill(id) } }

    // Chores & Karma
    fun addChore(title: String, assignedMemberId: String, assignedMemberName: String, frequency: String, points: Int) {
        viewModelScope.launch {
            val chore = ChoreEntity(
                id = UUID.randomUUID().toString(),
                flatId = currentFlatId.value,
                title = title,
                assignedMemberId = assignedMemberId,
                assignedMemberName = assignedMemberName,
                frequency = frequency,
                points = points
            )
            repository.insertChore(chore)
        }
    }

    fun toggleChoreCompletion(chore: ChoreEntity) {
        viewModelScope.launch {
            val newCompleted = !chore.isCompleted
            repository.updateChore(chore.copy(isCompleted = newCompleted))

            // Award karma points to assigned member if completed
            if (newCompleted) {
                val assignedMember = members.value.find { it.id == chore.assignedMemberId }
                if (assignedMember != null) {
                    val updatedMember = assignedMember.copy(karmaPoints = assignedMember.karmaPoints + chore.points)
                    repository.updateMember(updatedMember)

                    // Post to chat
                    val sysMsg = ChatMessageEntity(
                        id = UUID.randomUUID().toString(),
                        flatId = currentFlatId.value,
                        senderId = "system",
                        senderName = "Chore Hero ⭐️",
                        message = "${assignedMember.name} completed chore: '${chore.title}' and earned +${chore.points} Karma!",
                        isAnnouncement = true
                    )
                    repository.insertChatMessage(sysMsg)
                }
            }
        }
    }

    fun nudgeMemberForChore(chore: ChoreEntity) {
        viewModelScope.launch {
            val sysMsg = ChatMessageEntity(
                id = UUID.randomUUID().toString(),
                flatId = currentFlatId.value,
                senderId = "system",
                senderName = "Nudge Reminder ⏰",
                message = "Friendly reminder for @${chore.assignedMemberName}: '${chore.title}' is pending!",
                isAnnouncement = true
            )
            repository.insertChatMessage(sysMsg)
        }
    }

    // Bill Reminders
    fun addBillReminder(title: String, amount: Double, dueDateDaysFromNow: Int, category: String) {
        viewModelScope.launch {
            val bill = BillReminderEntity(
                id = UUID.randomUUID().toString(),
                flatId = currentFlatId.value,
                title = title,
                amount = amount,
                dueDateTimestamp = System.currentTimeMillis() + (dueDateDaysFromNow * 86400000L),
                category = category
            )
            repository.insertBill(bill)
        }
    }

    fun toggleBillPaid(bill: BillReminderEntity) {
        viewModelScope.launch {
            repository.updateBill(bill.copy(isPaid = !bill.isPaid))
        }
    }
}
