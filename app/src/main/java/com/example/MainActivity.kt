package com.example

import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.LifeEngineViewModel
import com.example.ui.LifeEngineViewModelFactory
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Request high refresh rate (120Hz) for buttery smooth performance
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                window.attributes.preferredDisplayModeId = window.windowManager.defaultDisplay?.supportedModes
                    ?.filter { it.refreshRate >= 115f }
                    ?.maxByOrNull { it.refreshRate }?.modeId ?: 0
            } else {
                @Suppress("DEPRECATION")
                val layoutParams = window.attributes
                layoutParams.preferredRefreshRate = 120f
                window.attributes = layoutParams
            }
        } catch (e: Exception) {
            // Fallback gracefully if display query fails
        }

        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val viewModel: LifeEngineViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
                factory = LifeEngineViewModelFactory(context.applicationContext as android.app.Application)
            )
            val activeTheme by viewModel.activeTheme.collectAsStateWithLifecycle()
            MyApplicationTheme(activeTheme = activeTheme) {
                MainAppLayout(viewModel)
            }
        }
    }
}

@Composable
fun MainAppLayout(viewModel: LifeEngineViewModel) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current

    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val habits by viewModel.allHabits.collectAsStateWithLifecycle()
    val completions by viewModel.allCompletions.collectAsStateWithLifecycle()

    // Dialog Visibility States
    var showAddHabitDialog by remember { mutableStateOf(false) }
    var showBackupDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showCreateCategoryDialog by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf("MIND") }

    // Backup states
    var backupJsonString by remember { mutableStateOf("") }
    var restoreInputString by remember { mutableStateOf("") }

    var hasGrantedPermission by remember {
        mutableStateOf(
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                androidx.core.content.ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val permissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasGrantedPermission = isGranted
        if (isGranted) {
            Toast.makeText(context, "✅ Notifications Enabled!", Toast.LENGTH_SHORT).show()
            NotificationHelper.sendSystemReadyNotification(context)
        } else {
            Toast.makeText(context, "⚠️ Notification permission denied.", Toast.LENGTH_LONG).show()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .liquidGlassBackground()
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            floatingActionButtonPosition = FabPosition.End,
            topBar = {
                // Header Top Bar
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .background(Color.Transparent)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                    Text(
                        text = "LIFE ENGINE",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = HeavyInk,
                        letterSpacing = 2.sp
                    )
                    
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = HeavyInk,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { showSettingsDialog = true }
                    )
                }
                
                // Clean minimalist separator
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.5.dp)
                        .background(if (ThemeState.isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.08f))
                )
            }
        },
        bottomBar = {
            // Floating Pill Glassmorphic Navigation Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                val tabs = listOf(
                    NavigationTab("HOME", Icons.Default.Home, "HOME"),
                    NavigationTab("STREAKS", Icons.Default.TrendingUp, "STREAKS"),
                    NavigationTab("CALENDAR", Icons.Default.CalendarMonth, "CALENDAR"),
                    NavigationTab("REMIND", Icons.Default.Spa, "OASIS"),
                    NavigationTab("AI", Icons.Default.AutoAwesome, "AI COACH")
                )
                val activeIndex = tabs.indexOfFirst { it.id == currentTab }.coerceAtLeast(0)

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .background(
                            color = if (ThemeState.isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.58f),
                            shape = RoundedCornerShape(32.dp)
                        )
                        .border(
                            width = 0.8.dp,
                            brush = Brush.linearGradient(
                                colors = if (ThemeState.isDark) {
                                    listOf(Color.White.copy(alpha = 0.2f), Color.White.copy(alpha = 0.04f))
                                } else {
                                    listOf(Color.White.copy(alpha = 0.65f), Color.White.copy(alpha = 0.15f))
                                }
                            ),
                            shape = RoundedCornerShape(32.dp)
                        )
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    val totalWidth = maxWidth
                    val tabWidth = totalWidth / tabs.size
                    val animatedOffset by androidx.compose.animation.core.animateDpAsState(
                        targetValue = tabWidth * activeIndex,
                        animationSpec = androidx.compose.animation.core.spring(
                            dampingRatio = androidx.compose.animation.core.Spring.DampingRatioLowBouncy,
                            stiffness = androidx.compose.animation.core.Spring.StiffnessMediumLow
                        ),
                        label = "nav_pill"
                    )

                    // Sliding Pill Indicator Behind the Icons
                    Box(
                        modifier = Modifier
                            .offset(x = animatedOffset)
                            .width(tabWidth)
                            .fillMaxHeight()
                            .padding(vertical = 4.dp, horizontal = 4.dp)
                            .background(
                                color = if (ThemeState.isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.05f),
                                shape = RoundedCornerShape(28.dp)
                            )
                            .border(
                                width = 0.8.dp,
                                color = if (ThemeState.isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.03f),
                                shape = RoundedCornerShape(28.dp)
                            )
                    )

                    // Row of interactive tab labels
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        tabs.forEach { tab ->
                            val isSelected = currentTab == tab.id
                            
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clickable(
                                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                        indication = null
                                    ) { viewModel.currentTab.value = tab.id },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label,
                                        tint = if (isSelected) HeavyInk else MutedGray,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = tab.label,
                                        fontSize = 9.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) HeavyInk else MutedGray,
                                        letterSpacing = 0.2.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            // Glassmorphic Floating Action Button
            if (currentTab == "HOME" || currentTab == "STREAKS") {
                Box(
                    modifier = Modifier
                        .padding(bottom = 12.dp, end = 4.dp)
                        .size(56.dp)
                        .background(
                            brush = Brush.linearGradient(
                                colors = if (ThemeState.isDark) {
                                    listOf(Color(0xFF3A3A3C), Color(0xFF1C1C1E))
                                } else {
                                    listOf(Color(0xFF1C1C1E), Color(0xFF2C2C2E))
                                }
                            ),
                            shape = CircleShape
                        )
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.25f),
                            shape = CircleShape
                        )
                        .clickable { showAddHabitDialog = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Habit",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                "HOME" -> HomeScreen(
                    viewModel = viewModel,
                    onOpenSettings = { showSettingsDialog = true },
                    onOpenBackupDialog = { showBackupDialog = true },
                    onOpenAddHabit = { showAddHabitDialog = true }
                )
                "STREAKS" -> StreaksScreen(viewModel = viewModel)
                "CALENDAR" -> CalendarScreen(viewModel = viewModel)
                "REMIND" -> RemindScreen(viewModel = viewModel)
                "AI" -> AiScreen(viewModel = viewModel)
            }
        }
    }
    }

    // --- DIALOG: ADD HABIT PROTOCOL ---
    if (showAddHabitDialog) {
        var nameInput by remember { mutableStateOf("") }
        val categories by viewModel.categoriesFlow.collectAsStateWithLifecycle()

        val recommendedCategory = remember(nameInput) {
            val name = nameInput.trim().lowercase()
            when {
                name.contains("read") || name.contains("book") || name.contains("journal") || name.contains("write") ||
                name.contains("learn") || name.contains("study") || name.contains("course") || name.contains("classes") ||
                name.contains("math") || name.contains("code") || name.contains("programming") || name.contains("duolingo") || 
                name.contains("language") || name.contains("lecture") || name.contains("test") || name.contains("exam") ||
                name.contains("quiz") || name.contains("podcast") || name.contains("news") -> "MIND"

                name.contains("run") || name.contains("gym") || name.contains("workout") || name.contains("exercise") ||
                name.contains("walk") || name.contains("cardio") || name.contains("stretch") || name.contains("yoga") ||
                name.contains("pushup") || name.contains("squat") || name.contains("lift") || name.contains("sport") ||
                name.contains("play") || name.contains("swim") || name.contains("tennis") || name.contains("hike") ||
                name.contains("cycle") || name.contains("bike") || name.contains("jog") || name.contains("fit") -> "BODY"

                name.contains("work") || name.contains("project") || name.contains("email") || name.contains("meeting") ||
                name.contains("office") || name.contains("client") || name.contains("resume") || name.contains("interview") ||
                name.contains("marketing") || name.contains("sales") || name.contains("revenue") || name.contains("invoice") ||
                name.contains("task") || name.contains("report") || name.contains("build") || name.contains("design") -> "WORK"

                name.contains("pray") || name.contains("meditate") || name.contains("breathe") || name.contains("church") ||
                name.contains("temple") || name.contains("nature") || name.contains("forest") || name.contains("relax") ||
                name.contains("grateful") || name.contains("gratitude") || name.contains("soul") || name.contains("spirit") ||
                name.contains("bible") || name.contains("quran") || name.contains("reflection") || name.contains("mindful") ||
                name.contains("peace") || name.contains("art") || name.contains("draw") || name.contains("paint") ||
                name.contains("sketch") || name.contains("music") || name.contains("guitar") || name.contains("piano") -> "SOUL"

                name.contains("water") || name.contains("sleep") || name.contains("bed") || name.contains("teeth") ||
                name.contains("brush") || name.contains("shower") || name.contains("cook") || name.contains("eat") ||
                name.contains("wake") || name.contains("morning") || name.contains("night") || name.contains("wash") ||
                name.contains("tidy") || name.contains("clean") || name.contains("chore") || name.contains("laundry") ||
                name.contains("pill") || name.contains("medicine") || name.contains("supplement") || name.contains("vitamins") ||
                name.contains("floss") || name.contains("skin") || name.contains("stretch") || name.contains("breakfast") ||
                name.contains("lunch") || name.contains("dinner") || name.contains("diet") -> "ROUTINE"

                else -> null
            }
        }

        LaunchedEffect(categories) {
            if (selectedCategory !in categories) {
                selectedCategory = categories.firstOrNull() ?: "MIND"
            }
        }

        // Auto-select recommended category if matched
        LaunchedEffect(recommendedCategory) {
            if (recommendedCategory != null && recommendedCategory in categories) {
                selectedCategory = recommendedCategory
            }
        }
 
        Dialog(onDismissRequest = { showAddHabitDialog = false }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0F172A), RoundedCornerShape(20.dp))
                    .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(20.dp))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "NEW HABIT PROTOCOL",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = HeavyInk,
                        letterSpacing = 1.sp
                    )
 
                    // Habit name
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "NAME",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            color = HeavyInk
                        )
                        BrutalistTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            placeholder = "E.G. READ 10 PAGES EVERYDAY"
                        )
                    }
 
                    // Category Dropdown selector (custom brutalist grid)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SELECT CATEGORY",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                color = HeavyInk
                            )
                            if (recommendedCategory != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = "Recommended",
                                        tint = BrutalYellow,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "RECOMMENDED: $recommendedCategory",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = ElectricBlue
                                    )
                                }
                            }
                        }

                        // Chunk categories + "+ CUSTOM" button in groups of 3 so they lay out as a gorgeous grid
                        val allChips = categories + "+ CUSTOM"
                        val chipChunks = allChips.chunked(3)

                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            chipChunks.forEach { chunk ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    chunk.forEach { item ->
                                        if (item == "+ CUSTOM") {
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .background(Color(0xFF0F172A), RoundedCornerShape(8.dp))
                                                    .border(1.dp, ElectricBlue.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                                    .clickable { showCreateCategoryDialog = true }
                                                    .padding(vertical = 10.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "+ CUSTOM",
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 10.sp,
                                                    color = ElectricBlue
                                                )
                                            }
                                        } else {
                                            val isCatSel = selectedCategory == item
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .background(if (isCatSel) Color(0xFF042F2C) else SolidWhite, RoundedCornerShape(8.dp))
                                                    .border(1.dp, if (isCatSel) BrutalYellow else Color(0xFF1E293B), RoundedCornerShape(8.dp))
                                                    .clickable { selectedCategory = item }
                                                    .padding(vertical = 10.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = item,
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 10.sp,
                                                    color = if (isCatSel) BrutalYellow else HeavyInk
                                                )
                                            }
                                        }
                                    }

                                    // Fill up remaining grid slots if the chunk is not full
                                    val emptySlots = 3 - chunk.size
                                    if (emptySlots > 0) {
                                        repeat(emptySlots) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
 
                    Spacer(modifier = Modifier.height(4.dp))
 
                    // Dialog Actions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BrutalistButton(
                            text = "CANCEL",
                            onClick = { showAddHabitDialog = false },
                            backgroundColor = SolidWhite,
                            modifier = Modifier.weight(1f)
                        )
 
                        BrutalistButton(
                            text = "INITIALIZE",
                            onClick = {
                                if (nameInput.isNotBlank()) {
                                    viewModel.addHabit(
                                        name = nameInput,
                                        category = selectedCategory,
                                        energyPoints = 10
                                    )
                                    showAddHabitDialog = false
                                } else {
                                    Toast.makeText(context, "NAME REQUISITE", Toast.LENGTH_SHORT).show()
                                }
                              },
                            backgroundColor = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    if (showCreateCategoryDialog) {
        var newCategoryInput by remember { mutableStateOf("") }
        Dialog(onDismissRequest = { showCreateCategoryDialog = false }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0F172A), RoundedCornerShape(16.dp))
                    .border(2.dp, ElectricBlue, RoundedCornerShape(16.dp))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "CREATE CUSTOM CATEGORY",
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        color = HeavyInk,
                        letterSpacing = 0.5.sp
                    )

                    BrutalistTextField(
                        value = newCategoryInput,
                        onValueChange = { newCategoryInput = it },
                        placeholder = "E.G. STUDY, GAMING, HEALTH"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BrutalistButton(
                            text = "CANCEL",
                            onClick = { showCreateCategoryDialog = false },
                            backgroundColor = SolidWhite,
                            modifier = Modifier.weight(1f)
                        )

                        BrutalistButton(
                            text = "CREATE",
                            onClick = {
                                val trimmed = newCategoryInput.trim().uppercase()
                                if (trimmed.isNotEmpty()) {
                                    viewModel.addCategory(trimmed)
                                    selectedCategory = trimmed
                                    showCreateCategoryDialog = false
                                    Toast.makeText(context, "CATEGORY CREATED", Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context, "ENTER VALID NAME", Toast.LENGTH_SHORT).show()
                                }
                            },
                            backgroundColor = BrutalYellow,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    // --- DIALOG: BACKUP & RESTORE SYSTEM ---
    if (showBackupDialog) {
        Dialog(onDismissRequest = { showBackupDialog = false }) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0F172A), RoundedCornerShape(20.dp))
                    .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(20.dp))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = "DATA BACKUP SYSTEM",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = HeavyInk,
                        letterSpacing = 1.sp
                    )

                    Text(
                        text = "Life Engine utilizes client-side database isolation. Use the tools below to export or restore your protocol configurations safely.",
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = HeavyInk,
                        lineHeight = 16.sp
                    )

                    // EXPORT ACTIONS
                    BrutalistButton(
                        text = "GENERATE BACKUP PROTOCOL",
                        onClick = {
                            try {
                                val rootJson = JSONObject()
                                
                                val habitsArray = JSONArray()
                                habits.forEach { h ->
                                    val hJson = JSONObject()
                                    hJson.put("name", h.name)
                                    hJson.put("category", h.category)
                                    hJson.put("streak", h.streak)
                                    hJson.put("bestStreak", h.bestStreak)
                                    hJson.put("energy", h.energyPoints)
                                    hJson.put("morning", h.isMorningRoutine)
                                    hJson.put("night", h.isNightRoutine)
                                    habitsArray.put(hJson)
                                }
                                rootJson.put("habits", habitsArray)

                                val completionsArray = JSONArray()
                                completions.forEach { c ->
                                    val cJson = JSONObject()
                                    cJson.put("habitName", habits.firstOrNull { it.id == c.habitId }?.name ?: "")
                                    cJson.put("dateString", c.dateString)
                                    completionsArray.put(cJson)
                                }
                                rootJson.put("completions", completionsArray)

                                backupJsonString = rootJson.toString()
                                clipboardManager.setText(AnnotatedString(backupJsonString))
                                Toast.makeText(context, "BACKUP PROTOCOL COPIED TO CLIPBOARD", Toast.LENGTH_LONG).show()
                            } catch (e: Exception) {
                                Toast.makeText(context, "EXPORT FAILURE: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        },
                        backgroundColor = BrutalYellow
                    )

                    if (backupJsonString.isNotEmpty()) {
                        Text(
                            text = "Backup string has been successfully copied to your clipboard. Paste it in a safe document to secure your progress.",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ElectricBlue,
                            lineHeight = 14.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.5.dp)
                            .background(HeavyInk)
                    )

                    // IMPORT PROTOCOLS
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "PASTE PROTOCOL STRING TO RESTORE",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            color = HeavyInk
                        )
                        BrutalistTextField(
                            value = restoreInputString,
                            onValueChange = { restoreInputString = it },
                            placeholder = "PASTE PREVIOUS BACKUP STRING HERE...",
                            singleLine = false,
                            modifier = Modifier.height(80.dp)
                        )
                    }

                    BrutalistButton(
                        text = "RESTORE DATABASE PROTOCOLS",
                        onClick = {
                            if (restoreInputString.isNotBlank()) {
                                try {
                                    val rootJson = JSONObject(restoreInputString)
                                    val habitsArray = rootJson.getJSONArray("habits")
                                    
                                    // Restore habits
                                    for (i in 0 until habitsArray.length()) {
                                        val hJson = habitsArray.getJSONObject(i)
                                        viewModel.addHabit(
                                            name = hJson.getString("name"),
                                            category = hJson.getString("category"),
                                            energyPoints = hJson.optInt("energy", 10),
                                            isMorningRoutine = hJson.optBoolean("morning", false),
                                            isNightRoutine = hJson.optBoolean("night", false)
                                        )
                                    }
                                    Toast.makeText(context, "RESTORE COMPLETED. DATABASE UPDATED.", Toast.LENGTH_LONG).show()
                                    showBackupDialog = false
                                    restoreInputString = ""
                                } catch (e: Exception) {
                                    Toast.makeText(context, "INVALID BACKUP FORMAT: ${e.message}", Toast.LENGTH_LONG).show()
                                }
                            } else {
                                Toast.makeText(context, "PASTE BACKUP STRING FIRST", Toast.LENGTH_SHORT).show()
                            }
                        },
                        backgroundColor = CoralPunch,
                        textColor = SolidWhite
                    )

                    BrutalistButton(
                        text = "DISMISS",
                        onClick = { showBackupDialog = false },
                        backgroundColor = SolidWhite
                    )
                }
            }
        }
    }

    // --- DIALOG: SETTINGS ---
    if (showSettingsDialog) {
        var deleteStep by remember { mutableStateOf("MAIN") }
        var selectedReason by remember { mutableStateOf("") }
        val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current

        Dialog(
            onDismissRequest = { 
                showSettingsDialog = false
                deleteStep = "MAIN" 
            },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                com.example.ui.components.GlassCard(
                    modifier = Modifier
                        .fillMaxWidth(0.86f)
                        .widthIn(max = 330.dp),
                    backgroundColor = Color(0xFF151517),
                    alpha = 0.98f,
                    borderColor = Color.White.copy(alpha = 0.18f),
                    borderWidth = 1.dp,
                    cornerRadius = 24.dp
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        if (deleteStep == "MAIN") {
                            Text(
                                text = "SYSTEM SETTINGS",
                                fontWeight = FontWeight.Black,
                                fontSize = 20.sp,
                                color = HeavyInk,
                                letterSpacing = 1.sp
                            )

                            Text(
                                text = "Configure your core life engine operating system preferences here.",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = MutedGray,
                                lineHeight = 16.sp
                            )

                            // Notification Preferences
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "NOTIFICATION PROTOCOLS 📲",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = HeavyInk
                            )
                            
                            if (!hasGrantedPermission && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                                BrutalistButton(
                                    text = "ENABLE NOTIFICATIONS 📲✨",
                                    onClick = {
                                        permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                    },
                                    backgroundColor = IosBlue,
                                    textColor = Color.White
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(SoftGrayBg, RoundedCornerShape(8.dp))
                                            .border(2.dp, HeavyInk, RoundedCornerShape(8.dp))
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "STATUS: ACTIVE ✅",
                                            fontWeight = FontWeight.Black,
                                            fontSize = 11.sp,
                                            color = HeavyInk
                                        )
                                        Text(
                                            text = "ALERTS ENFORCED 🎯",
                                            fontWeight = FontWeight.Black,
                                            fontSize = 10.sp,
                                            color = ElectricBlue
                                        )
                                    }
                                    
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(modifier = Modifier.weight(1f)) {
                                            BrutalistButton(
                                                text = "QUOTES 💡",
                                                onClick = {
                                                    val guide = DailyGuideEngine.getDailyGuide(context, emptyList())
                                                    NotificationHelper.sendDailyQuoteNotification(context, guide.quote, guide.author)
                                                },
                                                backgroundColor = AnimeNeonYellow,
                                                textColor = Color.White
                                            )
                                        }
                                        Box(modifier = Modifier.weight(1f)) {
                                            BrutalistButton(
                                                text = "CHALLENGES 🏆",
                                                onClick = {
                                                    val guide = DailyGuideEngine.getDailyGuide(context, emptyList())
                                                    NotificationHelper.sendChallengeCompletedNotification(context, guide.challenge)
                                                },
                                                backgroundColor = AnimeNeonCyan,
                                                textColor = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        Spacer(modifier = Modifier.height(4.dp))

                        // TIME ZONE CALIBRATION
                        Text(
                            text = "TIME ZONE PROTOCOL 🌐",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = HeavyInk
                        )

                        val timezoneOptions = listOf(
                            "Asia/Kolkata" to "INDIA (IST) 🇮🇳",
                            "UTC" to "UTC 🌐",
                            "America/New_York" to "NEW YORK (EST) 🇺🇸",
                            "America/Chicago" to "CHICAGO (CST) 🇺🇸",
                            "America/Los_Angeles" to "LOS ANGELES (PST) 🇺🇸",
                            "Europe/London" to "LONDON (GMT) 🇬🇧",
                            "Asia/Singapore" to "SINGAPORE (SGT) 🇸🇬",
                            "Europe/Berlin" to "BERLIN (CET) 🇩🇪",
                            "Asia/Tokyo" to "TOKYO (JST) 🇯🇵"
                        )
                        var expandedTz by remember { mutableStateOf(false) }
                        val currentTimezoneState by viewModel.userTimezone.collectAsStateWithLifecycle()
                        val currentLabel = timezoneOptions.find { it.first == currentTimezoneState }?.second ?: currentTimezoneState

                        Box(modifier = Modifier.fillMaxWidth()) {
                            BrutalistButton(
                                text = "TZ: $currentLabel ▾",
                                onClick = { expandedTz = !expandedTz },
                                backgroundColor = SolidWhite,
                                textColor = HeavyInk,
                                modifier = Modifier.fillMaxWidth()
                            )
                            DropdownMenu(
                                expanded = expandedTz,
                                onDismissRequest = { expandedTz = false },
                                modifier = Modifier
                                    .fillMaxWidth(0.7f)
                                    .background(SolidWhite)
                                    .border(2.dp, HeavyInk)
                            ) {
                                timezoneOptions.forEach { (id, label) ->
                                    DropdownMenuItem(
                                        text = { 
                                            Text(
                                                text = label, 
                                                fontWeight = FontWeight.Bold, 
                                                fontSize = 12.sp,
                                                color = HeavyInk
                                            ) 
                                        },
                                        onClick = {
                                            viewModel.updateTimezone(id)
                                            expandedTz = false
                                        },
                                        modifier = Modifier.background(SolidWhite)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Github Profile Option
                        BrutalistButton(
                            text = "MY GITHUB PROFILE 💻",
                            onClick = {
                                try {
                                    uriHandler.openUri("https://github.com/aakashclg123")
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Could not open profile link", Toast.LENGTH_SHORT).show()
                                }
                            },
                            backgroundColor = ElectricBlue
                        )

                        // Delete All Progress Option (Initiate custom purge step)
                        BrutalistButton(
                            text = "DELETE ALL PROGRESS 💥",
                            onClick = { deleteStep = "CONFIRM_REASON" },
                            backgroundColor = AnimeCoral,
                            textColor = Color.White
                        )

                        // Back option / dismiss
                        BrutalistButton(
                            text = "BACK TO SYSTEM",
                            onClick = { showSettingsDialog = false },
                            backgroundColor = SolidWhite,
                            textColor = HeavyInk
                        )
                    } else if (deleteStep == "CONFIRM_REASON") {
                        Text(
                            text = "⚠️ ATTENTION: PURGE MODE",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = HeavyInk,
                            letterSpacing = 0.5.sp
                        )

                        Text(
                            text = "DISCLAIMER & ATTENTION:\n\nThis process is completely IRREVERSIBLE. Wiping your local Room database will erase all active habits, streak counts, daily records, and mental level statistics forever.",
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            color = HeavyInk,
                            lineHeight = 16.sp
                        )

                        Text(
                            text = "WHY DO YOU WANT TO PURGE DATABASE?",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp,
                            color = MutedGray
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            BrutalistButton(
                                text = "WANT A FRESH CLEAN START 🌱",
                                onClick = { 
                                    selectedReason = "FRESH_START"
                                    deleteStep = "CONFIRM_FINAL"
                                },
                                backgroundColor = SolidWhite,
                                textColor = HeavyInk
                            )
                            BrutalistButton(
                                text = "TESTING SYSTEM CHANNELS 🧪",
                                onClick = { 
                                    selectedReason = "TESTING"
                                    deleteStep = "CONFIRM_FINAL"
                                },
                                backgroundColor = SolidWhite,
                                textColor = HeavyInk
                            )
                            BrutalistButton(
                                text = "TOO MANY DEFUNCT PROTOCOLS ⚠️",
                                onClick = { 
                                    selectedReason = "TOO_MANY_PROTOCOLS"
                                    deleteStep = "CONFIRM_FINAL"
                                },
                                backgroundColor = SolidWhite,
                                textColor = HeavyInk
                            )
                        }

                        BrutalistButton(
                            text = "ABORT PROTOCOL",
                            onClick = { deleteStep = "MAIN" },
                            backgroundColor = BrutalYellow,
                            textColor = Color.Black
                        )
                    } else if (deleteStep == "CONFIRM_FINAL") {
                        Text(
                            text = "🛑 FINAL CRITICAL VERIFICATION",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = HeavyInk,
                            letterSpacing = 0.5.sp
                        )

                        Text(
                            text = "ARE YOU ABSOLUTELY 100% SURE?\n\nThis is a double-stage safety guard to prevent accidental clicks. Once confirmed, your local data is immediately destroyed.",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = HeavyInk,
                            lineHeight = 16.sp
                        )

                        Text(
                            text = "Reason logged: ${selectedReason.replace("_", " ")}",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            color = MutedGray
                        )

                        BrutalistButton(
                            text = "YES, EXECUTE PURGE ⚡💥",
                            onClick = {
                                viewModel.resetAllData()
                                Toast.makeText(context, "SYSTEM DATA PURGE COMPLETED", Toast.LENGTH_LONG).show()
                                showSettingsDialog = false
                                deleteStep = "MAIN"
                            },
                            backgroundColor = AnimeCoral,
                            textColor = Color.White
                        )

                        BrutalistButton(
                            text = "ABORT PURGE (KEEP DATA)",
                            onClick = { deleteStep = "MAIN" },
                            backgroundColor = BrutalYellow,
                            textColor = Color.Black
                        )
                    }
                }
            }
            }
        }
    }
}

data class NavigationTab(
    val id: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val label: String
)
