package com.example.flatmates.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flatmates.data.entity.MemberEntity
import java.text.NumberFormat
import java.util.Locale

fun formatCurrency(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.US)
    return formatter.format(amount)
}

@Composable
fun MemberAvatar(
    symbol: String,
    colorHex: String,
    modifier: Modifier = Modifier,
    sizeDp: Int = 40
) {
    val parsedColor = try {
        Color(android.graphics.Color.parseColor(colorHex))
    } catch (e: Exception) {
        MaterialTheme.colorScheme.primary
    }

    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(parsedColor.copy(alpha = 0.2f))
            .border(1.5.dp, parsedColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol.ifEmpty { "👤" },
            fontSize = (sizeDp * 0.5).sp
        )
    }
}

@Composable
fun CategoryChip(
    category: String,
    modifier: Modifier = Modifier
) {
    val (icon, color) = getCategoryMeta(category)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = color.copy(alpha = 0.15f),
        contentColor = color,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(imageVector = icon, contentDescription = category, modifier = Modifier.size(14.dp))
            Text(text = category, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

fun getCategoryMeta(category: String): Pair<ImageVector, Color> {
    return when (category.lowercase()) {
        "rent" -> Icons.Default.Home to Color(0xFF4F46E5)
        "electricity" -> Icons.Default.Bolt to Color(0xFFEAB308)
        "water" -> Icons.Default.WaterDrop to Color(0xFF06B6D4)
        "wifi", "internet" -> Icons.Default.Wifi to Color(0xFF8B5CF6)
        "furniture" -> Icons.Default.Weekend to Color(0xFFF97316)
        "groceries", "kitchen" -> Icons.Default.ShoppingCart to Color(0xFF10B981)
        "household" -> Icons.Default.CleaningServices to Color(0xFFEC4899)
        "toiletries" -> Icons.Default.Sanitizer to Color(0xFF14B8A6)
        else -> Icons.Default.ReceiptLong to Color(0xFF64748B)
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = color)
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = color
                )
            }
        }
    }
}
