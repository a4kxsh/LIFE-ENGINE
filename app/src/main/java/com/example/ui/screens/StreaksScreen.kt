package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Adjust
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.example.ui.LifeEngineViewModel
import com.example.ui.components.BrutalistCard
import com.example.ui.components.BrutalistButton
import com.example.ui.theme.*

@Composable
fun StreaksScreen(viewModel: LifeEngineViewModel) {
    val habits by viewModel.allHabits.collectAsState()
    val completions by viewModel.allCompletions.collectAsState()
    val selectedDate by viewModel.selectedDateString.collectAsState()

    // Gamification states
    val userXp by viewModel.userXp.collectAsState()
    val userLevel by viewModel.userLevel.collectAsState()
    val levelProgress by viewModel.levelProgress.collectAsState()
    val achievements by viewModel.achievementsList.collectAsState()
    val activeTheme by viewModel.activeTheme.collectAsState()

    // Calculations for Leaderboard
    val rankedHabits = habits.sortedByDescending { it.bestStreak }
    val topCurrentStreak = habits.maxOfOrNull { it.streak } ?: 0
    val bestRecordStreak = habits.maxOfOrNull { it.bestStreak } ?: 0
    val activeRunsCount = habits.filter { it.streak > 0 }.size
    val totalHabitsCount = habits.size

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 100.dp, top = 8.dp)
    ) {
        // --- Header ---
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    text = "GAMIFICATION",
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
                        text = "RANKINGS, ACHIEVEMENTS, & UNLOCKS.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = HeavyInk.copy(alpha = 0.7f)
                    )
                }
            }
        }

        // --- LEVEL & PROGRESS CONTROL CENTER ---
        item {
            BrutalistCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = SolidWhite
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "LEVEL $userLevel",
                                fontWeight = FontWeight.Black,
                                fontSize = 28.sp,
                                color = ElectricBlue,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "COACHING SPECTRUM RANK",
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = HeavyInk.copy(alpha = 0.6f)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .background(ElectricBlue.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                .border(1.dp, ElectricBlue.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "$userXp XP",
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                color = HeavyInk
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Progress Bar (Rounded Liquid Style)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .background(Color(0xFF151922), shape = RoundedCornerShape(7.dp))
                            .border(1.dp, Color(0xFF2E333F), shape = RoundedCornerShape(7.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(levelProgress.coerceIn(0f, 1f))
                                .background(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(Color(0xFF00B2FF), Color(0xFF7B2CBF))
                                    ),
                                    shape = RoundedCornerShape(7.dp)
                                )
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    
                    Text(
                        text = "ACCUMULATE XP TO RE-CALIBRATE AND UNLOCK NEW THEMES.",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 9.sp,
                        color = HeavyInk.copy(alpha = 0.4f)
                    )
                }
            }
        }

        // --- CHALLENGES & ROUTINES MANAGEMENT SYSTEM ---
        item {
            val activeId by viewModel.activeChallengeId.collectAsState()
            val activeDay by viewModel.activeChallengeDay.collectAsState()
            val completedIds by viewModel.completedChallengeIds.collectAsState()
            val isDayCompleted by viewModel.isActiveChallengeDayCompleted.collectAsState()
            val habits by viewModel.allHabits.collectAsState()
            val completions by viewModel.allCompletions.collectAsState()

            BrutalistCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = SolidWhite,
                shadowOffset = 4.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Adjust,
                            contentDescription = "Challenge Target",
                            tint = HeavyInk,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "READY-TO-USE CHALLENGES",
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            color = HeavyInk,
                            letterSpacing = 1.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (activeId != null) {
                        // --- ACTIVE CHALLENGE CONTROLLER ---
                        val challenge = viewModel.challengeTemplates.find { it.id == activeId }
                        if (challenge != null) {
                            val progressPercent = activeDay.toFloat() / challenge.durationDays.toFloat()
                            
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(ElectricBlue.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                                    .border(1.dp, ElectricBlue, RoundedCornerShape(12.dp))
                                    .padding(14.dp)
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = challenge.name.uppercase(),
                                                fontWeight = FontWeight.Black,
                                                fontSize = 13.sp,
                                                color = HeavyInk
                                            )
                                            Text(
                                                text = "DAY $activeDay OF ${challenge.durationDays}",
                                                fontWeight = FontWeight.Black,
                                                fontSize = 11.sp,
                                                color = ElectricBlue,
                                                letterSpacing = 0.5.sp
                                            )
                                        }
                                        
                                        // Active label
                                        Box(
                                            modifier = Modifier
                                                .background(ElectricBlue, RoundedCornerShape(6.dp))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "ACTIVE",
                                                fontWeight = FontWeight.Black,
                                                fontSize = 8.sp,
                                                color = SolidWhite
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Challenge Progress Bar
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(10.dp)
                                            .background(Color(0xFFE2E8F0), RoundedCornerShape(5.dp))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .fillMaxWidth(progressPercent.coerceIn(0f, 1f))
                                                .background(ElectricBlue, RoundedCornerShape(5.dp))
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(
                                        text = "DAILY OBJECTIVES TO UNLOCK NEXT DAY:",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 10.sp,
                                        color = HeavyInk.copy(alpha = 0.7f),
                                        letterSpacing = 0.5.sp
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    // List challenge requirements
                                    val requiredHabitNames = challenge.requiredHabits.map { it.first.uppercase() }.toSet()
                                    val challengeHabitsInDb = habits.filter { requiredHabitNames.contains(it.name.uppercase()) }
                                    val completedHabitIds = completions
                                        .filter { it.dateString == selectedDate }
                                        .map { it.habitId }
                                        .toSet()

                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        challenge.requiredHabits.forEach { (habitName, category) ->
                                            val dbHabit = challengeHabitsInDb.find { it.name.uppercase() == habitName.uppercase() }
                                            val isCompleted = dbHabit != null && completedHabitIds.contains(dbHabit.id)
                                            
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(if (isCompleted) Color(0xFFE8F5E9) else SoftGrayBg, RoundedCornerShape(8.dp))
                                                    .border(1.dp, if (isCompleted) Color(0xFF2E7D32).copy(alpha = 0.2f) else HeavyInk.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                                                    .padding(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(16.dp)
                                                        .background(if (isCompleted) Color(0xFF2E7D32) else Color.Transparent, CircleShape)
                                                        .border(1.dp, if (isCompleted) Color(0xFF2E7D32) else HeavyInk.copy(alpha = 0.3f), CircleShape),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (isCompleted) {
                                                        Text("✓", color = SolidWhite, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = habitName,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    color = if (isCompleted) Color(0xFF1B5E20) else HeavyInk
                                                )
                                                Spacer(modifier = Modifier.weight(1f))
                                                Box(
                                                    modifier = Modifier
                                                        .background(HeavyInk.copy(alpha = 0.06f), RoundedCornerShape(4.dp))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = category,
                                                        fontSize = 8.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = HeavyInk.copy(alpha = 0.6f)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    // Complete Day button
                                    if (isDayCompleted) {
                                        BrutalistButton(
                                            text = "COMPLETE DAY $activeDay (XP +30)",
                                            onClick = { viewModel.completeActiveChallengeDay() },
                                            modifier = Modifier.fillMaxWidth(),
                                            backgroundColor = Color(0xFF34C759), // modern iOS green representation
                                            shadowOffset = 3.dp,
                                            fontSize = 11
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(SoftGrayBg, RoundedCornerShape(8.dp))
                                                .border(1.dp, HeavyInk.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                                                .padding(10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "COMPLETE ALL OBJECTIVES ABOVE TODAY TO LOG DAY $activeDay",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 9.sp,
                                                color = HeavyInk.copy(alpha = 0.5f),
                                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Quit button
                                    Text(
                                        text = "QUIT CHALLENGE",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 9.sp,
                                        color = CoralPunch,
                                        letterSpacing = 0.5.sp,
                                        modifier = Modifier
                                            .align(Alignment.CenterHorizontally)
                                            .clickable { viewModel.quitActiveChallenge() }
                                            .padding(6.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        // --- ARCHIVES / CHOOSE A CHALLENGE ---
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "SELECT A CHALLENGE BLUEPRINT BELOW TO AUTOMATICALLY INJECT CHALLENGE HABITS AND INITIATE THE CYCLE:",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 9.sp,
                                color = HeavyInk.copy(alpha = 0.5f),
                                lineHeight = 12.sp
                            )

                            viewModel.challengeTemplates.forEach { template ->
                                val isUnlocked = viewModel.isChallengeUnlocked(template)
                                val isCompleted = completedIds.contains(template.id)
                                
                                val cardBg = if (isCompleted) {
                                    Color(0xFFE8F5E9)
                                } else if (!isUnlocked) {
                                    SoftGrayBg.copy(alpha = 0.6f)
                                } else {
                                    SoftGrayBg
                                }

                                val borderClr = if (isCompleted) {
                                    Color(0xFF2E7D32).copy(alpha = 0.4f)
                                } else if (!isUnlocked) {
                                    HeavyInk.copy(alpha = 0.05f)
                                } else {
                                    HeavyInk.copy(alpha = 0.15f)
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(cardBg, RoundedCornerShape(12.dp))
                                        .border(1.dp, borderClr, RoundedCornerShape(12.dp))
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = template.name,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 12.sp,
                                                color = if (isUnlocked) HeavyInk else HeavyInk.copy(alpha = 0.4f)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .background(if (isUnlocked) ElectricBlue.copy(alpha = 0.15f) else HeavyInk.copy(alpha = 0.08f), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "${template.durationDays} DAYS",
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 8.sp,
                                                    color = if (isUnlocked) ElectricBlue else HeavyInk.copy(alpha = 0.4f)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(4.dp))

                                        Text(
                                            text = template.description,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 9.sp,
                                            color = if (isUnlocked) HeavyInk.copy(alpha = 0.7f) else HeavyInk.copy(alpha = 0.35f),
                                            lineHeight = 11.sp
                                        )

                                        Spacer(modifier = Modifier.height(6.dp))

                                        // Small visual bullets of required habits
                                        Row(
                                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            template.requiredHabits.forEach { (hName, _) ->
                                                Box(
                                                    modifier = Modifier
                                                        .background(HeavyInk.copy(alpha = 0.05f), RoundedCornerShape(4.dp))
                                                        .padding(horizontal = 5.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = hName,
                                                        fontSize = 7.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isUnlocked) HeavyInk.copy(alpha = 0.6f) else HeavyInk.copy(alpha = 0.3f)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    if (isCompleted) {
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFF2E7D32).copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = "✓ DONE",
                                                fontWeight = FontWeight.Black,
                                                fontSize = 8.sp,
                                                color = Color(0xFF1B5E20)
                                            )
                                        }
                                    } else if (!isUnlocked) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = "Locked",
                                            tint = HeavyInk.copy(alpha = 0.3f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else {
                                        BrutalistButton(
                                            text = "ACTIVATE",
                                            onClick = { viewModel.activateChallenge(template.id) },
                                            backgroundColor = BrutalYellow,
                                            shadowOffset = 2.dp,
                                            fontSize = 9
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- THEME SELECTOR CARD ---
        item {
            BrutalistCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = SolidWhite,
                shadowOffset = 4.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = "Palette",
                            tint = HeavyInk,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "UNLOCKED VISUAL THEMES",
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            color = HeavyInk,
                            letterSpacing = 1.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val themes = listOf(
                            Triple("YELLOW", "OBSIDIAN", "Lvl 1"),
                            Triple("BLUE", "PLATINUM", "Lvl 2"),
                            Triple("CYBERPUNK_ORANGE", "TITANIUM", "Lvl 4"),
                            Triple("RAGING_RED", "CARBON", "Lvl 6")
                        )

                        themes.forEach { (themeId, label, req) ->
                            val isUnlocked = viewModel.canUnlockTheme(themeId)
                            val isSelected = activeTheme == themeId

                            Box(
                                modifier = Modifier
                                    .background(
                                        brush = if (isSelected) {
                                            Brush.horizontalGradient(listOf(BrutalYellow, ElectricBlue))
                                        } else {
                                            Brush.horizontalGradient(
                                                listOf(
                                                    if (isUnlocked) SoftGrayBg else Color(0xFF0F1216),
                                                    if (isUnlocked) SoftGrayBg else Color(0xFF0F1216)
                                                )
                                            )
                                        },
                                        shape = RoundedCornerShape(24.dp)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) BrutalYellow else if (isUnlocked) Color(0xFF2E333F) else Color(0xFF1A1D24),
                                        shape = RoundedCornerShape(24.dp)
                                    )
                                    .clickable(enabled = isUnlocked) { viewModel.selectTheme(themeId) }
                                    .padding(vertical = 10.dp, horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (!isUnlocked) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = "Locked",
                                            tint = MutedGray,
                                            modifier = Modifier.size(10.dp)
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = label,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 11.sp,
                                            color = if (isSelected) Color(0xFF050709) else if (isUnlocked) HeavyInk else MutedGray
                                        )
                                        Text(
                                            text = if (isUnlocked) "UNLOCKED" else req,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 8.sp,
                                            color = if (isSelected) Color(0xFF050709).copy(alpha = 0.7f) else MutedGray
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- PERSONAL BEST LEADERBOARD ---
        item {
            BrutalistCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = SolidWhite
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = "Trophy",
                                tint = HeavyInk,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "PERSONAL BEST LEADERBOARD",
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                color = HeavyInk,
                                letterSpacing = 1.sp
                            )
                        }

                        // Modern Rounded Badge
                        Box(
                            modifier = Modifier
                                .background(Color(0xFF1E293B), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "HALL OF FAME",
                                fontWeight = FontWeight.Black,
                                fontSize = 8.sp,
                                color = HeavyInk
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (rankedHabits.isEmpty()) {
                        Text(
                            text = "NO HISTORIC RECORDS REGISTERED YET.",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = MutedGray,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        rankedHabits.forEachIndexed { rankIndex, habit ->
                            val rankNum = rankIndex + 1
                            val rankColor = when (rankNum) {
                                1 -> Color(0xFFFFD700) // Gold
                                2 -> Color(0xFFC0C0C0) // Silver
                                3 -> Color(0xFFCD7F32) // Bronze
                                else -> SoftGrayBg
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                                    .background(if (rankNum <= 3) rankColor.copy(alpha = 0.12f) else Color(0xFF0B0D11), RoundedCornerShape(12.dp))
                                    .border(1.dp, if (rankNum <= 3) rankColor.copy(alpha = 0.3f) else Color(0xFF1E293B), RoundedCornerShape(12.dp))
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Rank Badge (Rounded)
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(rankColor, RoundedCornerShape(8.dp))
                                        .border(1.dp, Color(0xFFFFFFFF).copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "#$rankNum",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 11.sp,
                                        color = if (rankNum <= 3) Color(0xFF000000) else HeavyInk
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = habit.name,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 13.sp,
                                        color = HeavyInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "PROTOCOL CATEGORY: ${habit.category}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp,
                                        color = MutedGray
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${habit.bestStreak}d",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 16.sp,
                                        color = HeavyInk
                                    )
                                    Text(
                                        text = "BEST",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 8.sp,
                                        color = MutedGray
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- ACHIEVEMENTS GRID BOARD ---
        item {
            BrutalistCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = SolidWhite
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Star",
                            tint = HeavyInk,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "COACHING ACHIEVEMENTS",
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            color = HeavyInk,
                            letterSpacing = 1.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        achievements.forEach { achievement ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (achievement.isUnlocked) Color(0xFF042F2C) else Color(0xFF0D0F13), RoundedCornerShape(12.dp))
                                    .border(1.dp, if (achievement.isUnlocked) BrutalYellow.copy(alpha = 0.3f) else Color(0xFF1E293B), RoundedCornerShape(12.dp))
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Achievement Icon Circle (Rounded)
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .background(if (achievement.isUnlocked) BrutalYellow.copy(alpha = 0.15f) else SoftGrayBg, RoundedCornerShape(10.dp))
                                        .border(1.dp, if (achievement.isUnlocked) BrutalYellow.copy(alpha = 0.4f) else Color(0xFF2E333F), RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = achievement.icon,
                                        fontSize = 18.sp
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = achievement.title,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 12.sp,
                                        color = if (achievement.isUnlocked) HeavyInk else MutedGray,
                                        textDecoration = if (achievement.isUnlocked) TextDecoration.None else TextDecoration.LineThrough
                                    )
                                    Text(
                                        text = achievement.description,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 9.sp,
                                        color = MutedGray,
                                        lineHeight = 11.sp
                                    )
                                }

                                Spacer(modifier = Modifier.width(6.dp))

                                // Locked/Unlocked Pill Badge
                                Box(
                                    modifier = Modifier
                                        .background(if (achievement.isUnlocked) BrutalYellow.copy(alpha = 0.15f) else Color.Transparent, RoundedCornerShape(8.dp))
                                        .border(1.dp, if (achievement.isUnlocked) BrutalYellow else Color(0xFF2E333F), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = if (achievement.isUnlocked) "UNLOCKED" else "LOCKED",
                                        fontWeight = FontWeight.Black,
                                        fontSize = 8.sp,
                                        color = if (achievement.isUnlocked) BrutalYellow else HeavyInk
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
