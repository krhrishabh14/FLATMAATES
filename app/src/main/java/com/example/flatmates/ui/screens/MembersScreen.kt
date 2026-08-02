package com.example.flatmates.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flatmates.data.entity.FlatEntity
import com.example.flatmates.data.entity.MemberEntity
import com.example.flatmates.ui.components.MemberAvatar

@Composable
fun MembersScreen(
    flat: FlatEntity?,
    members: List<MemberEntity>,
    activeMemberId: String,
    onSelectActiveMember: (String) -> Unit,
    onAddMember: (String, String, String, String, String, String) -> Unit,
    onDeleteMember: (String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier.testTag("add_member_fab"),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.PersonAdd, contentDescription = "Add Member")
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
            // Flat Join Code Card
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
                                Text(flat?.name ?: "Flatmaates Home", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text("Share code to let flatmates join", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Text(
                                    text = flat?.code ?: "FLAT402",
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text("Switch Active Profile View", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            items(members, key = { it.id }) { member ->
                val isActive = member.id == activeMemberId
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectActiveMember(member.id) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
                    ),
                    border = if (isActive) androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MemberAvatar(symbol = member.avatarSymbol, colorHex = member.avatarColorHex, sizeDp = 48)

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(member.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.width(6.dp))
                                if (member.role == "Admin") {
                                    Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFF59E0B)) {
                                        Text("ADMIN", modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            if (member.upiId.isNotBlank()) {
                                Text("UPI: ${member.upiId}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                            }
                            if (member.phone.isNotBlank()) {
                                Text("Phone: ${member.phone}", fontSize = 11.sp, color = Color.Gray)
                            }
                        }

                        if (isActive) {
                            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                                Text("Active 👤", modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var upiId by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var symbol by remember { mutableStateOf("👤") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Flatmate Profile", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Full Name") },
                        modifier = Modifier.fillMaxWidth().testTag("member_name_input")
                    )
                    OutlinedTextField(
                        value = upiId,
                        onValueChange = { upiId = it },
                        label = { Text("UPI / Payment Link") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Phone Number") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onAddMember(name.trim(), "Flatmate", phone.trim(), upiId.trim(), "👤", "#38BDF8")
                            showAddDialog = false
                        }
                    },
                    modifier = Modifier.testTag("save_member_btn")
                ) {
                    Text("Add Member")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}
