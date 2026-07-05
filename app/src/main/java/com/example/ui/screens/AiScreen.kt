package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.LifeEngineViewModel
import com.example.ui.ChatMessage
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun AiScreen(viewModel: LifeEngineViewModel) {
    val chatHistory by viewModel.aiChatHistory.collectAsState()
    val isAiLoading by viewModel.isAiLoading.collectAsState()
    
    val aiCoachAnalysis by viewModel.aiCoachAnalysis.collectAsState()
    val isAnalyzingCoach by viewModel.isAnalyzingCoach.collectAsState()
    
    val habits by viewModel.allHabits.collectAsState()
    val completions by viewModel.allCompletions.collectAsState()
    val userLevel by viewModel.userLevel.collectAsState()
    val userXp by viewModel.userXp.collectAsState()
    val focusSessions by viewModel.allFocusSessions.collectAsState()
    
    var chatInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // Scroll to bottom when new messages arrive
    LaunchedEffect(chatHistory.size) {
        if (chatHistory.isNotEmpty()) {
            coroutineScope.launch {
                listState.animateScrollToItem(listState.layoutInfo.totalItemsCount)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RetroCream)
            .padding(horizontal = 16.dp)
    ) {
        // --- Header Section ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "AI COACH",
                    style = MaterialTheme.typography.displayMedium,
                    color = HeavyInk,
                    lineHeight = 36.sp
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
                        text = "HYPER-MOTIVATION MATRIX",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = HeavyInk.copy(alpha = 0.7f)
                    )
                }
            }

            // Clear chat button
            BrutalistCard(
                modifier = Modifier.size(40.dp),
                backgroundColor = SolidWhite,
                shadowOffset = 2.dp,
                onClick = { viewModel.clearChat() }
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Clear Chat",
                        tint = HeavyInk,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // --- Single Unified Content View ---
        Column(modifier = Modifier.weight(1f).fillMaxWidth()) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 16.dp, top = 4.dp)
            ) {
                // Live System Metrics Strip
                item {
                    BrutalistCard(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = SoftGrayBg,
                        borderColor = HeavyInk.copy(alpha = 0.2f),
                        shadowOffset = 3.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "LIVE STATE MATRIX TRANSMISSION",
                                fontWeight = FontWeight.Black,
                                fontSize = 9.sp,
                                color = ElectricBlue,
                                letterSpacing = 1.sp
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                MetricColumn(title = "HABITS", value = "${habits.size}")
                                MetricColumn(title = "COMPLETIONS", value = "${completions.size}")
                                MetricColumn(title = "LEVEL (XP)", value = "$userLevel ($userXp)")
                                MetricColumn(title = "FOCUS", value = "${focusSessions.size}")
                            }
                        }
                    }
                }

                // Core AI Performance Directives (Collapsible)
                item {
                    var isPerformanceExpanded by remember { mutableStateOf(true) }

                    BrutalistCard(
                        modifier = Modifier.fillMaxWidth(),
                        backgroundColor = SolidWhite,
                        borderColor = HeavyInk,
                        shadowOffset = 5.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { isPerformanceExpanded = !isPerformanceExpanded },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(text = "🧠", fontSize = 20.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "AI PERFORMANCE REPORT",
                                            fontWeight = FontWeight.Black,
                                            fontSize = 13.sp,
                                            color = HeavyInk,
                                            letterSpacing = 0.5.sp
                                        )
                                        Text(
                                            text = if (aiCoachAnalysis == null) "PENDING COMPILATION" else "OPTIMIZATION DIRECTIVES ACTIVE",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.sp,
                                            color = if (aiCoachAnalysis == null) CoralPunch else ElectricBlue,
                                            letterSpacing = 0.3.sp
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = if (isPerformanceExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = if (isPerformanceExpanded) "Collapse" else "Expand",
                                    tint = HeavyInk
                                )
                            }

                            if (isPerformanceExpanded) {
                                Spacer(modifier = Modifier.height(14.dp))
                                Text(
                                    text = "Get real-time performance optimization, habit correlations, and motivational directives compiled directly from Gemini AI.",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = MutedGray,
                                    lineHeight = 16.sp
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                if (isAnalyzingCoach) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(SoftGrayBg, RoundedCornerShape(8.dp))
                                            .border(1.dp, HeavyInk.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                            .padding(16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "SYNCHRONIZING LIFE ENGINE DATA...",
                                                fontWeight = FontWeight.Black,
                                                fontSize = 11.sp,
                                                color = ElectricBlue
                                            )
                                            Text(
                                                text = "COMPILING REPORT ON GEMINI 3.5 FLASH...",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 9.sp,
                                                color = HeavyInk.copy(alpha = 0.6f)
                                            )
                                        }
                                    }
                                } else if (aiCoachAnalysis == null) {
                                    BrutalistButton(
                                        text = "COMPILE STRATEGIC DIRECTIVES ⚡",
                                        onClick = { viewModel.analyzeHabitsWithCoach() },
                                        backgroundColor = ElectricBlue,
                                        modifier = Modifier.fillMaxWidth().height(46.dp)
                                    )
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(SoftGrayBg, RoundedCornerShape(8.dp))
                                                .sketchyBorder(color = HeavyInk, strokeWidth = 2.5f, doubleLine = false)
                                                .padding(14.dp)
                                        ) {
                                            Text(
                                                text = parseMarkdownToAnnotatedString(
                                                    text = aiCoachAnalysis!!,
                                                    baseColor = HeavyInk,
                                                    headerColor = ElectricBlue,
                                                    boldColor = ElectricBlue
                                                ),
                                                lineHeight = 17.sp
                                            )
                                        }

                                        BrutalistButton(
                                            text = "RE-COMPILE DIAGNOSIS 🔄",
                                            onClick = { viewModel.analyzeHabitsWithCoach() },
                                            backgroundColor = BrutalYellow,
                                            modifier = Modifier.fillMaxWidth().height(46.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick Action Chips (Horizontal Scroll Matrix)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "COGNITIVE QUICK-COMMAND MATRIX",
                            fontWeight = FontWeight.Black,
                            fontSize = 9.sp,
                            color = MutedGray,
                            letterSpacing = 0.5.sp,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SuggestionChip(
                                text = "⚡ MOTIVATE",
                                onClick = { viewModel.triggerAiQuickAction("MOTIVATE") }
                            )
                            SuggestionChip(
                                text = "🧠 ROUTINES",
                                onClick = { viewModel.triggerAiQuickAction("ROUTINES") }
                            )
                            SuggestionChip(
                                text = "📋 SUMMARY",
                                onClick = { viewModel.triggerAiQuickAction("WEEKLY_SUMMARY") }
                            )
                            SuggestionChip(
                                text = "🔧 IMPROVE",
                                onClick = { viewModel.triggerAiQuickAction("IMPROVE") }
                            )
                            SuggestionChip(
                                text = "🔮 SUGGEST HABITS",
                                onClick = { viewModel.triggerAiQuickAction("SUGGEST_HABITS") }
                            )
                            SuggestionChip(
                                text = "📈 ANALYZE STREAKS",
                                onClick = { viewModel.triggerAiQuickAction("ANALYZE") }
                            )
                        }
                    }
                }

                // Divider / Chat Header
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Chat Feed",
                            tint = HeavyInk,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "ACTIVE COACHING CONVERSATION FEED",
                            fontWeight = FontWeight.Black,
                            fontSize = 10.sp,
                            color = HeavyInk,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Box(
                            modifier = Modifier
                                .height(1.dp)
                                .weight(1f)
                                .background(HeavyInk.copy(alpha = 0.15f))
                        )
                    }
                }

                // Chat Messages Feed
                if (chatHistory.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SolidWhite, RoundedCornerShape(12.dp))
                                .border(1.dp, HeavyInk.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "NO CONVERSATION LOGGED YET.\nSEND A PROTOCOL QUERY OR SELECT A QUICK COMMAND TO COMMENCE THE HYPER-MOTIVATION ENGINE.",
                                fontWeight = FontWeight.Black,
                                fontSize = 10.sp,
                                color = HeavyInk.copy(alpha = 0.5f),
                                textAlign = TextAlign.Center,
                                lineHeight = 16.sp
                            )
                        }
                    }
                } else {
                    items(chatHistory) { message ->
                        val isAi = message.sender == "AI"
                        
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = if (isAi) Arrangement.Start else Arrangement.End,
                            verticalAlignment = Alignment.Top
                        ) {
                            if (isAi) {
                                // AI Coach speech bubble with hand-drawn avatar on the left
                                Row(
                                    modifier = Modifier.fillMaxWidth(0.92f),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(AnimeNeonCyan.copy(alpha = 0.15f), androidx.compose.foundation.shape.CircleShape)
                                            .border(width = 0.5.dp, color = AnimeNeonCyan.copy(alpha = 0.3f), shape = androidx.compose.foundation.shape.CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("🤖", fontSize = 18.sp)
                                    }
                                    
                                    MangaSpeechBubble(
                                        modifier = Modifier.weight(1f),
                                        backgroundColor = LightYellow,
                                        isLeft = true
                                    ) {
                                        Text(
                                            text = parseMarkdownToAnnotatedString(
                                                text = message.text,
                                                baseColor = HeavyInk,
                                                headerColor = ElectricBlue,
                                                boldColor = ElectricBlue
                                            ),
                                            lineHeight = 18.sp
                                        )
                                    }
                                }
                            } else {
                                // User speech bubble on the right
                                Row(
                                    modifier = Modifier.fillMaxWidth(0.92f),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    MangaSpeechBubble(
                                        modifier = Modifier.weight(1f),
                                        backgroundColor = SolidWhite,
                                        isLeft = false
                                    ) {
                                        Text(
                                            text = parseMarkdownToAnnotatedString(
                                                text = message.text,
                                                baseColor = HeavyInk,
                                                headerColor = CoralPunch,
                                                boldColor = CoralPunch
                                            ),
                                            lineHeight = 18.sp
                                        )
                                    }
                                    
                                    Spacer(modifier = Modifier.width(8.dp))
                                    
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(IosPurple.copy(alpha = 0.15f), androidx.compose.foundation.shape.CircleShape)
                                            .border(width = 0.5.dp, color = IosPurple.copy(alpha = 0.3f), shape = androidx.compose.foundation.shape.CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("⚡", fontSize = 18.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                // AI Loading State Spinner
                if (isAiLoading) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(LightYellow, RoundedCornerShape(12.dp))
                                    .sketchyBorder(color = HeavyInk, strokeWidth = 2.5f, doubleLine = false)
                                    .padding(vertical = 10.dp, horizontal = 14.dp)
                            ) {
                                Text(
                                    text = "COACH ENGINE CALCULATING PROTOCOLS...",
                                    color = HeavyInk,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                    }
                }
            }

            // Send Text Input Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BrutalistTextField(
                    value = chatInput,
                    onValueChange = { chatInput = it },
                    placeholder = "ASK YOUR COACH PROTOCOL QUESTIONS...",
                    modifier = Modifier.weight(1f)
                )

                BrutalistButton(
                    text = "SEND",
                    onClick = {
                        if (chatInput.isNotBlank()) {
                            viewModel.sendChatMessage(chatInput)
                            chatInput = ""
                        }
                    },
                    backgroundColor = BrutalYellow,
                    modifier = Modifier.width(85.dp).height(48.dp)
                )
            }
        }
    }
}

/**
 * Beautiful custom parser to render Markdown text safely inside Jetpack Compose,
 * stripping ugly symbols like *, - and ###, while injecting clean colors and styles.
 */
@Composable
fun parseMarkdownToAnnotatedString(
    text: String,
    baseColor: Color,
    headerColor: Color,
    boldColor: Color
): AnnotatedString {
    return remember(text, baseColor, headerColor, boldColor) {
        buildAnnotatedString {
            val lines = text.split("\n")
            lines.forEachIndexed { index, line ->
                var currentLine = line.trim()
                
                // Format horizontal rules / dividers
                if (currentLine.startsWith("---") || currentLine.startsWith("***") || currentLine == "...") {
                    withStyle(SpanStyle(color = baseColor.copy(alpha = 0.25f), fontWeight = FontWeight.Bold)) {
                        append("───────────────────────────────────")
                    }
                    if (index < lines.size - 1) append("\n")
                    return@forEachIndexed
                }
                
                var isHeader = false
                var isBullet = false
                
                // Clean headers
                if (currentLine.startsWith("###")) {
                    isHeader = true
                    currentLine = currentLine.removePrefix("###").trim()
                } else if (currentLine.startsWith("##")) {
                    isHeader = true
                    currentLine = currentLine.removePrefix("##").trim()
                } else if (currentLine.startsWith("#")) {
                    isHeader = true
                    currentLine = currentLine.removePrefix("#").trim()
                } 
                
                // Clean bullet lists starting with "* " or "- "
                if (currentLine.startsWith("* ") || currentLine.startsWith("- ")) {
                    isBullet = true
                    currentLine = "• " + currentLine.substring(2).trim()
                }
                
                // Remove any loose leading/trailing single asterisks
                if (currentLine.startsWith("*") && currentLine.endsWith("*") && currentLine.length > 2) {
                    currentLine = currentLine.removeSurrounding("*").trim()
                }
                
                val fontSz = if (isHeader) 14.sp else 12.sp
                val fontWt = if (isHeader) FontWeight.ExtraBold else FontWeight.Normal
                val textCol = if (isHeader) headerColor else baseColor
                
                withStyle(SpanStyle(fontSize = fontSz, color = textCol)) {
                    // Split by double asterisks to find bold parts
                    val parts = currentLine.split("**")
                    parts.forEachIndexed { partIndex, part ->
                        val isBoldPart = partIndex % 2 == 1
                        
                        // Clean part from stray single asterisks
                        val cleanPart = part.replace("*", "").trim()
                        
                        if (isBoldPart && cleanPart.isNotEmpty()) {
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = boldColor)) {
                                append(cleanPart)
                            }
                        } else {
                            append(cleanPart)
                        }
                    }
                }
                
                if (index < lines.size - 1) {
                    append("\n")
                }
            }
        }
    }
}

@Composable
fun MetricColumn(title: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = title,
            color = MutedGray,
            fontSize = 8.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.3.sp
        )
        Text(
            text = value,
            color = HeavyInk,
            fontSize = 13.sp,
            fontWeight = FontWeight.Black
        )
    }
}

@Composable
fun SuggestionChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(SolidWhite, RoundedCornerShape(12.dp))
            .border(1.dp, HeavyInk, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 6.dp, horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.Black,
            fontSize = 10.sp,
            color = HeavyInk,
            letterSpacing = 0.5.sp
        )
    }
}
