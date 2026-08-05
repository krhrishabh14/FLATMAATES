package com.example.flatmates.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "flats")
data class FlatEntity(
    @PrimaryKey val id: String,
    val name: String,
    val code: String,
    val createdDate: Long = System.currentTimeMillis()
)

@Entity(tableName = "members")
data class MemberEntity(
    @PrimaryKey val id: String,
    val flatId: String,
    val name: String,
    val role: String = "Flatmate", // "Admin" or "Flatmate"
    val avatarColorHex: String = "#38BDF8",
    val avatarSymbol: String = "👤",
    val upiId: String = "",
    val phone: String = "",
    val karmaPoints: Int = 0,
    val email: String = ""
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val flatId: String,
    val title: String,
    val amount: Double,
    val category: String, // Rent, Electricity, Water, WiFi, Furniture, Groceries, Other
    val paidById: String,
    val paidByName: String,
    val dateTimestamp: Long = System.currentTimeMillis(),
    val isSettled: Boolean = false,
    val notes: String = "",
    val splitDetails: String = "" // Summary of who owes how much e.g. "Split equally between 4 members"
)

@Entity(tableName = "shopping_items")
data class ShoppingItemEntity(
    @PrimaryKey val id: String,
    val flatId: String,
    val title: String,
    val estimatedPrice: Double,
    val requestedById: String,
    val requestedByName: String,
    val boughtById: String? = null,
    val isBought: Boolean = false,
    val category: String = "Household" // Household, Kitchen, Snacks, Toiletries
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey val id: String,
    val flatId: String,
    val senderId: String,
    val senderName: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isAnnouncement: Boolean = false
)

@Entity(tableName = "meal_options")
data class MealOptionEntity(
    @PrimaryKey val id: String,
    val flatId: String,
    val mealName: String,
    val mealType: String, // Breakfast, Lunch, Dinner
    val dayOfWeek: String, // Mon, Tue, Wed, Thu, Fri, Sat, Sun
    val proposedById: String,
    val proposedByName: String,
    val votesCount: Int = 1,
    val votedMemberIds: String = "", // Comma-separated member IDs
    val status: String = "PROPOSED" // PROPOSED, ACCEPTED
)

@Entity(tableName = "chores")
data class ChoreEntity(
    @PrimaryKey val id: String,
    val flatId: String,
    val title: String,
    val assignedMemberId: String,
    val assignedMemberName: String,
    val frequency: String = "Weekly", // Daily, Weekly, Monthly
    val dueDate: Long = System.currentTimeMillis(),
    val isCompleted: Boolean = false,
    val points: Int = 10
)

@Entity(tableName = "bill_reminders")
data class BillReminderEntity(
    @PrimaryKey val id: String,
    val flatId: String,
    val title: String,
    val amount: Double,
    val dueDateTimestamp: Long,
    val category: String, // Rent, WiFi, Water, Electricity, Furniture
    val isPaid: Boolean = false,
    val recurringFrequency: String = "Monthly"
)
