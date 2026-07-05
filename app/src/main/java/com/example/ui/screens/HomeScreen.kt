package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.material.icons.filled.Check
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Adjust
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DateUtils
import com.example.data.Habit
import com.example.data.DailyGuideEngine
import com.example.data.DailyGuide
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import com.example.ui.LifeEngineViewModel
import androidx.compose.material.icons.filled.Delete
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun HomeScreen(
    viewModel: LifeEngineViewModel,
    onOpenSettings: () -> Unit,
    onOpenBackupDialog: () -> Unit,
    onOpenAddHabit: () -> Unit
) {
    val habits by viewModel.allHabits.collectAsState()
    val completions by viewModel.allCompletions.collectAsState()
    val selectedDate by viewModel.selectedDateString.collectAsState()
    
    val energyEarned by viewModel.currentDayEnergyEarned.collectAsState()
    val totalEnergyTarget by viewModel.currentDayTotalEnergyTarget.collectAsState()

    val categories by viewModel.categoriesFlow.collectAsState()
    var selectedCategoryFilter by remember { mutableStateOf("ALL") }
    var habitToDelete by remember { mutableStateOf<Habit?>(null) }

    val aiCoachAnalysis by viewModel.aiCoachAnalysis.collectAsState()
    val isAnalyzingCoach by viewModel.isAnalyzingCoach.collectAsState()
    val isChallengeCompleted by viewModel.isChallengeCompleted.collectAsState()

    val filteredHabits = remember(habits, selectedCategoryFilter) {
        if (selectedCategoryFilter == "ALL") {
            habits
        } else {
            habits.filter { it.category.uppercase() == selectedCategoryFilter.uppercase() }
        }
    }

    // Calculate completions for the active date
    val completedHabitIdsToday = completions
        .filter { it.dateString == selectedDate }
        .map { it.habitId }
        .toSet()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RetroCream)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 100.dp, top = 8.dp)
    ) {
        // --- Header Section ---
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Large today heading
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "TODAY",
                        style = MaterialTheme.typography.displayMedium,
                        color = HeavyInk
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(16.dp)
                                .background(HeavyInk)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = DateUtils.getReadableTodayHeader(),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = HeavyInk.copy(alpha = 0.7f)
                        )
                    }
                }

                // Folder/Backup icon on the right
                BrutalistCard(
                    modifier = Modifier.size(50.dp),
                    backgroundColor = SolidWhite,
                    shadowOffset = 3.dp,
                    onClick = onOpenBackupDialog
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Folder,
                            contentDescription = "Database Backup",
                            tint = HeavyInk,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }

        // --- LIFE ENGINE SCI-FI HYBRID HERO DASHBOARD CONSOLE ---
        item {
            LifeEngineHeroConsole(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                viewModel = viewModel
            )
        }

        // --- Daily Stoic Protocol Guide ---
        item {
            val context = androidx.compose.ui.platform.LocalContext.current
            val dailyGuide = remember(habits) {
                DailyGuideEngine.getDailyGuide(context, habits, 0)
            }

            BrutalistCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                backgroundColor = SoftGrayBg, // Adapts to theme (dark slate in dark, clean light gray in light)
                borderColor = HeavyInk,
                shadowOffset = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "⚔️",
                                fontSize = 22.sp,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Column {
                                Text(
                                    text = "DAILY TRANSMISSION",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp,
                                    color = HeavyInk,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "PROTOCOL: ${dailyGuide.theme}",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 10.sp,
                                    color = ElectricBlue,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                    }

                    // Modern iOS style Mascot quote
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        // A beautiful glossy mascot bubble
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(ElectricBlue.copy(alpha = 0.15f), androidx.compose.foundation.shape.CircleShape)
                                .border(width = 0.5.dp, color = ElectricBlue.copy(alpha = 0.3f), shape = androidx.compose.foundation.shape.CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🦊", fontSize = 24.sp)
                        }
                        
                        MangaSpeechBubble(
                            modifier = Modifier.weight(1f),
                            backgroundColor = LightBlue,
                            isLeft = true
                        ) {
                            Column {
                                Text(
                                    text = "“${dailyGuide.quote}”",
                                    fontFamily = FontFamily.Serif,
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = HeavyInk,
                                    lineHeight = 19.sp,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "— ${dailyGuide.author}",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 10.sp,
                                    color = CoralPunch,
                                    modifier = Modifier.align(Alignment.End)
                                )
                            }
                        }
                    }

                    // High-Impact Motivation section
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ElectricBlue.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                            .border(width = 0.5.dp, color = ElectricBlue.copy(alpha = 0.15f), shape = RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "⚡ DAILY MOTIVATION:",
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            color = ElectricBlue,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = dailyGuide.motivation,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = HeavyInk,
                            lineHeight = 17.sp
                        )
                    }

                    // Dynamic habit challenge block with glassmorphic look
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = if (isChallengeCompleted) IosGreen.copy(alpha = 0.15f) else LightYellow.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .border(
                                width = 0.5.dp,
                                color = if (isChallengeCompleted) IosGreen.copy(alpha = 0.30f) else ElectricBlue.copy(alpha = 0.30f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { viewModel.toggleChallengeCompleted() }
                            .padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // iOS Style Checkbox on the left
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(
                                        color = if (isChallengeCompleted) IosGreen else Color.Transparent,
                                        shape = RoundedCornerShape(6.dp)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isChallengeCompleted) IosGreen else MutedGray.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(6.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isChallengeCompleted) {
                                    Text("✓", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }
                            
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isChallengeCompleted) "🏆 CHALLENGE LOCKED IN! +15 XP" else "🎯 ACTIVE DAILY CHALLENGE:",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 9.sp,
                                    color = HeavyInk.copy(alpha = 0.8f),
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = dailyGuide.challenge,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp,
                                    color = HeavyInk,
                                    lineHeight = 16.sp,
                                    textDecoration = if (isChallengeCompleted) androidx.compose.ui.text.style.TextDecoration.LineThrough else androidx.compose.ui.text.style.TextDecoration.None
                                )
                            }
                        }
                    }
                }
            }
        }

        // --- Energy Card ---
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = "Energy Points Today",
                                tint = BrutalYellow,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ENERGY",
                                color = HeavyInk,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                letterSpacing = 1.sp
                            )
                        }
                        
                        Text(
                            text = "$energyEarned / $totalEnergyTarget",
                            color = BrutalYellow,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Hand-drawn Comic Progress Bar
                    val fraction = if (totalEnergyTarget > 0) {
                        (energyEarned.toFloat() / totalEnergyTarget.toFloat()).coerceIn(0f, 1f)
                    } else 0f

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(20.dp)
                            .background(SolidWhite, RoundedCornerShape(4.dp))
                            .sketchyBorder(color = HeavyInk, strokeWidth = 2.5f, doubleLine = false)
                    ) {
                        if (fraction > 0f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(fraction)
                                    .background(AnimeNeonOrange, RoundedCornerShape(2.dp))
                                    .sketchyCrosshatch(color = Color.Black.copy(alpha = 0.2f), spacing = 10f)
                            )
                        }
                    }
                }
            }
        }

        // --- Habits list header / title ---
        if (habits.isEmpty()) {
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Adjust,
                            contentDescription = "Target",
                            tint = MutedGray,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "NO HABITS YET",
                            fontWeight = FontWeight.Black,
                            color = HeavyInk,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tap '+' to spin up your very first habit protocol.",
                            color = MutedGray,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        } else {
            // Category horizontal filter row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val filterOptions = listOf("ALL") + categories
                    filterOptions.forEach { filterCat ->
                        val isSelected = selectedCategoryFilter == filterCat
                        Box(
                            modifier = Modifier
                                .background(
                                    if (isSelected) Color(0xFF042F2C) else SolidWhite,
                                    RoundedCornerShape(8.dp)
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) BrutalYellow else Color(0xFF1E293B),
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { selectedCategoryFilter = filterCat }
                                .padding(vertical = 6.dp, horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = filterCat,
                                fontWeight = FontWeight.Black,
                                fontSize = 10.sp,
                                color = if (isSelected) BrutalYellow else HeavyInk
                            )
                        }
                    }
                }
            }

            if (filteredHabits.isEmpty()) {
                item {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Adjust,
                                contentDescription = "No Habits in Category",
                                tint = MutedGray,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "NO PROTOCOLS IN $selectedCategoryFilter",
                                fontWeight = FontWeight.Black,
                                color = HeavyInk,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Initialize one under this category or try another filter.",
                                color = MutedGray,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else {
                items(filteredHabits) { habit ->
                    val isCompleted = completedHabitIdsToday.contains(habit.id)
                    
                    // Spring and bouncy color & scale animators for the tick
                    val scale by animateFloatAsState(
                        targetValue = if (isCompleted) 1.25f else 1.0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioHighBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "check_scale"
                    )

                    val rotation by animateFloatAsState(
                        targetValue = if (isCompleted) 360f else 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        ),
                        label = "check_rotation"
                    )

                    val checkBgColor by animateColorAsState(
                        targetValue = if (isCompleted) ElectricBlue else SolidWhite,
                        label = "check_bgColor"
                    )

                    val stampColor = if (ThemeState.isDark) Color.White else Color.Black
                    
                    // Habit Item Row
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = if (isCompleted) LightYellow else SolidWhite,
                        borderColor = HeavyInk
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Custom Animated Hand-Drawn Checkbox / Tick Indicator
                            Box(
                                modifier = Modifier
                                    .graphicsLayer {
                                        scaleX = scale
                                        scaleY = scale
                                        rotationZ = rotation
                                    }
                                    .size(38.dp)
                                    .background(checkBgColor, RoundedCornerShape(6.dp))
                                    .sketchyBorder(color = HeavyInk, strokeWidth = 2.5f, doubleLine = false)
                                    .clickable { viewModel.toggleHabitCompletion(habit.id) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isCompleted) {
                                    Text(
                                        text = "OK!",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 12.sp,
                                        color = stampColor,
                                        letterSpacing = 0.5.sp
                                    )
                                } else {
                                    // Bullet dot indicating unchecked state
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(HeavyInk.copy(alpha = 0.35f), CircleShape)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            // Middle title + Mark done button
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = habit.name,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 15.sp,
                                        color = HeavyInk,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false),
                                        maxLines = 1,
                                        textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    Box(
                                        modifier = Modifier
                                            .background(ElectricBlue.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                            .border(1.dp, ElectricBlue.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = habit.category,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 8.sp,
                                            color = ElectricBlue
                                        )
                                    }
                                    
                                    // Current Streak Counter Pill
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                        modifier = Modifier
                                            .background(CoralPunch.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                            .border(1.dp, CoralPunch.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 5.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "🔥",
                                            fontSize = 9.sp
                                        )
                                        Text(
                                            text = "${habit.streak}d",
                                            fontWeight = FontWeight.Black,
                                            fontSize = 8.sp,
                                            color = CoralPunch
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(4.dp))

                                // Action toggle button
                                Text(
                                    text = if (isCompleted) "COMPLETED" else "MARK DONE",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp,
                                    color = if (isCompleted) BrutalYellow else ElectricBlue,
                                    modifier = Modifier
                                        .clickable { viewModel.toggleHabitCompletion(habit.id) }
                                        .padding(vertical = 4.dp, horizontal = 2.dp)
                                )
                            }

                        // Right Streak box
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        ) {
                            Text(
                                text = "STREAK",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 9.sp,
                                color = if (isCompleted) HeavyInk.copy(alpha = 0.6f) else MutedGray,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = String.format("%02d", habit.streak),
                                fontWeight = FontWeight.Black,
                                fontSize = 24.sp,
                                color = if (isCompleted) BrutalYellow else HeavyInk,
                                lineHeight = 26.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        // Trash Delete Button
                        IconButton(
                            onClick = { habitToDelete = habit },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Habit Protocol",
                                tint = CoralPunch,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }

        // --- Daily Streak Overview Section ---
        item {
            val globalStreak = remember(completions) {
                val completedDates = completions.map { it.dateString }.toSet()
                var currentStreak = 0
                val todayStr = DateUtils.getTodayDateString()
                val yesterdayStr = DateUtils.getDateStringWithOffset(-1)
                
                val startsToday = completedDates.contains(todayStr)
                val startsYesterday = completedDates.contains(yesterdayStr)
                
                if (startsToday || startsYesterday) {
                    var checkOffset = if (startsToday) 0 else -1
                    while (true) {
                        val checkDate = DateUtils.getDateStringWithOffset(checkOffset)
                        if (completedDates.contains(checkDate)) {
                            currentStreak++
                            checkOffset--
                        } else {
                            break
                        }
                    }
                }
                currentStreak
            }

            val maxHabitStreak = habits.maxOfOrNull { it.streak } ?: 0

            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "DAILY STREAK",
                                fontWeight = FontWeight.Black,
                                fontSize = 22.sp,
                                color = HeavyInk,
                                lineHeight = 24.sp
                            )
                            Text(
                                text = "OVERVIEW",
                                fontWeight = FontWeight.Black,
                                fontSize = 22.sp,
                                color = CoralPunch,
                                lineHeight = 24.sp
                            )
                        }

                        // Fire Badge showing current global streak
                        Box(
                            modifier = Modifier
                                .background(CoralPunch.copy(alpha = 0.2f), shape = RoundedCornerShape(12.dp))
                                .border(1.dp, CoralPunch, shape = RoundedCornerShape(12.dp))
                                .padding(vertical = 8.dp, horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "🔥",
                                    fontSize = 18.sp
                                )
                                Text(
                                    text = "$globalStreak DAYS",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp,
                                    color = CoralPunch
                                )
                            }
                        }
                    }

                    // A brief horizontal divider
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color(0xFF334155))
                    )

                    // Details row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "LONGEST ACTIVE SINGLE STREAK",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 9.sp,
                                color = MutedGray
                            )
                            Text(
                                text = "$maxHabitStreak days",
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = HeavyInk
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "CONSISTENCY LEVEL",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 9.sp,
                                color = MutedGray
                            )
                            val consistencyRating = when {
                                globalStreak >= 15 -> "STREAK TITAN"
                                globalStreak >= 7 -> "DISCIPLINED"
                                globalStreak >= 3 -> "ESTABLISHED"
                                globalStreak >= 1 -> "ACTIVE"
                                else -> "GET READY!"
                            }
                            Text(
                                text = consistencyRating,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = BrutalYellow
                            )
                        }
                    }

                    // Habit motivation/inspiration sentence as requested:
                    Text(
                        text = "Consistency is the ultimate accelerator. Execute your protocols today to keep your daily streak alive and fuel the life engine!",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = MutedGray,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // --- Weekly Overview Section ---
        item {
            val weekDays = DateUtils.getWeekDays()
            
            // Calculate completed fraction for this week
            val weekDateStrings = weekDays.map { it.dateString }
            val weekCompletions = completions.filter { weekDateStrings.contains(it.dateString) }
            val totalPossibleHabitTicks = habits.size * 7
            val weekProgressPercentage = if (totalPossibleHabitTicks > 0) {
                ((weekCompletions.size.toFloat() / totalPossibleHabitTicks.toFloat()) * 100).toInt()
            } else 0

            val doneCount = completions.filter { it.dateString == selectedDate }.size
            val perfectDayCount = completions.groupBy { it.dateString }
                .filter { entry -> habits.isNotEmpty() && entry.value.size >= habits.size }.size

            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    // Title + badge row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Text(
                                text = "WEEKLY",
                                fontWeight = FontWeight.Black,
                                fontSize = 22.sp,
                                color = HeavyInk,
                                lineHeight = 24.sp
                            )
                            Text(
                                text = "OVERVIEW",
                                fontWeight = FontWeight.Black,
                                fontSize = 22.sp,
                                color = ElectricBlue,
                                lineHeight = 24.sp
                            )
                        }

                        // Percentage badge
                        Box(
                            modifier = Modifier
                                .background(CoralPunch, shape = RoundedCornerShape(12.dp))
                                .border(1.dp, Color(0xFFFFFFFF).copy(alpha = 0.2f), shape = RoundedCornerShape(12.dp))
                                .padding(vertical = 8.dp, horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$weekProgressPercentage%",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 16.sp,
                                    color = Color(0xFF050709),
                                    lineHeight = 16.sp
                                )
                                Text(
                                    text = "WEEK",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 8.sp,
                                    color = Color(0xFF050709),
                                    lineHeight = 8.sp,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Mon-Sun grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        weekDays.forEach { dayInfo ->
                            val completionsOnThisDay = completions.filter { it.dateString == dayInfo.dateString }
                            val isPerfect = habits.isNotEmpty() && completionsOnThisDay.size >= habits.size
                            val hasSome = completionsOnThisDay.isNotEmpty() && !isPerfect

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = dayInfo.label,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    color = if (dayInfo.isToday) HeavyInk else MutedGray,
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )

                                // Box representing the status of completions
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(
                                            when {
                                                dayInfo.isFuture -> SoftGrayBg
                                                isPerfect -> BrutalYellow
                                                hasSome -> CoralPunch
                                                else -> Color(0xFF0A0C0F)
                                            }, shape = RoundedCornerShape(8.dp)
                                        )
                                        .border(
                                            width = if (dayInfo.isToday) 1.5.dp else 1.dp,
                                            color = if (dayInfo.isToday) ElectricBlue else Color(0xFF2E333F),
                                            shape = RoundedCornerShape(8.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${completionsOnThisDay.size}/${habits.size}",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 10.sp,
                                        color = if (isPerfect) Color(0xFF050709) else HeavyInk
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Bottom 3-column stats row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Stat 1
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color(0xFF0F172A), RoundedCornerShape(12.dp))
                                .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$doneCount",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp,
                                    color = HeavyInk
                                )
                                Text(
                                    text = "DONE",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 8.sp,
                                    color = MutedGray
                                )
                            }
                        }

                        // Stat 2
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(Color(0xFF0F172A), RoundedCornerShape(12.dp))
                                .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$perfectDayCount",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp,
                                    color = HeavyInk
                                )
                                Text(
                                    text = "PERFECT",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 8.sp,
                                    color = MutedGray
                                )
                            }
                        }

                        // Stat 3
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(LightBlue, RoundedCornerShape(12.dp))
                                .border(1.dp, ElectricBlue.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "${completedHabitIdsToday.size}/${habits.size}",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp,
                                    color = HeavyInk
                                )
                                Text(
                                    text = "TODAY",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 8.sp,
                                    color = ElectricBlue
                                )
                            }
                        }
                    }
                }
            }
        }


    }

    if (habitToDelete != null) {
        Dialog(onDismissRequest = { habitToDelete = null }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0F172A), RoundedCornerShape(20.dp))
                    .border(2.dp, CoralPunch, RoundedCornerShape(20.dp))
                    .padding(20.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "DELETE PROTOCOL",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = CoralPunch,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Are you sure you want to delete \"${habitToDelete?.name}\"?\nThis will permanently erase all completion history and streak statistics for this protocol.",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = HeavyInk,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BrutalistButton(
                            text = "KEEP",
                            onClick = { habitToDelete = null },
                            backgroundColor = SolidWhite,
                            modifier = Modifier.weight(1f)
                        )
                        BrutalistButton(
                            text = "DELETE",
                            onClick = {
                                habitToDelete?.let { viewModel.deleteHabit(it) }
                                habitToDelete = null
                             },
                            backgroundColor = AnimeCoral,
                            textColor = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LifeEngineHeroConsole(
    modifier: Modifier = Modifier,
    viewModel: LifeEngineViewModel
) {
    val habits by viewModel.allHabits.collectAsState()
    val completions by viewModel.allCompletions.collectAsState()
    val selectedDate by viewModel.selectedDateString.collectAsState()
    val focusSessions by viewModel.allFocusSessions.collectAsState()

    // Calculate real live values
    val todayFocusMinutes = remember(focusSessions, selectedDate) {
        focusSessions.filter { 
            DateUtils.getFormattedDate(java.util.Date(it.timestamp)) == selectedDate
        }.sumOf { it.durationMinutes }
    }
    val focusPercent = if (todayFocusMinutes >= 120) 100 else ((todayFocusMinutes.toFloat() / 120f) * 100).toInt()
    val displayFocusScore = if (habits.isEmpty()) 92 else (if (focusPercent == 0) 35 else focusPercent)

    val completedCount = remember(completions, habits, selectedDate) {
        val completedIds = completions.filter { it.dateString == selectedDate }.map { it.habitId }.toSet()
        habits.count { completedIds.contains(it.id) }
    }
    val totalCount = habits.size
    val energyPercent = if (totalCount == 0) 78 else ((completedCount.toFloat() / totalCount.toFloat()) * 100).toInt()
    val displayEnergyScore = energyPercent

    val displayMindsetScore = if (totalCount == 0) 88 else (50 + (energyPercent / 2))

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(2.dp, Color(0xFF1E293B), RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)), // Deep Cyber Navy/Black background
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "LIFE ENGINE v2.4",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFF38BDF8) // Electric Blue
                    )
                    Text(
                        text = "BUILD FOCUS. ENGINEER LIFE.",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        color = Color(0xFF94A3B8)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(Color(0xFF22C55E), CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "SYSTEM: OPTIMAL",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        fontSize = 10.sp,
                        color = Color(0xFF22C55E)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DashboardGauge(
                    title = "FOCUS",
                    score = displayFocusScore,
                    label = "DEEP WORK",
                    color = Color(0xFF0EA5E9),
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                DashboardGauge(
                    title = "ENERGY",
                    score = displayEnergyScore,
                    label = "BIOMETRIC",
                    color = Color(0xFF10B981),
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                DashboardGauge(
                    title = "MINDSET",
                    score = displayMindsetScore,
                    label = "TOUGHNESS",
                    color = Color(0xFFF59E0B),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "CALIBRATION LEVELS:",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = Color(0xFF64748B)
                )

                CalibrationBarRow(label = "PHYSICAL", percent = displayEnergyScore, color = Color(0xFF10B981))
                CalibrationBarRow(label = "MENTAL", percent = displayFocusScore, color = Color(0xFF0EA5E9))
                CalibrationBarRow(label = "EMOTIONAL", percent = displayMindsetScore, color = Color(0xFFF59E0B))
            }
        }
    }
}

@Composable
fun DashboardGauge(
    title: String,
    score: Int,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(Color(0xFF1E293B).copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFF334155), RoundedCornerShape(12.dp))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Black,
            fontSize = 9.sp,
            color = Color(0xFF94A3B8)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier.size(54.dp),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 5.dp.toPx()
                drawArc(
                    color = Color(0xFF334155),
                    startAngle = 135f,
                    sweepAngle = 270f,
                    useCenter = false,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = strokeWidth,
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                )
                drawArc(
                    color = color,
                    startAngle = 135f,
                    sweepAngle = 270f * (score.toFloat() / 100f),
                    useCenter = false,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = strokeWidth,
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$score%",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black,
                    fontSize = 11.sp,
                    color = Color.White
                )
                Text(
                    text = label,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 6.sp,
                    color = Color(0xFF64748B)
                )
            }
        }
    }
}

@Composable
fun CalibrationBarRow(
    label: String,
    percent: Int,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 9.sp,
            color = Color(0xFF94A3B8),
            modifier = Modifier.width(68.dp)
        )

        Spacer(modifier = Modifier.width(6.dp))

        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            val totalBlocks = 12
            val filledBlocks = (percent.toFloat() / 100f * totalBlocks).toInt().coerceIn(1, totalBlocks)
            for (i in 0 until totalBlocks) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .background(
                            if (i < filledBlocks) color else Color(0xFF1E293B),
                            RoundedCornerShape(1.dp)
                        )
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = "$percent%",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 9.sp,
            color = color,
            modifier = Modifier.width(30.dp),
            textAlign = TextAlign.End
        )
    }
}

