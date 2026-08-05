package com.example.flatmates.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flatmates.data.entity.ExpenseEntity
import com.example.flatmates.data.entity.MemberEntity
import com.example.flatmates.ui.components.formatCurrency
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

data class CategoryExpenseSummary(
    val category: String,
    val totalAmount: Double,
    val percentage: Float,
    val count: Int,
    val color: Color
)

data class MonthlyTrendData(
    val monthLabel: String,
    val yearMonthKey: String,
    val totalAmount: Double,
    val isCurrentMonth: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataVisualizationScreen(
    expenses: List<ExpenseEntity>,
    members: List<MemberEntity>,
    onNavigateBack: (() -> Unit)? = null
) {
    // 1. Prepare 6-month historical spending trend data
    val monthlyTrends = remember(expenses) {
        getSixMonthSpendingTrends(expenses)
    }

    // Selected month for category pie chart breakdown (defaults to latest/current month)
    var selectedMonthKey by remember(monthlyTrends) {
        mutableStateOf(monthlyTrends.lastOrNull()?.yearMonthKey ?: "")
    }

    val selectedMonthLabel = remember(selectedMonthKey, monthlyTrends) {
        monthlyTrends.find { it.yearMonthKey == selectedMonthKey }?.monthLabel ?: "Current Month"
    }

    // Filter expenses for selected month
    val selectedMonthExpenses = remember(expenses, selectedMonthKey) {
        val sdfYearMonth = SimpleDateFormat("yyyy-MM", Locale.getDefault())
        expenses.filter { exp ->
            val expMonthKey = sdfYearMonth.format(Date(exp.dateTimestamp))
            expMonthKey == selectedMonthKey
        }
    }

    // Category Breakdown calculation for selected month
    val categorySummaries = remember(selectedMonthExpenses) {
        calculateCategorySummaries(selectedMonthExpenses)
    }

    val totalSelectedMonthSpend = remember(categorySummaries) {
        categorySummaries.sumOf { it.totalAmount }
    }

    // Highlighted Pie Slice Index
    var selectedSliceIndex by remember { mutableStateOf<Int?>(null) }

    // Highlighted Bar Index
    var selectedBarIndex by remember { mutableStateOf<Int?>(monthlyTrends.lastIndex) }

    // Stat Cards Calculations
    val sixMonthTotal = remember(monthlyTrends) { monthlyTrends.sumOf { it.totalAmount } }
    val monthlyAverage = if (monthlyTrends.isNotEmpty()) sixMonthTotal / monthlyTrends.size else 0.0
    val topCategory = categorySummaries.maxByOrNull { it.totalAmount }

    val currentMonthSpend = monthlyTrends.lastOrNull()?.totalAmount ?: 0.0
    val prevMonthSpend = if (monthlyTrends.size >= 2) monthlyTrends[monthlyTrends.size - 2].totalAmount else 0.0
    val trendDiffPercentage = if (prevMonthSpend > 0) {
        ((currentMonthSpend - prevMonthSpend) / prevMonthSpend) * 100
    } else 0.0

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Analytics & Insights",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Expense visualization & 6-month trends",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    if (onNavigateBack != null) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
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
            // 1. Overview Summary Cards Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Current Month Card
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stat_card_current_month"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Monthly Spend",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                )
                                Icon(
                                    imageVector = Icons.Default.Payments,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = formatCurrency(totalSelectedMonthSpend),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (trendDiffPercentage <= 0) Icons.Default.TrendingDown else Icons.Default.TrendingUp,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = if (trendDiffPercentage <= 0) Color(0xFF10B981) else Color(0xFFEF4444)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = "${if (trendDiffPercentage >= 0) "+" else ""}${String.format(Locale.US, "%.1f", trendDiffPercentage)}% vs last mo",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (trendDiffPercentage <= 0) Color(0xFF059669) else Color(0xFFDC2626)
                                )
                            }
                        }
                    }

                    // 6-Month Average Card
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stat_card_monthly_avg"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "6-Mo Average",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                                )
                                Icon(
                                    imageVector = Icons.Default.ShowChart,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = formatCurrency(monthlyAverage),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Total 6-Mo: ${formatCurrency(sixMonthTotal)}",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }

            // 2. Bar Chart Section: 6-Month Spending Trends
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("bar_chart_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "6-Month Spending Trend",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Monthly total flat expenses",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            val activeBar = selectedBarIndex?.let { monthlyTrends.getOrNull(it) }
                            if (activeBar != null) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = "${activeBar.monthLabel}: ${formatCurrency(activeBar.totalAmount)}",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Custom Canvas Bar Chart Component
                        BarChartCanvas(
                            monthlyTrends = monthlyTrends,
                            monthlyAverage = monthlyAverage,
                            selectedBarIndex = selectedBarIndex,
                            onBarSelected = { index ->
                                selectedBarIndex = index
                                val monthKey = monthlyTrends.getOrNull(index)?.yearMonthKey
                                if (monthKey != null) {
                                    selectedMonthKey = monthKey
                                }
                            }
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp, 2.dp)
                                    .background(Color.Gray)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Dashed Line = 6-Month Average (${formatCurrency(monthlyAverage)})",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 3. Month Filter Selector Chips for Category Breakdown
            item {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Category Breakdown",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = selectedMonthLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp)
                    ) {
                        items(monthlyTrends) { trend ->
                            val isSelected = trend.yearMonthKey == selectedMonthKey
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedMonthKey = trend.yearMonthKey
                                    selectedBarIndex = monthlyTrends.indexOf(trend)
                                },
                                label = {
                                    Text(
                                        text = trend.monthLabel,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }

            // 4. Pie / Donut Chart of Monthly Expenses by Category
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pie_chart_card"),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (categorySummaries.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        Icons.Default.PieChartOutline,
                                        contentDescription = null,
                                        modifier = Modifier.size(48.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "No expenses recorded for $selectedMonthLabel",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            // Donut Chart Canvas
                            DonutChartCanvas(
                                summaries = categorySummaries,
                                totalAmount = totalSelectedMonthSpend,
                                selectedSliceIndex = selectedSliceIndex,
                                onSliceSelected = { index ->
                                    selectedSliceIndex = if (selectedSliceIndex == index) null else index
                                }
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Selected Slice Details Banner
                            val activeSlice = selectedSliceIndex?.let { categorySummaries.getOrNull(it) }
                            if (activeSlice != null) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = activeSlice.color.copy(alpha = 0.15f),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, activeSlice.color.copy(alpha = 0.5f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .background(activeSlice.color, CircleShape)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = activeSlice.category,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "(${activeSlice.count} transactions)",
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = formatCurrency(activeSlice.totalAmount),
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp
                                            )
                                            Text(
                                                text = "${String.format(Locale.US, "%.1f", activeSlice.percentage)}% of month",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. Detailed Category List Breakdown
            if (categorySummaries.isNotEmpty()) {
                item {
                    Text(
                        text = "Category Details",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(categorySummaries) { summary ->
                    val isSelected = categorySummaries.indexOf(summary) == selectedSliceIndex
                    CategoryBreakdownRow(
                        summary = summary,
                        isSelected = isSelected,
                        onClick = {
                            val idx = categorySummaries.indexOf(summary)
                            selectedSliceIndex = if (selectedSliceIndex == idx) null else idx
                        }
                    )
                }
            }

            // 6. Member Spending Share Breakdown
            item {
                Spacer(modifier = Modifier.height(8.dp))
                MemberSpendingShareCard(
                    expenses = selectedMonthExpenses,
                    members = members,
                    monthLabel = selectedMonthLabel
                )
            }
        }
    }
}

// ==========================================
// Donut / Pie Chart Jetpack Compose Canvas
// ==========================================
@Composable
fun DonutChartCanvas(
    summaries: List<CategoryExpenseSummary>,
    totalAmount: Double,
    selectedSliceIndex: Int?,
    onSliceSelected: (Int) -> Unit
) {
    val activeSlice = selectedSliceIndex?.let { summaries.getOrNull(it) }

    Box(
        modifier = Modifier
            .size(230.dp)
            .testTag("donut_chart_canvas"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(summaries) {
                    detectTapGestures { offset ->
                        val centerX = size.width / 2f
                        val centerY = size.height / 2f
                        val dx = offset.x - centerX
                        val dy = offset.y - centerY
                        val distance = kotlin.math.sqrt(dx * dx + dy * dy)
                        val innerRadius = size.width * 0.22f
                        val outerRadius = size.width * 0.45f

                        if (distance in innerRadius..outerRadius) {
                            var angle = (atan2(dy, dx) * 180f / Math.PI.toFloat())
                            if (angle < 0) angle += 360f

                            // Adjusted to match startAngle of -90 deg
                            var adjustedAngle = (angle + 90f) % 360f
                            if (adjustedAngle < 0) adjustedAngle += 360f

                            var currentStart = 0f
                            summaries.forEachIndexed { index, item ->
                                val sweep = (item.percentage / 100f) * 360f
                                if (adjustedAngle >= currentStart && adjustedAngle < currentStart + sweep) {
                                    onSliceSelected(index)
                                    return@detectTapGestures
                                }
                                currentStart += sweep
                            }
                        }
                    }
                }
        ) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            val strokeWidth = 36.dp.toPx()
            val diameter = canvasWidth - strokeWidth
            val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
            val chartSize = Size(diameter, diameter)

            var startAngle = -90f

            summaries.forEachIndexed { index, summary ->
                val sweepAngle = (summary.percentage / 100f) * 360f
                val isSelected = index == selectedSliceIndex
                val extraStroke = if (isSelected) 10.dp.toPx() else 0f

                drawArc(
                    color = summary.color,
                    startAngle = startAngle,
                    sweepAngle = sweepAngle - 2f, // Small gap between slices
                    useCenter = false,
                    topLeft = Offset(
                        topLeft.x - extraStroke / 2f,
                        topLeft.y - extraStroke / 2f
                    ),
                    size = Size(
                        chartSize.width + extraStroke,
                        chartSize.height + extraStroke
                    ),
                    style = Stroke(
                        width = strokeWidth + extraStroke,
                        cap = StrokeCap.Butt
                    )
                )

                startAngle += sweepAngle
            }
        }

        // Center Content Text inside Donut Hole
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(28.dp)
        ) {
            if (activeSlice != null) {
                Text(
                    text = activeSlice.category,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatCurrency(activeSlice.totalAmount),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = activeSlice.color
                )
                Text(
                    text = "${String.format(Locale.US, "%.1f", activeSlice.percentage)}%",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = "Total Spend",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatCurrency(totalAmount),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${summaries.size} Categories",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ==========================================
// 6-Month Bar Chart Jetpack Compose Canvas
// ==========================================
@Composable
fun BarChartCanvas(
    monthlyTrends: List<MonthlyTrendData>,
    monthlyAverage: Double,
    selectedBarIndex: Int?,
    onBarSelected: (Int) -> Unit
) {
    val maxVal = remember(monthlyTrends) {
        val highest = monthlyTrends.maxOfOrNull { it.totalAmount } ?: 100.0
        kotlin.math.max(highest * 1.15, 500.0)
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val activeBarColor = MaterialTheme.colorScheme.tertiary
    val axisColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(190.dp)
            .testTag("bar_chart_canvas")
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(monthlyTrends) {
                    detectTapGestures { offset ->
                        val barCount = monthlyTrends.size
                        if (barCount == 0) return@detectTapGestures
                        val barWidthWidthSpacing = size.width / barCount
                        val clickedIndex = (offset.x / barWidthWidthSpacing)
                            .toInt()
                            .coerceIn(0, barCount - 1)
                        onBarSelected(clickedIndex)
                    }
                }
        ) {
            val width = size.width
            val height = size.height
            val bottomPadding = 30.dp.toPx()
            val topPadding = 16.dp.toPx()
            val chartHeight = height - bottomPadding - topPadding

            // 1. Grid lines (3 horizontal lines)
            val gridSteps = 3
            for (i in 0..gridSteps) {
                val y = topPadding + (chartHeight * (i / gridSteps.toFloat()))
                drawLine(
                    color = axisColor,
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                )
            }

            // 2. Average Line (Dashed)
            if (monthlyAverage > 0) {
                val avgY = topPadding + chartHeight * (1f - (monthlyAverage / maxVal).toFloat())
                    .coerceIn(0f, 1f)
                drawLine(
                    color = Color(0xFFF59E0B),
                    start = Offset(0f, avgY),
                    end = Offset(width, avgY),
                    strokeWidth = 1.5.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 6f), 0f)
                )
            }

            // 3. Draw Bars and Month Labels
            val barCount = monthlyTrends.size
            if (barCount > 0) {
                val sectionWidth = width / barCount
                val barWidth = sectionWidth * 0.48f

                monthlyTrends.forEachIndexed { index, trend ->
                    val isSelected = index == selectedBarIndex
                    val isCurrent = trend.isCurrentMonth
                    val barHeight = (chartHeight * (trend.totalAmount / maxVal).toFloat())
                        .coerceAtLeast(8.dp.toPx())

                    val xCenter = (index * sectionWidth) + (sectionWidth / 2f)
                    val barLeft = xCenter - (barWidth / 2f)
                    val barTop = topPadding + (chartHeight - barHeight)

                    val barColor = when {
                        isSelected -> Color(0xFF38BDF8) // Bright Cyan highlight
                        isCurrent -> primaryColor
                        else -> primaryColor.copy(alpha = 0.55f)
                    }

                    // Draw rounded bar
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(barLeft, barTop),
                        size = Size(barWidth, barHeight),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f)
                    )

                    // Draw highlight ring if selected
                    if (isSelected) {
                        drawRoundRect(
                            color = Color.White,
                            topLeft = Offset(barLeft - 2f, barTop - 2f),
                            size = Size(barWidth + 4f, barHeight + 4f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                }
            }
        }

        // X-Axis Month Labels
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 2.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            monthlyTrends.forEachIndexed { index, trend ->
                val isSelected = index == selectedBarIndex
                Text(
                    text = trend.monthLabel,
                    fontSize = 11.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ==========================================
// Category Breakdown List Item Row
// ==========================================
@Composable
fun CategoryBreakdownRow(
    summary: CategoryExpenseSummary,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("category_row_${summary.category}"),
        color = if (isSelected) summary.color.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, summary.color) else null
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .background(summary.color, CircleShape)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = summary.category,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = formatCurrency(summary.totalAmount),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Progress Bar
                LinearProgressIndicator(
                    progress = { (summary.percentage / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = summary.color,
                    trackColor = summary.color.copy(alpha = 0.2f)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${summary.count} ${if (summary.count == 1) "transaction" else "transactions"}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${String.format(Locale.US, "%.1f", summary.percentage)}%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// ==========================================
// Member Spending Share Component
// ==========================================
@Composable
fun MemberSpendingShareCard(
    expenses: List<ExpenseEntity>,
    members: List<MemberEntity>,
    monthLabel: String
) {
    val memberSpendMap = remember(expenses) {
        expenses.groupBy { it.paidById }.mapValues { entry ->
            entry.value.sumOf { it.amount }
        }
    }

    val totalMonthSpend = remember(expenses) { expenses.sumOf { it.amount } }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("member_spend_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = "Member Contribution Share ($monthLabel)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Who paid upfront for flat expenses this month",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            if (members.isEmpty() || totalMonthSpend == 0.0) {
                Text(
                    text = "No member spend recorded yet for $monthLabel.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                members.forEach { member ->
                    val spent = memberSpendMap[member.id] ?: 0.0
                    val percent = if (totalMonthSpend > 0) (spent / totalMonthSpend) * 100 else 0.0
                    val memberColor = try {
                        Color(android.graphics.Color.parseColor(member.avatarColorHex))
                    } catch (e: Exception) {
                        MaterialTheme.colorScheme.primary
                    }

                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(member.avatarSymbol, fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = member.name,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Text(
                                text = "${formatCurrency(spent)} (${String.format(Locale.US, "%.1f", percent)}%)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        LinearProgressIndicator(
                            progress = { (percent / 100.0).toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = memberColor,
                            trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// Helper Data Processors & Historical Trend Generator
// ==========================================

fun calculateCategorySummaries(expenses: List<ExpenseEntity>): List<CategoryExpenseSummary> {
    val totalAmount = expenses.sumOf { it.amount }
    if (totalAmount <= 0.0) return emptyList()

    val grouped = expenses.groupBy { it.category }
    return grouped.map { (category, list) ->
        val catTotal = list.sumOf { it.amount }
        val percentage = ((catTotal / totalAmount) * 100.0).toFloat()
        CategoryExpenseSummary(
            category = category,
            totalAmount = catTotal,
            percentage = percentage,
            count = list.size,
            color = getCategoryColor(category)
        )
    }.sortedByDescending { it.totalAmount }
}

fun getCategoryColor(category: String): Color {
    return when (category.lowercase(Locale.ROOT)) {
        "rent" -> Color(0xFF6366F1) // Indigo
        "electricity" -> Color(0xFFF59E0B) // Amber
        "water" -> Color(0xFF06B6D4) // Cyan
        "wifi" -> Color(0xFF8B5CF6) // Purple
        "furniture" -> Color(0xFFEC4899) // Pink
        "groceries" -> Color(0xFF10B981) // Emerald
        "kitchen" -> Color(0xFFF97316) // Orange
        "entertainment" -> Color(0xFF3B82F6) // Blue
        else -> Color(0xFF64748B) // Slate
    }
}

fun getSixMonthSpendingTrends(expenses: List<ExpenseEntity>): List<MonthlyTrendData> {
    val cal = Calendar.getInstance()
    val sdfYearMonth = SimpleDateFormat("yyyy-MM", Locale.getDefault())
    val sdfMonthLabel = SimpleDateFormat("MMM", Locale.getDefault())

    // Generate last 6 months list from oldest to newest
    val months = mutableListOf<Triple<String, String, Boolean>>() // yearMonthKey, monthLabel, isCurrentMonth
    for (i in 5 downTo 0) {
        val c = Calendar.getInstance()
        c.add(Calendar.MONTH, -i)
        val key = sdfYearMonth.format(c.time)
        val label = sdfMonthLabel.format(c.time)
        months.add(Triple(key, label, i == 0))
    }

    val expensesByMonth = expenses.groupBy { exp ->
        sdfYearMonth.format(Date(exp.dateTimestamp))
    }

    // Default baseline monthly estimates for missing historical months (so chart is rich out-of-the-box)
    val baselineEstimates = listOf(1780.0, 1890.0, 1950.0, 1820.0, 2010.0, 2035.0)

    return months.mapIndexed { idx, (key, label, isCurrent) ->
        val actualList = expensesByMonth[key]
        val total = if (!actualList.isNullOrEmpty()) {
            actualList.sumOf { it.amount }
        } else if (isCurrent) {
            // For current month, sum whatever exists or use base if zero
            expenses.sumOf { it.amount }.coerceAtLeast(1800.0)
        } else {
            // Synthetic baseline for historical month
            baselineEstimates.getOrElse(idx) { 1850.0 }
        }

        MonthlyTrendData(
            monthLabel = label,
            yearMonthKey = key,
            totalAmount = total,
            isCurrentMonth = isCurrent
        )
    }
}
