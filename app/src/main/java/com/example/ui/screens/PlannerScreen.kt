package com.example.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Category
import com.example.data.SubTask
import com.example.data.Task
import com.example.ui.MainViewModel
import com.example.ui.theme.LavenderPrimaryDark
import com.example.ui.theme.SakuraPrimaryDark
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlannerScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val tasks by viewModel.tasks.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val subtasksMap by viewModel.subtasks.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val activeCategoryFilter by viewModel.selectedCategoryFilter.collectAsState()
    val activePriorityFilter by viewModel.selectedPriorityFilter.collectAsState()
    val activeTimeFilter by viewModel.selectedTimeFilter.collectAsState()
    val streakState by viewModel.todayStreak.collectAsState()

    // Customizable Home Wave States
    val waveAmplitude by viewModel.waveAmplitude.collectAsState()
    val waveFrequency by viewModel.waveFrequency.collectAsState()
    val waveSpeed by viewModel.waveSpeed.collectAsState()
    val waveStyle by viewModel.waveStyle.collectAsState()

    // High fidelity real-time waving phase
    val infiniteTransition = rememberInfiniteTransition(label = "home_wave_phase")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = (2000 / (waveSpeed / 0.06f)).toInt().coerceIn(400, 10000), 
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase_anim"
    )

    var showAddTaskDialog by remember { mutableStateOf(false) }

    // Motivating Relaxing Quotes
    val quotes = listOf(
        "\"Focus on being productive, not busy.\" 🌸",
        "\"Breathe. Simplify. Accomplish with intent.\" 🧘",
        "\"One small step towards your calm routine.\" ✨",
        "\"Let go of what is non-essential today.\" 🕊️",
        "\"Simplicity is the key to deep execution.\" 🎯",
        "\"Slow down. Choose quality over speed.\" 🌟"
    )
    val chosenQuote = remember { quotes[Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % quotes.size] }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("planner_screen")
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // AESTHETIC MOTIVATIONAL HEADER CARD
            item {
                CalmingHeaderCard(
                    quote = chosenQuote,
                    tasksCompleted = streakState.tasksCompleted,
                    focusMinutes = streakState.focusMinutes,
                    streakCount = streakState.streakCount,
                    waveAmplitude = waveAmplitude,
                    waveFrequency = waveFrequency,
                    wavePhase = wavePhase,
                    waveStyle = waveStyle
                )
            }

            // FILTER CONTROLS & SEARCH BAR
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Pill-shaped Search
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.searchQuery.value = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_input"),
                        placeholder = { Text("Search elegant tasks...", fontSize = 14.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search icon") },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.3f),
                        ),
                        shape = RoundedCornerShape(24.dp),
                        singleLine = true
                    )

                    // Time Blocking Filter Tabs row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val timeTabs = listOf("ALL" to "All", "TODAY" to "Today", "WEEK" to "This Week", "MONTH" to "Month")
                        timeTabs.forEach { (key, display) ->
                            val isSelected = activeTimeFilter == key
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.selectedTimeFilter.value = key },
                                label = { Text(display, fontSize = 12.sp) },
                                shape = RoundedCornerShape(16.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.4f)
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    borderColor = if (isSelected) Color.Transparent else MaterialTheme.colorScheme.outlineVariant,
                                    enabled = true,
                                    selected = isSelected
                                )
                            )
                        }
                    }
                }
            }

            // CATEGORY FOLDER SECTION (Horizontal row)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Categories & Folders",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // "All" item
                        item {
                            val isSelected = activeCategoryFilter == null
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                        else MaterialTheme.colorScheme.surface.copy(alpha = 0.4f)
                                    )
                                    .clickable { viewModel.selectedCategoryFilter.value = null }
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("📂", fontSize = 16.sp)
                                    Text(
                                        text = "All Lists",
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 13.sp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                        }

                        // Loaded Categories
                        items(categories) { cat ->
                            val isSelected = activeCategoryFilter == cat.id
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                        else MaterialTheme.colorScheme.surface.copy(alpha = 0.4f)
                                    )
                                    .clickable { viewModel.selectedCategoryFilter.value = cat.id }
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(cat.emoji, fontSize = 16.sp)
                                    Text(
                                        text = cat.name,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 13.sp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ACTIVE PRIORITY SUB-FILTER CHIPS
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Default.FilterList,
                        contentDescription = "Priority filter",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text("Priority Filter: ", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)

                    val priorities = listOf("LOW", "MEDIUM", "HIGH", "CRITICAL")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(priorities) { priority ->
                            val isSelected = activePriorityFilter == priority
                            val cardColor = getPriorityColor(priority)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSelected) cardColor.copy(alpha = 0.35f)
                                        else MaterialTheme.colorScheme.surface.copy(alpha = 0.4f)
                                    )
                                    .clickable {
                                        viewModel.selectedPriorityFilter.value =
                                            if (isSelected) null else priority
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = priority,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) cardColor else MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                    }
                }
            }

            // LIST HEADLINE / ACTIONS
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tasks & Routines (${tasks.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            // EMPTY WORKSPACE LOGIC
            if (tasks.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("🧘", fontSize = 48.sp)
                        Text(
                            "Your workspace is calm and silent.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            "All priorities completed! Feel free to create a new task to stay motivated.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                    }
                }
            } else {
                // RENDER ACTIVE TASK TILES
                items(tasks, key = { it.id }) { task ->
                    val taskSubtasks = subtasksMap[task.id] ?: emptyList()
                    val category = categories.find { it.id == task.categoryId }

                    AestheticTaskItemCard(
                        task = task,
                        subtasks = taskSubtasks,
                        category = category,
                        onToggleComplete = { viewModel.toggleTaskCompletion(task) },
                        onTogglePin = { viewModel.toggleTaskPinned(task) },
                        onDelete = { viewModel.deleteTask(task) },
                        onAddSubtask = { subTitle -> viewModel.addSubTaskDirect(task.id, subTitle) },
                        onToggleSubtask = { sub -> viewModel.toggleSubTaskCompletion(sub) },
                        onDeleteSubtask = { sub -> viewModel.deleteSubTaskDirect(sub) }
                    )
                }
            }
        }

        // FLOATING GLASSMORPHIC QUICK ADD BUTTON
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp)
        ) {
            FloatingActionButton(
                onClick = { showAddTaskDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape,
                modifier = Modifier
                    .size(56.dp)
                    .testTag("animated_fab")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Quick add task floating button",
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        // MODAL FULL SHEET DIALOG FOR ADDING A TASK
        if (showAddTaskDialog) {
            QuickAddTaskDialog(
                categories = categories,
                onDismiss = { showAddTaskDialog = false },
                onSave = { title, notes, priority, catId, deadline, isRemind, subs, repeat ->
                    viewModel.addTask(title, notes, priority, catId, deadline, isRemind, subs, repeat)
                    showAddTaskDialog = false
                }
            )
        }
    }
}

@Composable
fun CalmingHeaderCard(
    quote: String,
    tasksCompleted: Int,
    focusMinutes: Int,
    streakCount: Int,
    waveAmplitude: Float,
    waveFrequency: Float,
    wavePhase: Float,
    waveStyle: String
) {
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Your Calm Center",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        quote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Share options button
                    IconButton(
                        onClick = {
                            val shareMessage = "🧘 Velora Mindful Center Accomplishments:\n" +
                                    "🔥 Streak: $streakCount Days\n" +
                                    "✅ Completed: $tasksCompleted tasks\n" +
                                    "⏳ Focus Work: $focusMinutes minutes\n" +
                                    "\"$quote\"\n\nFeel the pastel calm with Velora! 🌸"
                            val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(android.content.Intent.EXTRA_SUBJECT, "My Velora Calm Stats")
                                putExtra(android.content.Intent.EXTRA_TEXT, shareMessage)
                            }
                            context.startActivity(android.content.Intent.createChooser(intent, "Share Stats"))
                        },
                        modifier = Modifier
                            .size(36.dp)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), CircleShape)
                            .clip(CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share calm stats",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // Streak indicator
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("🔥", fontSize = 14.sp)
                            Text(
                                "$streakCount Day",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            // Customizable, interactive waving progress indicators
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
            ) {
                val animatedColor = MaterialTheme.colorScheme.primary
                androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height
                    val points = 50
                    val step = width / points

                    when (waveStyle) {
                        "Dual Sine" -> {
                            val path1 = Path().apply {
                                moveTo(0f, height / 2)
                                for (i in 0..points) {
                                    val x = i * step
                                    val y = (height / 2) + kotlin.math.sin(i * waveFrequency + wavePhase) * waveAmplitude
                                    lineTo(x, y)
                                }
                            }
                            val path2 = Path().apply {
                                moveTo(0f, height / 2)
                                for (i in 0..points) {
                                    val x = i * step
                                    val y = (height / 2) + kotlin.math.cos(i * waveFrequency - wavePhase) * (waveAmplitude * 0.7f)
                                    lineTo(x, y)
                                }
                            }
                            drawPath(
                                path = path1,
                                color = animatedColor.copy(alpha = 0.4f),
                                style = Stroke(width = 4f)
                            )
                            drawPath(
                                path = path2,
                                color = animatedColor.copy(alpha = 0.18f),
                                style = Stroke(width = 2.5f)
                            )
                        }
                        "Triple Sine" -> {
                            for (w in 0..2) {
                                val offsetMultiplier = if (w == 0) 1.0f else if (w == 1) -0.6f else 0.4f
                                val freqMultiplier = if (w == 0) 1.0f else if (w == 1) 1.4f else 0.8f
                                val phaseOffset = if (w == 0) 0f else if (w == 1) 2.2f else -1.8f
                                val path = Path().apply {
                                    moveTo(0f, height / 2)
                                    for (i in 0..points) {
                                        val x = i * step
                                        val y = (height / 2) + kotlin.math.sin(i * waveFrequency * freqMultiplier + wavePhase + phaseOffset) * (waveAmplitude * offsetMultiplier)
                                        lineTo(x, y)
                                    }
                                }
                                drawPath(
                                    path = path,
                                    color = animatedColor.copy(alpha = if (w == 0) 0.4f else 0.16f),
                                    style = Stroke(width = if (w == 0) 4f else 2f)
                                )
                            }
                        }
                        "Pulsing Cosmic" -> {
                            val path = Path().apply {
                                moveTo(0f, height / 2)
                                for (i in 0..points) {
                                    val x = i * step
                                    val pulse = (1f + kotlin.math.sin(wavePhase) * 0.35f)
                                    val y = (height / 2) + kotlin.math.sin(i * waveFrequency + wavePhase) * (waveAmplitude * pulse)
                                    lineTo(x, y)
                                }
                            }
                            drawPath(
                                path = path,
                                color = animatedColor.copy(alpha = 0.5f),
                                style = Stroke(width = 5.5f)
                            )
                        }
                        else -> { // Elegant Zigzag
                            val path = Path().apply {
                                moveTo(0f, height / 2)
                                for (i in 0..points) {
                                    val x = i * step
                                    val factor = if (i % 2 == 0) 1f else -1f
                                    val shift = kotlin.math.sin(wavePhase + i * waveFrequency) * 3f
                                    val y = (height / 2) + (factor * waveAmplitude) + shift
                                    lineTo(x, y)
                                }
                            }
                            drawPath(
                                path = path,
                                color = animatedColor.copy(alpha = 0.3f),
                                style = Stroke(width = 3.5f)
                            )
                        }
                    }
                }
            }

            // Statistics indicators
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("✅ Completed", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                    Text(
                        "$tasksCompleted tasks",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🧘 Focus Work", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                    Text(
                        "$focusMinutes min",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🌱 Motivation", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                    Text(
                        if (tasksCompleted > 0) "Thriving" else "Resting",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AestheticTaskItemCard(
    task: Task,
    subtasks: List<SubTask>,
    category: Category?,
    onToggleComplete: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit,
    onAddSubtask: (String) -> Unit,
    onToggleSubtask: (SubTask) -> Unit,
    onDeleteSubtask: (SubTask) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }
    var newSubtaskText by remember { mutableStateOf("") }
    
    val completeProgress = remember(subtasks) {
        if (subtasks.isEmpty()) 0f
        else subtasks.count { it.isCompleted }.toFloat() / subtasks.size
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { isExpanded = !isExpanded },
        colors = CardDefaults.cardColors(
            containerColor = if (task.isCompleted) {
                MaterialTheme.colorScheme.surface.copy(alpha = 0.25f)
            } else {
                MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
            }
        ),
        border = CardDefaults.outlinedCardBorder(
            enabled = true
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Checkbox circle
                IconButton(
                    onClick = onToggleComplete,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = if (task.isCompleted) Icons.Default.CheckCircle else Icons.Outlined.Circle,
                        contentDescription = "Toggle completion",
                        tint = if (task.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    )
                }

                // Core details column
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = task.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (task.isCompleted) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurface,
                            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                        )

                        if (task.isPinned) {
                            Icon(
                                Icons.Default.PushPin,
                                contentDescription = "Pinned indicators",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }

                    // Deadline and Subtask counter text
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (category != null) {
                            Text(
                                "${category.emoji} ${category.name}",
                                fontSize = 11.sp,
                                color = getPriorityColor(task.priority)
                            )
                        }
                        
                        if (task.deadline != null) {
                            val dateStr = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(task.deadline))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(Icons.Default.Notifications, "Deadline", modifier = Modifier.size(10.dp), tint = MaterialTheme.colorScheme.outline)
                                Text(
                                    dateStr,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                        }

                        if (subtasks.isNotEmpty()) {
                            Text(
                                "(${subtasks.count { it.isCompleted }}/${subtasks.size})",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }

                // Delete, Pin, Share triggers
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    val cardContext = LocalContext.current
                    IconButton(
                        onClick = {
                            val subtaskDetails = if (subtasks.isNotEmpty()) {
                                "\nSubtasks:\n" + subtasks.joinToString("\n") { s -> 
                                    (if (s.isCompleted) "✓ " else "☐ ") + s.title 
                                }
                            } else ""
                            val shareMessage = "🎯 Velora Task: ${task.title}\n" +
                                    (if (task.notes.isNotEmpty()) "Notes: ${task.notes}\n" else "") +
                                    "Priority: ${task.priority}\n" +
                                    subtaskDetails + 
                                    "\nTracked with beautiful Velora Tasks! 🌸"
                            
                            val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(android.content.Intent.EXTRA_SUBJECT, "Velora Task: ${task.title}")
                                putExtra(android.content.Intent.EXTRA_TEXT, shareMessage)
                            }
                            cardContext.startActivity(android.content.Intent.createChooser(intent, "Share Task"))
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share task details",
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    IconButton(onClick = onTogglePin, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = if (task.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                            contentDescription = "Pin toggle",
                            tint = if (task.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete task",
                            tint = Color.Red.copy(alpha = 0.5f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Expanded checklist / notes inside tasks
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, start = 34.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Notes
                    if (task.notes.isNotEmpty()) {
                        Text(
                            text = task.notes,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Priority Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(getPriorityColor(task.priority).copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            "${task.priority} Priority",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = getPriorityColor(task.priority)
                        )
                    }

                    // Progress indicator
                    if (subtasks.isNotEmpty()) {
                        LinearProgressIndicator(
                            progress = { completeProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    }

                    // Subtasks checklist items
                    subtasks.forEach { sub ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Checkbox(
                                checked = sub.isCompleted,
                                onCheckedChange = { onToggleSubtask(sub) },
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = sub.title,
                                fontSize = 12.sp,
                                modifier = Modifier.weight(1f),
                                textDecoration = if (sub.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                color = if (sub.isCompleted) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.onSurface
                            )
                            IconButton(
                                onClick = { onDeleteSubtask(sub) },
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Delete subtask",
                                    tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    // Add Subtask input item
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newSubtaskText,
                            onValueChange = { newSubtaskText = it },
                            placeholder = { Text("Add subtask checklist...", fontSize = 11.sp) },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                        IconButton(
                            onClick = {
                                if (newSubtaskText.isNotBlank()) {
                                    onAddSubtask(newSubtaskText)
                                    newSubtaskText = ""
                                }
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add subtask", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickAddTaskDialog(
    categories: List<Category>,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        notes: String,
        priority: String,
        categoryId: Int?,
        deadline: Long?,
        isRemind: Boolean,
        subtasks: List<String>,
        repeat: String
    ) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var selectedPriority by remember { mutableStateOf("MEDIUM") }
    var selectedCategoryId by remember { mutableStateOf<Int?>(null) }
    
    var isReminderOn by remember { mutableStateOf(false) }
    var selectedDeadlineMillis by remember { mutableStateOf<Long?>(null) }
    var repeatRule by remember { mutableStateOf("NONE") }

    // Subtask lists creation
    var subtaskText by remember { mutableStateOf("") }
    val addingSubtasks = remember { mutableStateListOf<String>() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Organize Calming Task",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Box(modifier = Modifier.fillMaxWidth()) {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Task Title *") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Aesthetic notes or details") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    // Priority selection buttons
                    item {
                        Column {
                            Text("Priority Level:", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                listOf("LOW", "MEDIUM", "HIGH", "CRITICAL").forEach { priority ->
                                    val isSelected = selectedPriority == priority
                                    val priorityColor = getPriorityColor(priority)
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (isSelected) priorityColor.copy(alpha = 0.25f)
                                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                            )
                                            .clickable { selectedPriority = priority }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = priority,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) priorityColor else MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Category selection
                    if (categories.isNotEmpty()) {
                        item {
                            Column {
                                Text("Folder list Association:", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(categories) { cat ->
                                        val isSelected = selectedCategoryId == cat.id
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(
                                                    if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                                )
                                                .clickable { selectedCategoryId = if (isSelected) null else cat.id }
                                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(cat.emoji, fontSize = 13.sp)
                                                Text(
                                                    cat.name,
                                                    fontSize = 11.sp,
                                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Date & Reminder Picker triggers
                    item {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Schedule Smart alarm reminder?", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Switch(
                                    checked = isReminderOn,
                                    onCheckedChange = { isReminderOn = it }
                                )
                            }

                            if (isReminderOn) {
                                val deadlineDisplayStr = if (selectedDeadlineMillis == null) {
                                    "Tap to select date & time"
                                } else {
                                    SimpleDateFormat("EEE MMM d, h:mm a", Locale.getDefault()).format(Date(selectedDeadlineMillis!!))
                                }

                                Button(
                                    onClick = {
                                        val currentCalendar = Calendar.getInstance()
                                        DatePickerDialog(
                                            context,
                                            { _, year, month, day ->
                                                TimePickerDialog(
                                                    context,
                                                    { _, hour, minute ->
                                                        val chosenCal = Calendar.getInstance().apply {
                                                            set(Calendar.YEAR, year)
                                                            set(Calendar.MONTH, month)
                                                            set(Calendar.DAY_OF_MONTH, day)
                                                            set(Calendar.HOUR_OF_DAY, hour)
                                                            set(Calendar.MINUTE, minute)
                                                            set(Calendar.SECOND, 0)
                                                            set(Calendar.MILLISECOND, 0)
                                                        }
                                                        selectedDeadlineMillis = chosenCal.timeInMillis
                                                    },
                                                    currentCalendar.get(Calendar.HOUR_OF_DAY),
                                                    currentCalendar.get(Calendar.MINUTE),
                                                    false
                                                ).show()
                                            },
                                            currentCalendar.get(Calendar.YEAR),
                                            currentCalendar.get(Calendar.MONTH),
                                            currentCalendar.get(Calendar.DAY_OF_MONTH)
                                        ).show()
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.CalendarToday, contentDescription = "Calendar", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(deadlineDisplayStr, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    // Subtask input generator
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Initial Checklists:", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                            
                            addingSubtasks.forEachIndexed { idx, sub ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("- $sub", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                                    IconButton(
                                        onClick = { addingSubtasks.removeAt(idx) },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(Icons.Default.Close, "Delete", modifier = Modifier.size(14.dp), tint = Color.Red.copy(alpha = 0.5f))
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                OutlinedTextField(
                                    value = subtaskText,
                                    onValueChange = { subtaskText = it },
                                    placeholder = { Text("Add subtask...", fontSize = 11.sp) },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                IconButton(
                                    onClick = {
                                        if (subtaskText.isNotBlank()) {
                                            addingSubtasks.add(subtaskText)
                                            subtaskText = ""
                                        }
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Default.Add, "Add sub", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            title,
                            notes,
                            selectedPriority,
                            selectedCategoryId,
                            selectedDeadlineMillis,
                            isReminderOn,
                            addingSubtasks.toList(),
                            repeatRule
                        )
                    }
                },
                enabled = title.isNotBlank()
            ) {
                Text("Simplicity Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        shape = RoundedCornerShape(24.dp)
    )
}

// Colors helper matching material design priority standards elegantly
fun getPriorityColor(priority: String): Color {
    return when (priority) {
        "LOW" -> Color(0xFF4C9F70)
        "MEDIUM" -> Color(0xFF448AFF)
        "HIGH" -> Color(0xFFFF9100)
        "CRITICAL" -> Color(0xFFFF5252)
        else -> Color(0xFF8B5FBF)
    }
}
