package com.example.flatmates.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Key
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LoginFlatScreen(
    errorMessage: String?,
    onJoinOrCreate: (flatName: String, flatCode: String, isNew: Boolean) -> Unit
) {
    var isCreatingNew by remember { mutableStateOf(false) }
    var flatNameInput by remember { mutableStateOf("") }
    var flatCodeInput by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(
                        Icons.Default.Home,
                        contentDescription = "Flatmaates Logo",
                        modifier = Modifier
                            .padding(16.dp)
                            .size(40.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Text(
                    text = "Welcome to Flatmaates",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isCreatingNew) "Create a new shared flat workspace" else "Join your flatmates using Flat Name & ID",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )

                TabRow(selectedTabIndex = if (isCreatingNew) 1 else 0) {
                    Tab(
                        selected = !isCreatingNew,
                        onClick = { isCreatingNew = false },
                        text = { Text("Join Flat") }
                    )
                    Tab(
                        selected = isCreatingNew,
                        onClick = { isCreatingNew = true },
                        text = { Text("Create Flat") }
                    )
                }

                OutlinedTextField(
                    value = flatNameInput,
                    onValueChange = { flatNameInput = it },
                    label = { Text("Unique Flat Name (e.g. Sunshine Haven)") },
                    leadingIcon = { Icon(Icons.Default.Home, contentDescription = null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("flat_name_login_input"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = flatCodeInput,
                    onValueChange = { flatCodeInput = it },
                    label = { Text("Unique Flat ID / Code (e.g. FLAT402)") },
                    leadingIcon = { Icon(Icons.Default.Key, contentDescription = null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("flat_code_login_input"),
                    singleLine = true
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = {
                        onJoinOrCreate(flatNameInput, flatCodeInput, isCreatingNew)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("login_flat_submit_btn"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = if (isCreatingNew) "Create Flat Workspace" else "Enter Flat Workspace",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
