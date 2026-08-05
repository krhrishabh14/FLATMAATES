package com.example.flatmates.ui.screens

import androidx.compose.animation.*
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
import com.example.flatmates.data.entity.MealOptionEntity
import com.example.flatmates.data.entity.MemberEntity
import com.example.flatmates.ui.components.MemberAvatar

@Composable
fun FoodScreen(
    meals: List<MealOptionEntity>,
    members: List<MemberEntity>,
    activeMember: MemberEntity?,
    onProposeMeal: (String, String, String) -> Unit,
    onVoteMeal: (MealOptionEntity) -> Unit,
    onDeleteMeal: (String) -> Unit
) {
    var showProposeDialog by remember { mutableStateOf(false) }
    var selectedDayFilter by remember { mutableStateOf("Wed") }
    val daysOfWeek = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    // Headcount for tonight's dinner
    var eatingInMembers by remember { mutableStateOf(setOf("m1", "m2", "m3")) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showProposeDialog = true },
                modifier = Modifier.testTag("propose_meal_fab"),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Restaurant, contentDescription = "Propose Meal")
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
            // Headcount Banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    "Tonight's Dinner Headcount 🍽️",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    "${eatingInMembers.size} of ${members.size} flatmates eating in tonight",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                            }

                            val isActiveIn = eatingInMembers.contains(activeMember?.id ?: "")
                            Button(
                                onClick = {
                                    val actId = activeMember?.id ?: return@Button
                                    eatingInMembers = if (isActiveIn) {
                                        eatingInMembers - actId
                                    } else {
                                        eatingInMembers + actId
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isActiveIn) MaterialTheme.colorScheme.primary else Color.Gray
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(if (isActiveIn) "Eating In ✅" else "Eating Out ❌", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            members.forEach { m ->
                                val isEating = eatingInMembers.contains(m.id)
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isEating) MaterialTheme.colorScheme.surface else Color.Transparent,
                                    border = if (!isEating) androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray) else null
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(m.avatarSymbol, fontSize = 13.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            m.name.split(" ").first(),
                                            fontSize = 12.sp,
                                            fontWeight = if (isEating) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isEating) MaterialTheme.colorScheme.onSurface else Color.Gray
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Day Selector Tabs
            item {
                Column {
                    Text("Weekly Meal Planner", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(daysOfWeek) { day ->
                            val countForDay = meals.count { it.dayOfWeek.equals(day, ignoreCase = true) }
                            FilterChip(
                                selected = selectedDayFilter == day,
                                onClick = { selectedDayFilter = day },
                                label = {
                                    Text(
                                        if (countForDay > 0) "$day ($countForDay)" else day,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                }
            }

            // Filtered Meals for Selected Day
            val dayMeals = meals.filter { it.dayOfWeek.equals(selectedDayFilter, ignoreCase = true) }
            val topVoteCount = dayMeals.maxOfOrNull { it.votesCount } ?: 0

            if (dayMeals.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.SoupKitchen, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No meal proposals for $selectedDayFilter yet.", color = Color.Gray, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { showProposeDialog = true },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Propose Meal for $selectedDayFilter")
                            }
                        }
                    }
                }
            } else {
                items(dayMeals, key = { it.id }) { meal ->
                    val isTopVoted = topVoteCount > 0 && meal.votesCount == topVoteCount

                    MealOptionCard(
                        meal = meal,
                        members = members,
                        activeMemberId = activeMember?.id ?: "",
                        isTopVoted = isTopVoted,
                        onVote = { onVoteMeal(meal) },
                        onDelete = { onDeleteMeal(meal.id) }
                    )
                }
            }
        }
    }

    if (showProposeDialog) {
        var mealName by remember { mutableStateOf("") }
        var mealType by remember { mutableStateOf("Dinner") }
        var selectedDay by remember { mutableStateOf(selectedDayFilter) }

        val presetSuggestions = listOf(
            "🍝 Spaghetti Bolognese",
            "🌮 Taco Tuesday",
            "🍛 Chicken Curry",
            "🍕 Homemade Pizza",
            "🥗 Caesar Salad",
            "🍔 Gourmet Burgers",
            "🍲 Creamy Ramen"
        )

        AlertDialog(
            onDismissRequest = { showProposeDialog = false },
            title = { Text("Propose Meal for Flatmates", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Select Day:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(daysOfWeek) { d ->
                            FilterChip(
                                selected = selectedDay == d,
                                onClick = { selectedDay = d },
                                label = { Text(d, fontSize = 11.sp) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = mealName,
                        onValueChange = { mealName = it },
                        label = { Text("Meal / Dish Name") },
                        placeholder = { Text("e.g. Thai Green Curry") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("meal_name_input"),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Text("Popular Suggestions:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(presetSuggestions) { suggestion ->
                            SuggestionChip(
                                onClick = { mealName = suggestion },
                                label = { Text(suggestion, fontSize = 11.sp) }
                            )
                        }
                    }

                    Text("Meal Type:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Breakfast", "Lunch", "Dinner").forEach { type ->
                            FilterChip(
                                selected = mealType == type,
                                onClick = { mealType = type },
                                label = { Text(type, fontSize = 12.sp) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (mealName.isNotBlank()) {
                            onProposeMeal(mealName.trim(), mealType, selectedDay)
                            showProposeDialog = false
                        }
                    },
                    modifier = Modifier.testTag("save_meal_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Submit Proposal")
                }
            },
            dismissButton = {
                TextButton(onClick = { showProposeDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun MealOptionCard(
    meal: MealOptionEntity,
    members: List<MemberEntity>,
    activeMemberId: String,
    isTopVoted: Boolean,
    onVote: () -> Unit,
    onDelete: () -> Unit
) {
    val voterIds = remember(meal.votedMemberIds) {
        meal.votedMemberIds.split(",").filter { it.isNotBlank() }
    }
    val hasVoted = voterIds.contains(activeMemberId)
    val votingMembers = remember(voterIds, members) {
        members.filter { voterIds.contains(it.id) }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isTopVoted) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            meal.mealName,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (isTopVoted) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text("TOP CHOICE 🏆", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                meal.mealType,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Proposed by ${meal.proposedByName}",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }

                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete Meal", tint = Color.Gray, modifier = Modifier.size(20.dp))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Divider(color = MaterialTheme.colorScheme.surfaceVariant)

            Spacer(modifier = Modifier.height(10.dp))

            // Voters Row + Vote Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatars of people who voted
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Voted: ", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                    if (votingMembers.isEmpty()) {
                        Text("No votes yet", fontSize = 12.sp, color = Color.Gray)
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy((-4).dp)) {
                            votingMembers.take(4).forEach { voter ->
                                MemberAvatar(
                                    symbol = voter.avatarSymbol,
                                    colorHex = voter.avatarColorHex,
                                    sizeDp = 24
                                )
                            }
                        }
                        if (votingMembers.size > 4) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("+${votingMembers.size - 4}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Button(
                    onClick = onVote,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (hasVoted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (hasVoted) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        if (hasVoted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Vote",
                        modifier = Modifier.size(16.dp),
                        tint = if (hasVoted) Color.White else MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("${meal.votesCount} ${if (meal.votesCount == 1) "Vote" else "Votes"}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
