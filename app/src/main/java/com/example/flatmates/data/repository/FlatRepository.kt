package com.example.flatmates.data.repository

import com.example.flatmates.data.dao.FlatDao
import com.example.flatmates.data.entity.*
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class FlatRepository(private val dao: FlatDao) {

    fun getFlat(flatId: String): Flow<FlatEntity?> = dao.getFlatById(flatId)

    suspend fun findFlatByNameAndCode(name: String, code: String): FlatEntity? {
        return dao.findFlatByNameAndCode(name, code)
    }

    suspend fun createFlat(name: String, code: String): FlatEntity {
        val flatId = UUID.randomUUID().toString()
        val newFlat = FlatEntity(id = flatId, name = name, code = code)
        dao.insertFlat(newFlat)
        return newFlat
    }

    // Members
    fun getMembers(flatId: String): Flow<List<MemberEntity>> = dao.getMembersForFlat(flatId)
    suspend fun insertMember(member: MemberEntity) = dao.insertMember(member)
    suspend fun updateMember(member: MemberEntity) = dao.updateMember(member)
    suspend fun deleteMember(memberId: String) = dao.deleteMember(memberId)

    // Expenses
    fun getExpenses(flatId: String): Flow<List<ExpenseEntity>> = dao.getExpensesForFlat(flatId)
    suspend fun insertExpense(expense: ExpenseEntity) = dao.insertExpense(expense)
    suspend fun updateExpense(expense: ExpenseEntity) = dao.updateExpense(expense)
    suspend fun deleteExpense(expenseId: String) = dao.deleteExpense(expenseId)

    // Shopping
    fun getShoppingItems(flatId: String): Flow<List<ShoppingItemEntity>> = dao.getShoppingItemsForFlat(flatId)
    suspend fun insertShoppingItem(item: ShoppingItemEntity) = dao.insertShoppingItem(item)
    suspend fun updateShoppingItem(item: ShoppingItemEntity) = dao.updateShoppingItem(item)
    suspend fun deleteShoppingItem(itemId: String) = dao.deleteShoppingItem(itemId)

    // Chat
    fun getChatMessages(flatId: String): Flow<List<ChatMessageEntity>> = dao.getChatMessagesForFlat(flatId)
    suspend fun insertChatMessage(message: ChatMessageEntity) = dao.insertChatMessage(message)
    suspend fun updateChatMessage(message: ChatMessageEntity) = dao.updateChatMessage(message)
    suspend fun deleteChatMessage(messageId: String) = dao.deleteChatMessage(messageId)

    // Meals
    fun getMeals(flatId: String): Flow<List<MealOptionEntity>> = dao.getMealsForFlat(flatId)
    suspend fun insertMeal(meal: MealOptionEntity) = dao.insertMealOption(meal)
    suspend fun updateMeal(meal: MealOptionEntity) = dao.updateMealOption(meal)
    suspend fun deleteMeal(mealId: String) = dao.deleteMealOption(mealId)

    // Chores
    fun getChores(flatId: String): Flow<List<ChoreEntity>> = dao.getChoresForFlat(flatId)
    suspend fun insertChore(chore: ChoreEntity) = dao.insertChore(chore)
    suspend fun updateChore(chore: ChoreEntity) = dao.updateChore(chore)
    suspend fun deleteChore(choreId: String) = dao.deleteChore(choreId)

    // Bill Reminders
    fun getBills(flatId: String): Flow<List<BillReminderEntity>> = dao.getBillsForFlat(flatId)
    suspend fun insertBill(bill: BillReminderEntity) = dao.insertBillReminder(bill)
    suspend fun updateBill(bill: BillReminderEntity) = dao.updateBillReminder(bill)
    suspend fun deleteBill(billId: String) = dao.deleteBillReminder(billId)

    suspend fun seedSampleDataIfEmpty(flatId: String) {
        // Seed default flat, members, expenses, chores, etc.
        val defaultFlat = FlatEntity(
            id = flatId,
            name = "Sunshine Haven",
            code = "FLAT402"
        )
        dao.insertFlat(defaultFlat)

        val m1 = MemberEntity("m1", flatId, "Alex Rivera", "Admin", "#38BDF8", "👨‍💻", "alex@upi", "+1 555-0192", 120)
        val m2 = MemberEntity("m2", flatId, "Sam Chen", "Flatmate", "#F43F5E", "👩‍🎨", "sam@upi", "+1 555-0143", 95)
        val m3 = MemberEntity("m3", flatId, "Jordan Lee", "Flatmate", "#10B981", "👨‍🍳", "jordan@upi", "+1 555-0188", 150)
        val m4 = MemberEntity("m4", flatId, "Taylor Swift", "Flatmate", "#F59E0B", "🎧", "taylor@upi", "+1 555-0111", 80)

        dao.insertMember(m1)
        dao.insertMember(m2)
        dao.insertMember(m3)
        dao.insertMember(m4)

        // Expenses (Current and Previous Months)
        val oneDay = 86400000L * 30L
        dao.insertExpense(ExpenseEntity("e1", flatId, "Monthly House Rent", 1600.0, "Rent", "m1", "Alex Rivera", System.currentTimeMillis() - 86400000L * 5, false, "Paid to Landlord Mr. Davis", "Split equally ($400/each)"))
        dao.insertExpense(ExpenseEntity("e2", flatId, "Electricity Bill", 180.0, "Electricity", "m2", "Sam Chen", System.currentTimeMillis() - 86400000L * 3, false, "AC usage high this month", "Split equally ($45/each)"))
        dao.insertExpense(ExpenseEntity("e3", flatId, "High-Speed WiFi Internet", 60.0, "WiFi", "m3", "Jordan Lee", System.currentTimeMillis() - 86400000L * 2, true, "1Gbps fiber plan", "Split equally ($15/each)"))
        dao.insertExpense(ExpenseEntity("e4", flatId, "Living Room Sofa Rent", 75.0, "Furniture", "m4", "Taylor Swift", System.currentTimeMillis() - 86400000L * 1, false, "Monthly furniture subscription", "Split equally ($18.75/each)"))
        dao.insertExpense(ExpenseEntity("e5", flatId, "Weekly Grocery & Spices", 120.0, "Groceries", "m3", "Jordan Lee", System.currentTimeMillis(), false, "Organic veggies & pantry staples", "Split equally ($30/each)"))

        // Historical Month -1
        dao.insertExpense(ExpenseEntity("e_h1_1", flatId, "Rent (Last Month)", 1600.0, "Rent", "m1", "Alex Rivera", System.currentTimeMillis() - oneDay * 1, true, "Settled rent", "Split equally"))
        dao.insertExpense(ExpenseEntity("e_h1_2", flatId, "Water & Gas", 95.0, "Water", "m2", "Sam Chen", System.currentTimeMillis() - oneDay * 1 - 86400000L * 2, true, "Utilities", "Split equally"))
        dao.insertExpense(ExpenseEntity("e_h1_3", flatId, "Groceries & Pantry", 215.0, "Groceries", "m3", "Jordan Lee", System.currentTimeMillis() - oneDay * 1 - 86400000L * 4, true, "Supermarket haul", "Split equally"))

        // Historical Month -2
        dao.insertExpense(ExpenseEntity("e_h2_1", flatId, "Rent (2 Months Ago)", 1600.0, "Rent", "m1", "Alex Rivera", System.currentTimeMillis() - oneDay * 2, true, "Settled rent", "Split equally"))
        dao.insertExpense(ExpenseEntity("e_h2_2", flatId, "Electricity & AirCon", 210.0, "Electricity", "m4", "Taylor Swift", System.currentTimeMillis() - oneDay * 2 - 86400000L * 3, true, "Summer power bill", "Split equally"))

        // Historical Month -3
        dao.insertExpense(ExpenseEntity("e_h3_1", flatId, "Rent (3 Months Ago)", 1600.0, "Rent", "m1", "Alex Rivera", System.currentTimeMillis() - oneDay * 3, true, "Settled rent", "Split equally"))
        dao.insertExpense(ExpenseEntity("e_h3_2", flatId, "WiFi & Streaming Subscriptions", 85.0, "WiFi", "m3", "Jordan Lee", System.currentTimeMillis() - oneDay * 3 - 86400000L * 5, true, "Monthly broadband", "Split equally"))

        // Shopping Items
        dao.insertShoppingItem(ShoppingItemEntity("s1", flatId, "Dishwasher Detergent & Pods", 18.50, "m2", "Sam Chen", category = "Kitchen"))
        dao.insertShoppingItem(ShoppingItemEntity("s2", flatId, "Paper Towels & Trash Bags", 14.00, "m1", "Alex Rivera", category = "Household"))
        dao.insertShoppingItem(ShoppingItemEntity("s3", flatId, "Olive Oil & Garlic Powder", 12.00, "m3", "Jordan Lee", category = "Kitchen"))
        dao.insertShoppingItem(ShoppingItemEntity("s4", flatId, "Hand Soap Refills", 8.50, "m4", "Taylor Swift", boughtById = "m4", isBought = true, category = "Toiletries"))

        // Chat
        dao.insertChatMessage(ChatMessageEntity("c1", flatId, "m1", "Alex Rivera", "Hey everyone! Don't forget rent is due in 3 days.", System.currentTimeMillis() - 3600000L * 5, isAnnouncement = true))
        dao.insertChatMessage(ChatMessageEntity("c2", flatId, "m3", "Jordan Lee", "I'm cooking Italian pasta tonight! Check the Food tab to vote on sauces.", System.currentTimeMillis() - 3600000L * 3))
        dao.insertChatMessage(ChatMessageEntity("c3", flatId, "m2", "Sam Chen", "Awesome! I voted for Creamy Garlic Alfredo 🍝", System.currentTimeMillis() - 3600000L * 2))
        dao.insertChatMessage(ChatMessageEntity("c4", flatId, "m4", "Taylor Swift", "Landlord confirmed maintenance check tomorrow at 10 AM.", System.currentTimeMillis() - 3600000L * 1, isAnnouncement = true))

        // Meal Options
        dao.insertMealOption(MealOptionEntity("mo1", flatId, "Creamy Garlic Alfredo Pasta", "Dinner", "Mon", "m3", "Jordan Lee", 3, "m1,m2,m4", "ACCEPTED"))
        dao.insertMealOption(MealOptionEntity("mo2", flatId, "Taco Tuesday Feast", "Dinner", "Tue", "m2", "Sam Chen", 4, "m1,m2,m3,m4", "ACCEPTED"))
        dao.insertMealOption(MealOptionEntity("mo3", flatId, "Thai Green Curry & Jasmine Rice", "Dinner", "Wed", "m1", "Alex Rivera", 2, "m1,m3", "PROPOSED"))
        dao.insertMealOption(MealOptionEntity("mo4", flatId, "Avocado Toast & Eggs", "Breakfast", "Thu", "m4", "Taylor Swift", 3, "m2,m3,m4", "PROPOSED"))

        // Chores
        dao.insertChore(ChoreEntity("ch1", flatId, "Kitchen Counter & Sink Deep Clean", "m1", "Alex Rivera", "Weekly", System.currentTimeMillis() + 86400000L * 2, false, 25))
        dao.insertChore(ChoreEntity("ch2", flatId, "Take Out Recycling & Trash Bins", "m2", "Sam Chen", "Daily", System.currentTimeMillis(), true, 10))
        dao.insertChore(ChoreEntity("ch3", flatId, "Vacuum Living Room & Mop Floor", "m3", "Jordan Lee", "Weekly", System.currentTimeMillis() + 86400000L * 3, false, 20))
        dao.insertChore(ChoreEntity("ch4", flatId, "Bathroom Scrub & Mirror Polish", "m4", "Taylor Swift", "Weekly", System.currentTimeMillis() - 86400000L * 1, false, 30))

        // Bill Reminders
        dao.insertBillReminder(BillReminderEntity("b1", flatId, "House Rent Payment", 1600.0, System.currentTimeMillis() + 86400000L * 3, "Rent", false))
        dao.insertBillReminder(BillReminderEntity("b2", flatId, "Monthly Electricity Bill", 180.0, System.currentTimeMillis() + 86400000L * 5, "Electricity", false))
        dao.insertBillReminder(BillReminderEntity("b3", flatId, "High-Speed Fiber WiFi", 60.0, System.currentTimeMillis() + 86400000L * 10, "WiFi", false))
        dao.insertBillReminder(BillReminderEntity("b4", flatId, "Water Utility Bill", 45.0, System.currentTimeMillis() + 86400000L * 12, "Water", false))
    }
}
