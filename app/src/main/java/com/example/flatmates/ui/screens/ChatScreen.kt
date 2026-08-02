package com.example.flatmates.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import com.example.flatmates.data.entity.ChatMessageEntity
import com.example.flatmates.data.entity.MemberEntity
import com.example.flatmates.ui.components.MemberAvatar
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ChatScreen(
    messages: List<ChatMessageEntity>,
    activeMember: MemberEntity?,
    onSendMessage: (String, Boolean) -> Unit
) {
    var textInput by remember { mutableStateOf("") }
    var isAnnouncementToggle by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        // Pinned Announcement Banner
        val latestAnnouncement = messages.lastOrNull { it.isAnnouncement }
        if (latestAnnouncement != null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFFEF3C7),
                contentColor = Color(0xFF92400E)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Campaign, contentDescription = "Announcement", tint = Color(0xFFD97706))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("PINNED NOTICE • ${latestAnnouncement.senderName}", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Text(latestAnnouncement.message, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 8.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                val isMe = msg.senderId == activeMember?.id
                val isSystem = msg.senderId == "system"

                if (isSystem) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = msg.message,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                    ) {
                        if (!isMe) {
                            MemberAvatar(symbol = "👤", colorHex = "#38BDF8", sizeDp = 32)
                            Spacer(modifier = Modifier.width(8.dp))
                        }

                        Column(horizontalAlignment = if (isMe) Alignment.End else Alignment.Start) {
                            Text(msg.senderName, fontSize = 11.sp, color = Color.Gray)
                            Surface(
                                shape = RoundedCornerShape(
                                    topStart = 16.dp, topEnd = 16.dp,
                                    bottomStart = if (isMe) 16.dp else 4.dp,
                                    bottomEnd = if (isMe) 4.dp else 16.dp
                                ),
                                color = if (msg.isAnnouncement) Color(0xFFFEF3C7)
                                else if (isMe) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (msg.isAnnouncement) Color(0xFF78350F)
                                else if (isMe) Color.White
                                else MaterialTheme.colorScheme.onSurface
                            ) {
                                Text(
                                    text = msg.message,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Message Input Box
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { isAnnouncementToggle = !isAnnouncementToggle }) {
                    Icon(
                        Icons.Default.Campaign,
                        contentDescription = "Announcement Toggle",
                        tint = if (isAnnouncementToggle) Color(0xFFD97706) else Color.Gray
                    )
                }

                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = { Text(if (isAnnouncementToggle) "Write announcement..." else "Message flatmates...") },
                    modifier = Modifier.weight(1f).testTag("chat_input_field"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent
                    )
                )

                IconButton(
                    onClick = {
                        if (textInput.isNotBlank()) {
                            onSendMessage(textInput, isAnnouncementToggle)
                            textInput = ""
                            isAnnouncementToggle = false
                        }
                    },
                    modifier = Modifier.testTag("send_chat_btn")
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
