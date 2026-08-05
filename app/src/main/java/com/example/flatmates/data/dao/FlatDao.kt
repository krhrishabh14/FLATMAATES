package com.example.flatmates.data.dao

import androidx.room.*
import com.example.flatmates.data.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FlatDao {
    // Flat
    @Query("SELECT * FROM flats WHERE id = :flatId LIMIT 1")
    fun getFlatById(flatId: String): Flow<FlatEntity?>

    @Query("SELECT * FROM flats WHERE name = :name AND code = :code LIMIT 1")
    suspend fun findFlatByNameAndCode(name: String, code: String): FlatEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFlat(flat: FlatEntity)

    // Members
    @Query("SELECT * FROM members WHERE flatId = :flatId")
    fun getMembersForFlat(flatId: String): Flow<List<MemberEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: MemberEntity)

    @Update
    suspend fun updateMember(member: MemberEntity)

    @Query("DELETE FROM members WHERE id = :memberId")
    suspend fun deleteMember(memberId: String)

    // Expenses
    @Query("SELECT * FROM expenses WHERE flatId = :flatId ORDER BY dateTimestamp DESC")
    fun getExpensesForFlat(flatId: String): Flow<List<ExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity)

    @Update
    suspend fun updateExpense(expense: ExpenseEntity)

    @Query("DELETE FROM expenses WHERE id = :expenseId")
    suspend fun deleteExpense(expenseId: String)

    // Shopping
    @Query("SELECT * FROM shopping_items WHERE flatId = :flatId")
    fun getShoppingItemsForFlat(flatId: String): Flow<List<ShoppingItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShoppingItem(item: ShoppingItemEntity)

    @Update
    suspend fun updateShoppingItem(item: ShoppingItemEntity)

    @Query("DELETE FROM shopping_items WHERE id = :itemId")
    suspend fun deleteShoppingItem(itemId: String)

    // Chat
    @Query("SELECT * FROM chat_messages WHERE flatId = :flatId ORDER BY timestamp ASC")
    fun getChatMessagesForFlat(flatId: String): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessageEntity)

    @Update
    suspend fun updateChatMessage(message: ChatMessageEntity)

    @Query("DELETE FROM chat_messages WHERE id = :messageId")
    suspend fun deleteChatMessage(messageId: String)

    // Meals
    @Query("SELECT * FROM meal_options WHERE flatId = :flatId")
    fun getMealsForFlat(flatId: String): Flow<List<MealOptionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealOption(meal: MealOptionEntity)

    @Update
    suspend fun updateMealOption(meal: MealOptionEntity)

    @Query("DELETE FROM meal_options WHERE id = :mealId")
    suspend fun deleteMealOption(mealId: String)

    // Chores
    @Query("SELECT * FROM chores WHERE flatId = :flatId")
    fun getChoresForFlat(flatId: String): Flow<List<ChoreEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChore(chore: ChoreEntity)

    @Update
    suspend fun updateChore(chore: ChoreEntity)

    @Query("DELETE FROM chores WHERE id = :choreId")
    suspend fun deleteChore(choreId: String)

    // Bill Reminders
    @Query("SELECT * FROM bill_reminders WHERE flatId = :flatId ORDER BY dueDateTimestamp ASC")
    fun getBillsForFlat(flatId: String): Flow<List<BillReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBillReminder(bill: BillReminderEntity)

    @Update
    suspend fun updateBillReminder(bill: BillReminderEntity)

    @Query("DELETE FROM bill_reminders WHERE id = :billId")
    suspend fun deleteBillReminder(billId: String)
}
