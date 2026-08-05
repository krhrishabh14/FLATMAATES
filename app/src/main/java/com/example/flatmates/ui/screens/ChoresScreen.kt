package com.example.flatmates.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flatmates.data.entity.ChoreEntity
import com.example.flatmates.data.entity.MemberEntity
import com.example.flatmates.ui.components.MemberAvatar

@Composable
fun ChoresScreen(
    chores: List<ChoreEntity>,
    members: List<MemberEntity>,
    activeMember: MemberEntity?,
    onAddChore: (String, String, String, String, Int) -> Unit,
    onToggleChore: (ChoreEntity) -> Unit,
    onNudge: (ChoreEntity) -> Unit,
    onDeleteChore: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf("All") } // "All", "Pending", "Completed", "Mine"

    // Leaderboard sorted by Karma
    val sortedMembers = members.sortedByDescending { it.karmaPoints }

    val filteredChores = chores.filter { chore ->
        when (selectedFilter) {
            "Pending" -> !chore.isCompleted
            "Completed" -> chore.isCompleted
            "Mine" -> chore.assignedMemberId == activeMember?.id
            else -> true
        }
    }

    val completedCount = chores.count { it.isCompleted }
    val pendingCount = chores.count { !it.isCompleted }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier.testTag("add_chore_fab"),
                containerColor = Color(0xFFEC4899),
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Chore")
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
            // Karma Points Leaderboard Hero Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("🏆 Flat Karma Leaderboard", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Text("Earn karma points by completing your assigned household chores!", fontSize = 12.sp, color = Color.Gray)

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            sortedMembers.take(4).forEachIndexed { idx, m ->
                                val rankSymbol = when(idx) {
                                    0 -> "🥇"
                                    1 -> "🥈"
                                    2 -> "🥉"
                                    else -> "⭐"
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box {
                                        MemberAvatar(symbol = m.avatarSymbol, colorHex = m.avatarColorHex, sizeDp = 44)
                                        Text(rankSymbol, fontSize = 12.sp, modifier = Modifier.align(Alignment.TopEnd))
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(m.name.split(" ").first(), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("${m.karmaPoints} pts", fontSize = 11.sp, color = Color(0xFFEC4899), fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }

            // Summary Stats Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFDF2F8))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Pending", fontSize = 11.sp, color = Color.Gray)
                            Text("$pendingCount Tasks", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFFDB2777))
                        }
                    }
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Completed", fontSize = 11.sp, color = Color.Gray)
                            Text("$completedCount Tasks", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF059669))
                        }
                    }
                }
            }

            // Filter Chips
            item {
                Column {
                    Text("Household Chores Matrix", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("All", "Pending", "Completed", "Mine").forEach { filter ->
                            FilterChip(
                                selected = selectedFilter == filter,
                                onClick = { selectedFilter = filter },
                                label = { Text(filter, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                            )
                        }
                    }
                }
            }

            if (filteredChores.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.CleaningServices, contentDescription = null, modifier = Modifier.size(44.dp), tint = Color.Gray)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No chores match '$selectedFilter' filter.", color = Color.Gray, fontSize = 13.sp)
                        }
                    }
                }
            } else {
                items(filteredChores, key = { it.id }) { chore ->
                    ChoreItemCard(
                        chore = chore,
                        onToggle = { onToggleChore(chore) },
                        onNudge = { onNudge(chore) },
                        onDelete = { onDeleteChore(chore.id) }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var selectedAssignee by remember { mutableStateOf(members.firstOrNull()) }
        var frequency by remember { mutableStateOf("Weekly") }
        var ptsText by remember { mutableStateOf("15") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Assign New Household Chore", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Chore Title (e.g. Bathroom Scrub)") },
                        modifier = Modifier.fillMaxWidth().testTag("chore_title_input")
                    )

                    Text("Assign To:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        members.forEach { m ->
                            FilterChip(
                                selected = selectedAssignee?.id == m.id,
                                onClick = { selectedAssignee = m },
                                label = { Text(m.name.split(" ").first(), fontSize = 11.sp) }
                            )
                        }
                    }

                    Text("Frequency:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Daily", "Weekly", "Bi-weekly").forEach { freq ->
                            FilterChip(
                                selected = frequency == freq,
                                onClick = { frequency = freq },
                                label = { Text(freq, fontSize = 11.sp) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = ptsText,
                        onValueChange = { ptsText = it },
                        label = { Text("Karma Points Reward") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val assignee = selectedAssignee ?: members.firstOrNull() ?: return@Button
                        val pts = ptsText.toIntOrNull() ?: 15
                        if (title.isNotBlank()) {
                            onAddChore(title.trim(), assignee.id, assignee.name, frequency, pts)
                            showAddDialog = false
                        }
                    },
                    modifier = Modifier.testTag("save_chore_btn")
                ) {
                    Text("Assign Chore")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun ChoreItemCard(
    chore: ChoreEntity,
    onToggle: () -> Unit,
    onNudge: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (chore.isCompleted) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = chore.isCompleted,
                onCheckedChange = { onToggle() }
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = chore.title,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (chore.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                )
                Text(
                    text = "Assigned to ${chore.assignedMemberName} • ${chore.frequency}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFEC4899).copy(alpha = 0.15f)
            ) {
                Text("+${chore.points} pts", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), color = Color(0xFFEC4899), fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }

            if (!chore.isCompleted) {
                IconButton(onClick = onNudge) {
                    Icon(Icons.Default.NotificationsActive, contentDescription = "Nudge", tint = Color(0xFFEC4899))
                }
            }

            IconButton(onClick = onDelete) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = Color.Gray, modifier = Modifier.size(20.dp))
            }
        }
    }
}
