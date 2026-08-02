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
    var selectedDayFilter by remember { mutableStateOf("Mon") }
    val daysOfWeek = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

    // Eating in headcount simulation
    var eatingInMembers by remember { mutableStateOf(setOf("m1", "m2", "m3")) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showProposeDialog = true },
                modifier = Modifier.testTag("propose_meal_fab"),
                containerColor = Color(0xFFF59E0B),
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
            // Eating-in Headcount Card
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
                                Text("Tonight's Dinner Headcount 🍽️", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${eatingInMembers.size} flatmates eating in tonight", style = MaterialTheme.typography.bodySmall)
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
                                    containerColor = if (isActiveIn) Color(0xFF10B981) else Color.Gray
                                )
                            ) {
                                Text(if (isActiveIn) "Eating In ✅" else "Eating Out ❌", fontSize = 12.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            members.forEach { m ->
                                val isEating = eatingInMembers.contains(m.id)
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isEating) Color(0xFFD1FAE5) else Color(0xFFF1F5F9)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(m.avatarSymbol, fontSize = 12.sp)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(m.name.split(" ").first(), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Day Selector
            item {
                Text("Weekly Cooking Planner", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(daysOfWeek) { day ->
                        FilterChip(
                            selected = selectedDayFilter == day,
                            onClick = { selectedDayFilter = day },
                            label = { Text(day, fontWeight = FontWeight.Bold) }
                        )
                    }
                }
            }

            // Meals List for Day
            val dayMeals = meals.filter { it.dayOfWeek.equals(selectedDayFilter, ignoreCase = true) }

            if (dayMeals.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.SoupKitchen, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.Gray)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No meal proposals for $selectedDayFilter.", color = Color.Gray)
                            TextButton(onClick = { showProposeDialog = true }) {
                                Text("+ Propose a Dish")
                            }
                        }
                    }
                }
            } else {
                items(dayMeals, key = { it.id }) { meal ->
                    MealOptionCard(
                        meal = meal,
                        activeMemberId = activeMember?.id ?: "",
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
        var day by remember { mutableStateOf(selectedDayFilter) }

        AlertDialog(
            onDismissRequest = { showProposeDialog = false },
            title = { Text("Propose Meal / Recipe", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = mealName,
                        onValueChange = { mealName = it },
                        label = { Text("Meal Name (e.g. Tacos, Curry)") },
                        modifier = Modifier.fillMaxWidth().testTag("meal_name_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Breakfast", "Lunch", "Dinner").forEach { type ->
                            FilterChip(
                                selected = mealType == type,
                                onClick = { mealType = type },
                                label = { Text(type, fontSize = 11.sp) }
                            )
                        }
                    }
                    Text("Day: $day", fontSize = 12.sp, color = Color.Gray)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (mealName.isNotBlank()) {
                            onProposeMeal(mealName.trim(), mealType, day)
                            showProposeDialog = false
                        }
                    },
                    modifier = Modifier.testTag("save_meal_btn")
                ) {
                    Text("Propose")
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
    activeMemberId: String,
    onVote: () -> Unit,
    onDelete: () -> Unit
) {
    val hasVoted = meal.votedMemberIds.split(",").contains(activeMemberId)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (meal.status == "ACCEPTED") Color(0xFFFEF3C7) else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(meal.mealName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.width(8.dp))
                        if (meal.status == "ACCEPTED") {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFD97706)
                            ) {
                                Text("WINNER 🏆", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Text("Proposed by ${meal.proposedByName} • ${meal.mealType}", fontSize = 12.sp, color = Color.Gray)
                }

                Button(
                    onClick = onVote,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (hasVoted) Color(0xFF10B981) else MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(if (hasVoted) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = "Vote", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${meal.votesCount} Votes", fontSize = 13.sp)
                }
            }
        }
    }
}
