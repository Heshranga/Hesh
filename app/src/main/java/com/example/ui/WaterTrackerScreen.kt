package com.example.ui

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DailyPlanSlot
import com.example.data.WaterSettings
import com.example.viewmodel.WaterViewModel
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaterTrackerScreen(
    viewModel: WaterViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsState(initial = WaterSettings())
    val slots by viewModel.slots.collectAsState(initial = emptyList())
    val uniqueDates by viewModel.uniqueDates.collectAsState(initial = emptyList())
    val selectedDate by viewModel.selectedDate.collectAsState()
    val simulatedNotifs by viewModel.simulatedNotifications.collectAsState()

    var isSinhala by remember { mutableStateOf(false) }
    var currentTab by remember { mutableStateOf(0) } // 0: Today's Plan, 1: Settings, 2: History Log

    // Localization maps
    val labels = if (isSinhala) {
        mapOf(
            "title" to "දිනපතා ජල සැලසුම",
            "subtitle" to "නිරෝගී දිවියක් උදෙසා ජල සැලැස්ම",
            "tab_plan" to "අද සැලැස්ම",
            "tab_settings" to "සැලසුම් සැකසුම්",
            "tab_history" to "ඉතිහාස සටහන්",
            "total_drank" to "මුළු පරිමාව",
            "target" to "ඉලක්කය",
            "remaining" to "ඉතිරි ප්‍රමාණය",
            "add_custom" to "අමතර වීදුරුවක් බොන්න",
            "drank" to "බීවා",
            "skip" to "පසුහරින්න",
            "btn_update" to "සැලැස්ම යාවත්කාලීන කරන්න",
            "recommended" to "බීමට නියමිතයි",
            "actual" to "පානය කළේ",
            "status_pending" to "බලාපොරොත්තුවෙන්",
            "status_drank" to "පානය කළා",
            "status_skipped" to "මඟ හැරියා",
            "sim_notif" to "සිමියුලේට් දැන්වීම් සහ ඇඟවීම්",
            "test_alarm" to "ටෙස්ට් එලාම් එකක් දමන්න",
            "clear_notifs" to "සියල්ල මකන්න",
            "no_notifs" to "නව දැනුම්දීම් නොමැත. නියමිත වේලාවට මෙහි දර්ශනය වේ.",
            "target_input" to "දිනකට පානය කළ යුතු ජල පරිමාව (ml)",
            "cup_input" to "සාමාන්‍ය වීදුරුවක පරිමාව (ml)",
            "day_start" to "අවදි වන වේලාව",
            "day_end" to "නිදාගන්නා වේලාව",
            "meal_skip" to "කෑම වේලාවන් (Water Plan එකෙන් skip කෙරේ)",
            "breakfast" to "උදෑසන ආහාර වේලාව",
            "lunch" to "දහවල් ආහාර වේලාව",
            "dinner" to "රාත්‍රී ආහාර වේලාව",
            "notif_enable" to "දැනුම්දීම් ක්‍රියාත්මක කරන්න (Notifications)",
            "custom_add_success" to "අමතර වතුර වීදුරුවක් සටහන් කරගත්තා!",
            "drank_success" to "නියමිත පරිමාව සම්පූර්ණ කළා!",
            "skip_success" to "මඟ හැරියා! ඉතිරි පරිමාව ඉදිරි වාරවලට එකතු කෙරුණා.",
            "settings_updated" to "සැලසුම යාවත්කාලීන වුණා!",
            "regen_note" to "සටහන: වේලාවන් වෙනස් කළ විට අද දින සැලැස්ම ස්වයංක්‍රීයව අලුතින් සකස් වේ.",
            "empty_slots" to "මෙම දිනය සඳහා කිසිදු සැලැස්මක් සකසා නැත.",
            "ad_hoc" to "අමතර පානයක්"
        )
    } else {
        mapOf(
            "title" to "Daily Water Plan",
            "subtitle" to "Smart Water Tracker & Reminders",
            "tab_plan" to "Today's Plan",
            "tab_settings" to "Configure Plan",
            "tab_history" to "History Log",
            "total_drank" to "Total Drank",
            "target" to "Daily Target",
            "remaining" to "Remaining",
            "add_custom" to "Add Custom Glass",
            "drank" to "Drank",
            "skip" to "Skip",
            "btn_update" to "Update & Regenerate Plan",
            "recommended" to "Recommended",
            "actual" to "Drank Amount",
            "status_pending" to "Pending",
            "status_drank" to "Completed",
            "status_skipped" to "Skipped",
            "sim_notif" to "Notification Simulation",
            "test_alarm" to "Test Reminder Alarm",
            "clear_notifs" to "Clear Logs",
            "no_notifs" to "No new warnings. Timely triggers will appear here.",
            "target_input" to "Target Daily Water Volume (ml)",
            "cup_input" to "Standard Glass Size (ml)",
            "day_start" to "Wakeup Time",
            "day_end" to "Bedtime",
            "meal_skip" to "Meal Durations (Excluded from Plan alarms)",
            "breakfast" to "Breakfast Duration",
            "lunch" to "Lunch Duration",
            "dinner" to "Dinner Duration",
            "notif_enable" to "Enable Local Notification Reminders",
            "custom_add_success" to "Custom drink logged successfully!",
            "drank_success" to "Logged! Subsequent targets adjusted down.",
            "skip_success" to "Skipped! Remaining volume redistributed.",
            "settings_updated" to "Settings updated and daily schedule regenerated!",
            "regen_note" to "Note: Changing settings automatically regenerates today's timeline.",
            "empty_slots" to "No active water schedule for this date.",
            "ad_hoc" to "Ad-Hoc Drink"
        )
    }

    Scaffold(
        topBar = {
            LargeTopAppBar(
                title = {
                    Column {
                        Text(
                            text = labels["title"] ?: "",
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = labels["subtitle"] ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                        )
                    }
                },
                actions = {
                    // Language Switch Button
                    TextButton(
                        onClick = { isSinhala = !isSinhala },
                        colors = ButtonDefaults.textButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                        ),
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Text(
                            text = if (isSinhala) "English" else "සිංහල",
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                colors = TopAppBarDefaults.largeTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Main tabs
            TabRow(
                selectedTabIndex = currentTab,
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    text = { Text(labels["tab_plan"] ?: "", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.WaterDrop, contentDescription = null) }
                )
                Tab(
                    selected = currentTab == 1,
                    onClick = { currentTab = 1 },
                    text = { Text(labels["tab_settings"] ?: "", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) }
                )
                Tab(
                    selected = currentTab == 2,
                    onClick = { currentTab = 2 },
                    text = { Text(labels["tab_history"] ?: "", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.History, contentDescription = null) }
                )
            }

            // Tabs Content
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (currentTab) {
                    0 -> PlanTabContent(
                        viewModel = viewModel,
                        settings = settings,
                        slots = slots,
                        labels = labels,
                        isSinhala = isSinhala,
                        simulatedNotifs = simulatedNotifs,
                        context = context
                    )
                    1 -> SettingsTabContent(
                        viewModel = viewModel,
                        settings = settings,
                        labels = labels,
                        context = context
                    )
                    2 -> HistoryTabContent(
                        viewModel = viewModel,
                        uniqueDates = uniqueDates,
                        selectedDate = selectedDate,
                        labels = labels,
                        isSinhala = isSinhala
                    )
                }
            }
        }
    }
}

@Composable
fun PlanTabContent(
    viewModel: WaterViewModel,
    settings: WaterSettings,
    slots: List<DailyPlanSlot>,
    labels: Map<String, String>,
    isSinhala: Boolean,
    simulatedNotifs: List<String>,
    context: Context
) {
    val totalDrank = slots.filter { it.status == "DRANK" }.sumOf { it.actualVolume }
    val targetVolume = settings.targetVolumeMl
    val remaining = (targetVolume - totalDrank).coerceAtLeast(0)
    val progress = if (targetVolume > 0) totalDrank.toFloat() / targetVolume else 0f

    var showCustomValueDialog by remember { mutableStateOf(false) }
    var customVolumeInput by remember { mutableStateOf("250") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Hydration Progress Banner
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (progress >= 1f) {
                            if (isSinhala) "සුභ පැතුම්! ඔබ අද ඉලක්කය සම්පූර්ණ කළා! 🎉" else "Congratulations! You reached today's target! 🎉"
                        } else {
                            if (isSinhala) "සජලනය පවත්වා ගන්න! 💧" else "Keep yourself hydrated! 💧"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Wave / Hydration circular visualizer
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(140.dp)
                    ) {
                        CircularProgressIndicator(
                            progress = { progress.coerceAtMost(1f) },
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 10.dp,
                            trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$totalDrank",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = " / $targetVolume ml",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                            Text(
                                text = String.format("%.0f%%", progress * 100),
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = labels["target"] ?: "", fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                            Text(text = "$targetVolume ml", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                        Divider(modifier = Modifier
                            .height(30.dp)
                            .width(1.dp), color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.3f))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = labels["remaining"] ?: "", fontSize = 12.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                            Text(text = "$remaining ml", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (remaining > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Quick buttons
                    Button(
                        onClick = { showCustomValueDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(labels["add_custom"] ?: "", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Notification Simulator Station (for easier applets testing!)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                ),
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
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = labels["sim_notif"] ?: "",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        
                        if (simulatedNotifs.isNotEmpty()) {
                            Text(
                                text = labels["clear_notifs"] ?: "",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.clickable {
                                    viewModel.clearSimulatedNotifications()
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (simulatedNotifs.isEmpty()) {
                        Text(
                            text = labels["no_notifs"] ?: "",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f),
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            simulatedNotifs.forEach { notifMsg ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.WaterDrop,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = notifMsg,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Buttons to trigger a test simulation
                    Button(
                        onClick = {
                            val nextPending = slots.find { it.status == "PENDING" }
                            val triggerVol = nextPending?.recommendedVolume ?: settings.standardCupMl
                            val triggerTime = nextPending?.time ?: "12:00"
                            viewModel.addSimulatedNotification(triggerVol, triggerTime)
                            Toast.makeText(context, if (isSinhala) "පරීක්ෂණ දැනුම්දීමක් එකතු කළා!" else "Test warning simulation added!", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.Alarm, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(labels["test_alarm"] ?: "", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Excluded Times Banner (Meals Info)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MealBadge(title = if (isSinhala) "උදෑසන" else "B'fast", time = "${settings.breakfastStartTime}-${settings.breakfastEndTime}")
                MealBadge(title = if (isSinhala) "දහවල්" else "Lunch", time = "${settings.lunchStartTime}-${settings.lunchEndTime}")
                MealBadge(title = if (isSinhala) "රාත්‍රී" else "Dinner", time = "${settings.dinnerStartTime}-${settings.dinnerEndTime}")
            }
        }

        // Daily Schedule Header with Quick Re-generation option
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isSinhala) "අද දවසේ කාලසටහන" else "Today's Timeline",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                IconButton(
                    onClick = {
                        viewModel.regenerateTodayPlan()
                        Toast.makeText(context, if (isSinhala) "කාලසටහන නැවත සකස් කළා!" else "Schedule reset done!", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = "Reset Timeline",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // List of Drink Slots
        if (slots.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = labels["empty_slots"] ?: "",
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                }
            }
        } else {
            items(slots, key = { it.id }) { slot ->
                DrinkSlotCard(
                    slot = slot,
                    viewModel = viewModel,
                    labels = labels,
                    isSinhala = isSinhala,
                    context = context
                )
            }
        }
    }

    // Add ad-hoc Custom Drink Dialog
    if (showCustomValueDialog) {
        AlertDialog(
            onDismissRequest = { showCustomValueDialog = false },
            title = { Text(labels["add_custom"] ?: "", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (isSinhala) "ඔබ පානය කළ ජල පරිමාව සඳහන් කරන්න (ml):" else "Enter the water volume you consumed (in ml):",
                        fontSize = 14.sp
                    )
                    OutlinedTextField(
                        value = customVolumeInput,
                        onValueChange = { customVolumeInput = it.filter { char -> char.isDigit() } },
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Quick volume suggestions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("150", "250", "330", "500").forEach { preset ->
                            Button(
                                onClick = { customVolumeInput = preset },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (customVolumeInput == preset) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (customVolumeInput == preset) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(preset, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val vol = customVolumeInput.toIntOrNull() ?: 250
                        viewModel.addCustomDrink(vol)
                        showCustomValueDialog = false
                        Toast.makeText(context, labels["custom_add_success"], Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text(if (isSinhala) "එකතු කරන්න" else "Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomValueDialog = false }) {
                    Text(if (isSinhala) "අවලංගු කරන්න" else "Cancel")
                }
            }
        )
    }
}

@Composable
fun MealBadge(title: String, time: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.wrapContentSize()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Outlined.NoFood,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(text = title, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text(text = time, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun DrinkSlotCard(
    slot: DailyPlanSlot,
    viewModel: WaterViewModel,
    labels: Map<String, String>,
    isSinhala: Boolean,
    context: Context
) {
    // Current adjust volume before drinking
    var cupVolumeToDrink by remember(slot.recommendedVolume) { mutableStateOf(slot.recommendedVolume) }

    val isPending = slot.status == "PENDING"
    val isDrank = slot.status == "DRANK"
    val isSkipped = slot.status == "SKIPPED"

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isDrank -> Color(0xFFE8F5E9)      // Soft Green
                isSkipped -> Color(0xFFECEFF1)    // Grey
                else -> MaterialTheme.colorScheme.surface // White / Surface
            }
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isPending) 2.dp else 0.dp
        ),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Status icon circle
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isDrank -> Color(0xFF4CAF50).copy(alpha = 0.2f)
                                isSkipped -> Color(0xFF90A4AE).copy(alpha = 0.2f)
                                else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                            }
                        )
                ) {
                    Icon(
                        imageVector = when {
                            isDrank -> Icons.Default.CheckCircle
                            isSkipped -> Icons.Default.Block
                            slot.isCustom -> Icons.Default.LocalCafe
                            else -> Icons.Default.LocalDrink
                        },
                        contentDescription = null,
                        tint = when {
                            isDrank -> Color(0xFF2E7D32)
                            isSkipped -> Color(0xFF546E7A)
                            else -> MaterialTheme.colorScheme.primary
                        },
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Time and Badge
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = slot.time,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSkipped) Color(0xFF78909C) else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        if (slot.isCustom) {
                            Surface(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = labels["ad_hoc"] ?: "",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    
                    Text(
                        text = when {
                            isDrank -> "${labels["status_drank"]}: ${slot.actualVolume} ml"
                            isSkipped -> labels["status_skipped"] ?: ""
                            else -> "${labels["recommended"]}: $cupVolumeToDrink ml"
                        },
                        fontSize = 13.sp,
                        color = if (isSkipped) Color(0xFF78909C) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
            }

            // Interactive Pending state actions
            if (isPending) {
                Spacer(modifier = Modifier.height(14.dp))
                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                Spacer(modifier = Modifier.height(12.dp))

                // Adjustment Section so we can set how much we are drinking!
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isSinhala) "පානය කරන ප්‍රමාණය වෙනස් කරන්න:" else "Adjust volume:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = { cupVolumeToDrink = (cupVolumeToDrink - 50).coerceAtLeast(50) },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            modifier = Modifier.size(32.dp)
                        ) {
                            Text("-", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }

                        Text(
                            text = "$cupVolumeToDrink ml",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        IconButton(
                            onClick = { cupVolumeToDrink += 50 },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            modifier = Modifier.size(32.dp)
                        ) {
                            Text("+", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Action buttons (Drank / Skip)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Skip button
                    OutlinedButton(
                        onClick = {
                            viewModel.markSkipped(context, slot.id)
                            Toast.makeText(context, labels["skip_success"], Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE53935)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(labels["skip"] ?: "", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    // Drank button
                    Button(
                        onClick = {
                            viewModel.markDrank(context, slot.id, cupVolumeToDrink)
                            Toast.makeText(context, labels["drank_success"], Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(labels["drank"] ?: "", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsTabContent(
    viewModel: WaterViewModel,
    settings: WaterSettings,
    labels: Map<String, String>,
    context: Context
) {
    var targetVolInput by remember(settings.targetVolumeMl) { mutableStateOf(settings.targetVolumeMl.toString()) }
    var standardCupInput by remember(settings.standardCupMl) { mutableStateOf(settings.standardCupMl.toString()) }
    
    var dayStartInput by remember(settings.dayStartTime) { mutableStateOf(settings.dayStartTime) }
    var dayEndInput by remember(settings.dayEndTime) { mutableStateOf(settings.dayEndTime) }

    var bStartInput by remember(settings.breakfastStartTime) { mutableStateOf(settings.breakfastStartTime) }
    var bEndInput by remember(settings.breakfastEndTime) { mutableStateOf(settings.breakfastEndTime) }

    var lStartInput by remember(settings.lunchStartTime) { mutableStateOf(settings.lunchStartTime) }
    var lEndInput by remember(settings.lunchEndTime) { mutableStateOf(settings.lunchEndTime) }

    var dStartInput by remember(settings.dinnerStartTime) { mutableStateOf(settings.dinnerStartTime) }
    var dEndInput by remember(settings.dinnerEndTime) { mutableStateOf(settings.dinnerEndTime) }

    var notifyEnabled by remember(settings.notificationEnabled) { mutableStateOf(settings.notificationEnabled) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = labels["tab_settings"] ?: "",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        // Target Volume & Cup Size Cards
        OutlinedTextField(
            value = targetVolInput,
            onValueChange = { targetVolInput = it.filter { c -> c.isDigit() } },
            label = { Text(labels["target_input"] ?: "") },
            leadingIcon = { Icon(Icons.Default.WaterDrop, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = standardCupInput,
            onValueChange = { standardCupInput = it.filter { c -> c.isDigit() } },
            label = { Text(labels["cup_input"] ?: "") },
            leadingIcon = { Icon(Icons.Default.LocalDrink, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

        // Awake/Sleep times
        Text(
            text = if (settings.dayStartTime == dayStartInput) labels["day_start"] ?: "" else "${labels["day_start"]} (Updated)",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = dayStartInput,
                onValueChange = { dayStartInput = it },
                label = { Text(labels["day_start"] ?: "") },
                placeholder = { Text("HH:mm") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
                value = dayEndInput,
                onValueChange = { dayEndInput = it },
                label = { Text(labels["day_end"] ?: "") },
                placeholder = { Text("HH:mm") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

        // Exclusions: Meals Block
        Text(
            text = labels["meal_skip"] ?: "",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.primary
        )

        // Breakfast times
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                labels["breakfast"] ?: "",
                fontSize = 13.sp,
                modifier = Modifier.width(100.dp),
                fontWeight = FontWeight.Medium
            )
            OutlinedTextField(
                value = bStartInput,
                onValueChange = { bStartInput = it },
                placeholder = { Text("Start") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = bEndInput,
                onValueChange = { bEndInput = it },
                placeholder = { Text("End") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        // Lunch times
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                labels["lunch"] ?: "",
                fontSize = 13.sp,
                modifier = Modifier.width(100.dp),
                fontWeight = FontWeight.Medium
            )
            OutlinedTextField(
                value = lStartInput,
                onValueChange = { lStartInput = it },
                placeholder = { Text("Start") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = lEndInput,
                onValueChange = { lEndInput = it },
                placeholder = { Text("End") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        // Dinner times
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                labels["dinner"] ?: "",
                fontSize = 13.sp,
                modifier = Modifier.width(100.dp),
                fontWeight = FontWeight.Medium
            )
            OutlinedTextField(
                value = dStartInput,
                onValueChange = { dStartInput = it },
                placeholder = { Text("Start") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = dEndInput,
                onValueChange = { dEndInput = it },
                placeholder = { Text("End") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

        // Local alert swapper
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(labels["notif_enable"] ?: "", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("AlarmManager push notifications", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            }
            Switch(
                checked = notifyEnabled,
                onCheckedChange = { notifyEnabled = it }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Help notice
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = labels["regen_note"] ?: "",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(12.dp)
            )
        }

        // Submit Button
        Button(
            onClick = {
                val updated = WaterSettings(
                    targetVolumeMl = targetVolInput.toIntOrNull() ?: 2000,
                    standardCupMl = standardCupInput.toIntOrNull() ?: 250,
                    dayStartTime = if (dayStartInput.contains(":")) dayStartInput else "07:00",
                    dayEndTime = if (dayEndInput.contains(":")) dayEndInput else "22:00",
                    breakfastStartTime = if (bStartInput.contains(":")) bStartInput else "08:00",
                    breakfastEndTime = if (bEndInput.contains(":")) bEndInput else "09:00",
                    lunchStartTime = if (lStartInput.contains(":")) lStartInput else "13:00",
                    lunchEndTime = if (lEndInput.contains(":")) lEndInput else "14:00",
                    dinnerStartTime = if (dStartInput.contains(":")) dStartInput else "19:00",
                    dinnerEndTime = if (dEndInput.contains(":")) dEndInput else "20:00",
                    notificationEnabled = notifyEnabled
                )
                viewModel.updateSettings(context, updated, autoRegeneratePlan = true)
                Toast.makeText(context, labels["settings_updated"], Toast.LENGTH_LONG).show()
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Icon(Icons.Default.Save, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(labels["btn_update"] ?: "", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
fun HistoryTabContent(
    viewModel: WaterViewModel,
    uniqueDates: List<String>,
    selectedDate: String,
    labels: Map<String, String>,
    isSinhala: Boolean
) {
    val slots by viewModel.slots.collectAsState(initial = emptyList())
    val totalDrank = slots.filter { it.status == "DRANK" }.sumOf { it.actualVolume }
    val totalCompletedSlots = slots.count { it.status == "DRANK" }
    val totalSkippedSlots = slots.count { it.status == "SKIPPED" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (isSinhala) "පසුගිය දින සටහන්" else "Historical Records",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        // Dropdown or date list select
        Text(
            text = if (isSinhala) "සටහන් බැලීම සදහා දිනයක් තෝරන්න:" else "Select date to view accomplishments:",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )

        // Horizontal List of dates
        if (uniqueDates.isEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isSinhala) "මෙතෙක් සටහන් කිසිවක් නැත." else "No log entries found yet.",
                    fontSize = 13.sp,
                    modifier = Modifier.padding(16.dp),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                uniqueDates.forEach { dateStr ->
                    val isCurrent = dateStr == selectedDate
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (isCurrent) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        onClick = { viewModel.changeSelectedDate(dateStr) },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = dateStr,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "$selectedDate — ${labels["total_drank"]}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = if (isSinhala) "පානය කළ මුළු පරිමාව" else "Value consumed", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = "$totalDrank ml", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }

                    Column {
                        Text(text = if (isSinhala) "බී වාර ගණන" else "Drinks logged", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = "$totalCompletedSlots", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                    }

                    Column {
                        Text(text = if (isSinhala) "මඟ හැරී වාර" else "Skips logged", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = "$totalSkippedSlots", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                    }
                }
            }
        }

        // Checklist summary of selected date from history
        Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

        Text(
            text = if (isSinhala) "එදින සැලැස්මේ විස්තර" else "Day Timeline Log details",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(slots) { slot ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = when (slot.status) {
                                "DRANK" -> Color(0xFFE8F5E9)
                                "SKIPPED" -> Color(0xFFECEFF1)
                                else -> MaterialTheme.colorScheme.surface
                            },
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = when (slot.status) {
                                "DRANK" -> Icons.Default.CheckCircle
                                "SKIPPED" -> Icons.Default.Block
                                else -> Icons.Default.Schedule
                            },
                            contentDescription = null,
                            tint = when (slot.status) {
                                "DRANK" -> Color(0xFF2E7D32)
                                "SKIPPED" -> Color(0xFF546E7A)
                                else -> MaterialTheme.colorScheme.primary
                            }
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(text = slot.time, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }

                    Text(
                        text = when (slot.status) {
                            "DRANK" -> "${slot.actualVolume} ml (${labels["drank"]})"
                            "SKIPPED" -> labels["status_skipped"] ?: ""
                            else -> "${slot.recommendedVolume} ml (${labels["status_pending"]})"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
