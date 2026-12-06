package com.arrihla.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.abs

fun getCategoryIcon(iconName: String): ImageVector {
    return when (iconName) {
        "gift" -> Icons.Rounded.CardGiftcard
        "baby" -> Icons.Rounded.ChildCare
        "ring" -> Icons.Rounded.Favorite
        "heart" -> Icons.Rounded.FavoriteBorder
        "graduation" -> Icons.Rounded.School
        "award" -> Icons.Rounded.WorkspacePremium
        "briefcase" -> Icons.Rounded.WorkOutline
        "trending" -> Icons.Rounded.TrendingUp
        "chart" -> Icons.Rounded.BarChart
        "mosque" -> Icons.Rounded.Mosque
        "book" -> Icons.Rounded.MenuBook
        "home" -> Icons.Rounded.Home
        "car" -> Icons.Rounded.DirectionsCar
        "plane" -> Icons.Rounded.FlightTakeoff
        "shield" -> Icons.Rounded.VerifiedUser
        "trophy" -> Icons.Rounded.EmojiEvents
        "wallet" -> Icons.Rounded.AccountBalanceWallet
        "family" -> Icons.Rounded.Groups
        "smile" -> Icons.Rounded.SentimentSatisfiedAlt
        "sparkle" -> Icons.Rounded.AutoAwesome
        "camera" -> Icons.Rounded.PhotoCamera
        "flag" -> Icons.Rounded.Flag
        "cake" -> Icons.Rounded.Cake
        "settings" -> Icons.Rounded.Build
        else -> Icons.Rounded.StarOutline
    }
}

@Composable
fun AcrylicCard(
    modifier: Modifier = Modifier,
    isDark: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val bg = if (isDark) Color(0xCC162520) else Color(0xC2FFFFFF)
    val borderCol = if (isDark) Color(0x1FFFFFFF) else Color(0xB8FFFFFF)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        shape = RoundedCornerShape(20.dp),
        color = bg,
        border = BorderStroke(1.dp, borderCol),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(14.dp), content = content)
    }
}

@Composable
fun SplashOverlay(onDismiss: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(1300)
        onDismiss()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF1F7460), Color(0xFF144D41), Color(0xFF0C332B))
                )
            )
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
            Surface(
                shape = RoundedCornerShape(32.dp),
                shadowElevation = 14.dp,
                border = BorderStroke(2.dp, Color(0x66F6D37F)),
                modifier = Modifier.size(136.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.app_logo),
                    contentDescription = "আর-রিহলা"
                )
            }
            Spacer(Modifier.height(20.dp))
            Text("আর-রিহলা", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFDFAF2))
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .width(46.dp)
                    .height(2.dp)
                    .background(Color(0xB3F6D37F), CircleShape)
            )
            Text(
                "জীবনের গল্প,
এক জায়গায়",
                fontSize = 16.sp,
                color = Color(0xE0FDFAF2),
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )
        }
    }
}

@Composable
fun ArRihlaMainApp(
    snapshot: AppSnapshot,
    onUpdateSnapshot: (AppSnapshot) -> Unit,
    isDark: Boolean,
    showToast: (String) -> Unit
) {
    val context = LocalContext.current
    var currentTab by remember { mutableIntStateOf(0) }
    var selectedPersonId by remember { mutableStateOf<Long?>(null) }

    var showAddPerson by remember { mutableStateOf(false) }
    var editingPerson by remember { mutableStateOf<PersonItem?>(null) }
    var showAddEventForPersonId by remember { mutableStateOf<Long?>(null) }
    var editingEventPair by remember { mutableStateOf<Pair<Long, EventItem>?>(null) }
    var detailEventPair by remember { mutableStateOf<Pair<Long, EventItem>?>(null) }
    var showAddCategory by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showBackupSheet by remember { mutableStateOf(false) }
    var showPasteRestore by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val allCategories = remember(snapshot.customCategories) {
        BUILTIN_CATEGORIES + snapshot.customCategories
    }
    fun categoryOf(key: String): CategoryDef =
        allCategories.find { it.key == key } ?: BUILTIN_CATEGORIES.last()

    val pageBg = if (isDark) {
        Brush.verticalGradient(listOf(Color(0xFF0B1714), Color(0xFF111C17), Color(0xFF0D1A18)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFE7EFE9), Color(0xFFEFF2E6), Color(0xFFE2ECE9)))
    }

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            WindowsAcrylicBottomBar(
                selectedTab = if (selectedPersonId != null) -1 else currentTab,
                isDark = isDark,
                onSelectTab = { idx ->
                    selectedPersonId = null
                    currentTab = idx
                },
                onAddClick = {
                    val targetPid = selectedPersonId ?: snapshot.people.firstOrNull()?.id
                    if (targetPid == null) {
                        showAddPerson = true
                    } else {
                        showAddEventForPersonId = targetPid
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(pageBg)
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = Pair(selectedPersonId, currentTab),
                transitionSpec = {
                    if (targetState.first != null && initialState.first == null) {
                        (slideInHorizontally(tween(260, easing = FastOutSlowInEasing)) { it / 3 } + fadeIn(tween(220)))
                            .togetherWith(slideOutHorizontally(tween(220)) { -it / 4 } + fadeOut(tween(180)))
                    } else if (targetState.first == null && initialState.first != null) {
                        (slideInHorizontally(tween(260, easing = FastOutSlowInEasing)) { -it / 4 } + fadeIn(tween(220)))
                            .togetherWith(slideOutHorizontally(tween(220)) { it / 3 } + fadeOut(tween(180)))
                    } else {
                        (fadeIn(tween(220)) + slideInVertically(tween(220)) { 18 })
                            .togetherWith(fadeOut(tween(150)))
                    }
                },
                label = "ScreenTransition"
            ) { (personId, tabIndex) ->
                val person = snapshot.people.find { it.id == personId }
                if (person != null) {
                    PersonProfileScreen(
                        person = person,
                        categoryOf = ::categoryOf,
                        isDark = isDark,
                        onBack = { selectedPersonId = null },
                        onTogglePin = {
                            val updated = snapshot.people.map {
                                if (it.id == person.id) it.copy(pinned = !it.pinned) else it
                            }
                            onUpdateSnapshot(snapshot.copy(people = updated))
                            showToast(if (!person.pinned) "প্রোফাইল পিন করা হয়েছে" else "পিন সরানো হয়েছে")
                        },
                        onEditPerson = { editingPerson = person },
                        onDeletePerson = {
                            val updated = snapshot.people.filter { it.id != person.id }
                            selectedPersonId = null
                            onUpdateSnapshot(snapshot.copy(people = updated))
                            showToast("ব্যক্তি মুছে ফেলা হয়েছে")
                        },
                        onShareSummary = {
                            val lines = mutableListOf(
                                "📖 ${person.name}${if (person.relation.isNotBlank()) " (${person.relation})" else ""} — জীবনবৃত্তান্ত",
                                "মোট ইভেন্ট: ${person.events.size.toBn()}টি",
                                "-------------------------"
                            )
                            person.events.sortedBy { it.date }.forEachIndexed { idx, ev ->
                                val cat = categoryOf(ev.category)
                                val (_, durStr, _) = durationFromToday(ev.date)
                                val ref = computeReferenceSpan(person, ev)
                                val refTxt = if (ref != null) " | ${ref.badgeText}" else ""
                                lines.add("${(idx + 1).toBn()}. ${ev.name} [${cat.label}]")
                                lines.add("   তারিখ: ${formatBnDate(parseIsoDate(ev.date))} ($durStr$refTxt)")
                                if (ev.note.isNotBlank()) lines.add("   নোট: ${ev.note}")
                            }
                            lines.add("
— আর-রিহলা অ্যাপ")
                            sharePlainText(context, "${person.name} — জীবনবৃত্তান্ত", lines.joinToString("
"))
                        },
                        onAddEvent = { showAddEventForPersonId = person.id },
                        onOpenEventDetail = { ev -> detailEventPair = person.id to ev }
                    )
                } else {
                    when (tabIndex) {
                        0 -> HomeScreen(
                            snapshot = snapshot,
                            isDark = isDark,
                            onOpenPerson = { selectedPersonId = it },
                            onAddPerson = { showAddPerson = true },
                            onOpenStats = { currentTab = 2 },
                            onOpenSettings = { currentTab = 3 },
                            onOpenEventDetail = { pid, ev -> detailEventPair = pid to ev }
                        )
                        1 -> CalendarScreen(
                            snapshot = snapshot,
                            categoryOf = ::categoryOf,
                            isDark = isDark,
                            onOpenEventDetail = { pid, ev -> detailEventPair = pid to ev }
                        )
                        2 -> StatsScreen(
                            snapshot = snapshot,
                            categoryOf = ::categoryOf,
                            isDark = isDark,
                            onOpenCalendar = { currentTab = 1 },
                            onOpenEventDetail = { pid, ev -> detailEventPair = pid to ev }
                        )
                        else -> SettingsScreen(
                            snapshot = snapshot,
                            isDark = isDark,
                            onChangeTheme = { onUpdateSnapshot(snapshot.copy(theme = it)) },
                            onChangeAccent = { onUpdateSnapshot(snapshot.copy(accent = it)) },
                            onAddCategory = { showAddCategory = true },
                            onOpenPin = { showPinDialog = true },
                            onCopyBackup = {
                                val repo = StorageRepo(context)
                                val json = repo.exportJson(snapshot, pretty = false)
                                copyToClipboard(context, json)
                                showToast("ব্যাকআপ কপি হয়েছে — Notes বা Drive-এ পেস্ট করে রাখুন")
                            },
                            onOpenBackupSheet = { showBackupSheet = true },
                            onOpenAbout = { showAboutDialog = true }
                        )
                    }
                }
            }
        }
    }

    if (showAddPerson || editingPerson != null) {
        PersonFormDialog(
            existing = editingPerson,
            onDismiss = { showAddPerson = false; editingPerson = null },
            onSave = { name, relation ->
                if (editingPerson != null) {
                    val updated = snapshot.people.map {
                        if (it.id == editingPerson!!.id) it.copy(name = name, relation = relation) else it
                    }
                    onUpdateSnapshot(snapshot.copy(people = updated))
                } else {
                    val newId = snapshot.uid + 1001L
                    val newPerson = PersonItem(id = newId, name = name, relation = relation)
                    onUpdateSnapshot(snapshot.copy(people = snapshot.people + newPerson, uid = snapshot.uid + 1))
                    selectedPersonId = newId
                }
                showAddPerson = false
                editingPerson = null
            }
        )
    }

    if (showAddEventForPersonId != null || editingEventPair != null) {
        val initPersonId = editingEventPair?.first ?: showAddEventForPersonId!!
        val existingEv = editingEventPair?.second
        EventFormDialog(
            people = snapshot.people,
            initialPersonId = initPersonId,
            existingEvent = existingEv,
            allCategories = allCategories,
            categoryOf = ::categoryOf,
            onOpenNewCategory = { showAddCategory = true },
            onDismiss = { showAddEventForPersonId = null; editingEventPair = null },
            onSave = { targetPid, name, catKey, iconKey, isoDate, refEventId, note ->
                val newUid = snapshot.uid + 1
                val updatedPeople = snapshot.people.map { p ->
                    if (p.id != targetPid) p
                    else if (existingEv != null) {
                        p.copy(events = p.events.map {
                            if (it.id == existingEv.id) it.copy(
                                name = name, category = catKey, icon = iconKey,
                                date = isoDate, refEventId = refEventId, note = note
                            ) else it
                        })
                    } else {
                        val created = EventItem(
                            id = newUid, name = name, category = catKey, icon = iconKey,
                            date = isoDate, refEventId = refEventId, note = note
                        )
                        p.copy(events = p.events + created)
                    }
                }
                onUpdateSnapshot(snapshot.copy(people = updatedPeople, uid = newUid))
                selectedPersonId = targetPid
                showAddEventForPersonId = null
                editingEventPair = null
            }
        )
    }

    if (detailEventPair != null) {
        val (pid, ev) = detailEventPair!!
        val person = snapshot.people.find { it.id == pid }
        if (person != null) {
            EventDetailDialog(
                person = person,
                event = ev,
                category = categoryOf(ev.category),
                onDismiss = { detailEventPair = null },
                onShare = {
                    val (_, durStr, _) = durationFromToday(ev.date)
                    val ref = computeReferenceSpan(person, ev)
                    val lines = listOfNotNull(
                        ev.name,
                        "ব্যক্তি: ${person.name}",
                        "ক্যাটাগরি: ${categoryOf(ev.category).label}",
                        "তারিখ: ${formatBnDate(parseIsoDate(ev.date))}",
                        if (ref != null) "${ref.detailTitle}: ${ref.detailMain}" else null,
                        "অতিবাহিত: $durStr",
                        if (ev.note.isNotBlank()) "নোট: ${ev.note}" else null,
                        "
— আর-রিহলা অ্যাপ"
                    )
                    sharePlainText(context, ev.name, lines.joinToString("
"))
                },
                onEdit = {
                    detailEventPair = null
                    editingEventPair = pid to ev
                },
                onDelete = {
                    val updated = snapshot.people.map { p ->
                        if (p.id == pid) p.copy(events = p.events.filter { it.id != ev.id }) else p
                    }
                    onUpdateSnapshot(snapshot.copy(people = updated))
                    detailEventPair = null
                    showToast("ইভেন্ট মুছে ফেলা হয়েছে")
                }
            )
        }
    }

    if (showAddCategory) {
        AddCategoryDialog(
            onDismiss = { showAddCategory = false },
            onSave = { label, iconKey, color, bg ->
                val newUid = snapshot.uid + 1
                val cat = CategoryDef("custom_$newUid", label, color, bg, iconKey, isCustom = true)
                onUpdateSnapshot(snapshot.copy(customCategories = snapshot.customCategories + cat, uid = newUid))
                showAddCategory = false
                showToast("নতুন ক্যাটাগরি যোগ হয়েছে")
            }
        )
    }

    if (showPinDialog) {
        PinSetupDialog(
            currentPin = snapshot.pinCode,
            onDismiss = { showPinDialog = false },
            onSavePin = { newPin ->
                onUpdateSnapshot(snapshot.copy(pinCode = newPin))
                showPinDialog = false
                showToast(if (newPin.isBlank()) "অ্যাপ লক বন্ধ করা হয়েছে" else "পিন কোড সেট হয়েছে")
            }
        )
    }

    if (showBackupSheet) {
        AlertDialog(
            onDismissRequest = { showBackupSheet = false },
            title = { Text("ব্যাকআপ ও রিস্টোর", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("আপনার সব তথ্য ফোনে অফলাইনে সংরক্ষিত। নিয়মিত ব্যাকআপ রাখুন।", style = MaterialTheme.typography.bodyMedium)
                    Button(
                        onClick = {
                            val json = StorageRepo(context).exportJson(snapshot, pretty = true)
                            sharePlainText(context, "আর-রিহলা ব্যাকআপ", json)
                            showBackupSheet = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("ব্যাকআপ শেয়ার / সেভ করুন")
                    }
                    OutlinedButton(
                        onClick = {
                            showBackupSheet = false
                            showPasteRestore = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("টেক্সট পেস্ট করে রিস্টোর করুন")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBackupSheet = false }) { Text("বন্ধ করুন") }
            }
        )
    }

    if (showPasteRestore) {
        var pasteTxt by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPasteRestore = false },
            title = { Text("ব্যাকআপ রিস্টোর", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = pasteTxt,
                    onValueChange = { pasteTxt = it },
                    placeholder = { Text("এখানে ব্যাকআপ JSON পেস্ট করুন...") },
                    modifier = Modifier.fillMaxWidth().height(150.dp)
                )
            },
            confirmButton = {
                Button(onClick = {
                    val parsed = StorageRepo(context).parseSnapshot(pasteTxt.trim())
                    if (parsed != null) {
                        onUpdateSnapshot(parsed)
                        showPasteRestore = false
                        showToast("ব্যাকআপ সফলভাবে রিস্টোর হয়েছে")
                    } else {
                        showToast("সঠিক ব্যাকআপ ফরম্যাট নয়")
                    }
                }) { Text("রিস্টোর") }
            },
            dismissButton = {
                TextButton(onClick = { showPasteRestore = false }) { Text("বাতিল") }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("আর-রিহলা (Kotlin Native)", fontWeight = FontWeight.Bold) },
            text = {
                Text("জীবনের গল্প, এক জায়গায়। প্রিয়জনদের জন্মদিন, বিবাহ, সন্তান জন্ম এবং জীবনের যেকোনো দুটি ঘটনার মধ্যকার নিখুঁত সময় ব্যবধান অফলাইনে সংরক্ষণ ও ট্র্যাক করার নেটিভ অ্যান্ড্রয়েড অ্যাপ।")
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) { Text("ঠিক আছে") }
            }
        )
    }
}

@Composable
fun WindowsAcrylicBottomBar(
    selectedTab: Int,
    isDark: Boolean,
    onSelectTab: (Int) -> Unit,
    onAddClick: () -> Unit
) {
    val barBg = if (isDark) Color(0xE6162520) else Color(0xE6FFFFFF)
    val borderCol = if (isDark) Color(0x1FFFFFFF) else Color(0x33175C4E)
    Surface(
        color = barBg,
        border = BorderStroke(1.dp, borderCol),
        shadowElevation = 10.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavTabItem("হোম", Icons.Rounded.Home, selectedTab == 0) { onSelectTab(0) }
            NavTabItem("ক্যালেন্ডার", Icons.Rounded.CalendarMonth, selectedTab == 1) { onSelectTab(1) }

            Surface(
                onClick = onAddClick,
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primary,
                shadowElevation = 6.dp,
                modifier = Modifier.size(50.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Add, contentDescription = "যোগ করুন", tint = Color.White, modifier = Modifier.size(28.dp))
                }
            }

            NavTabItem("পরিসংখ্যান", Icons.Rounded.BarChart, selectedTab == 2) { onSelectTab(2) }
            NavTabItem("সেটিংস", Icons.Rounded.Settings, selectedTab == 3) { onSelectTab(3) }
        }
    }
}

@Composable
fun NavTabItem(label: String, icon: ImageVector, active: Boolean, onClick: () -> Unit) {
    val col = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.58f)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Icon(icon, contentDescription = label, tint = col, modifier = Modifier.size(22.dp))
        Text(label, fontSize = 11.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, color = col)
    }
}

@Composable
fun HomeScreen(
    snapshot: AppSnapshot,
    isDark: Boolean,
    onOpenPerson: (Long) -> Unit,
    onAddPerson: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenEventDetail: (Long, EventItem) -> Unit
) {
    var searchOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    val totalEvents = snapshot.people.sumOf { it.events.size }
    val allEvents = remember(snapshot.people) {
        snapshot.people.flatMap { p -> p.events.map { e -> Triple(p, e, nextAnniversaryDays(e.date)) } }
            .sortedBy { it.third }
    }
    val nextUp = allEvents.firstOrNull()

    val filteredPeople = remember(snapshot.people, query) {
        val sorted = snapshot.people.sortedByDescending { it.pinned }
        if (query.isBlank()) sorted
        else sorted.filter { p ->
            p.name.contains(query, ignoreCase = true) ||
                    p.events.any { it.name.contains(query, ignoreCase = true) || it.note.contains(query, ignoreCase = true) }
        }
    }

    val avatarColors = listOf(
        Color(0xFFDFF2E7) to Color(0xFF175C4E),
        Color(0xFFE6F0E4) to Color(0xFF3E6B48),
        Color(0xFFE3ECFC) to Color(0xFF1D4ED8),
        Color(0xFFFCE7F3) to Color(0xFFBE185D),
        Color(0xFFFEF3C7) to Color(0xFFB45309)
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().statusBarsPadding(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("আর-রিহলা", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        onClick = { searchOpen = !searchOpen; if (!searchOpen) query = "" },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isDark) Color(0xCC162520) else Color(0xD9FFFFFF),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Search, "খুঁজুন", modifier = Modifier.size(19.dp)) }
                    }
                    Surface(
                        onClick = onOpenSettings,
                        shape = RoundedCornerShape(12.dp),
                        color = if (isDark) Color(0xCC162520) else Color(0xD9FFFFFF),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Settings, "সেটিংস", modifier = Modifier.size(19.dp)) }
                    }
                }
            }
        }

        if (searchOpen) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("ব্যক্তি, ইভেন্ট বা নোট খুঁজুন...") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            AcrylicCard(isDark = isDark, onClick = onOpenStats) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Groups, null, tint = Color.White, modifier = Modifier.size(25.dp))
                        }
                        Column {
                            Text("আমার মানুষজন", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text(
                                styledBnText("${snapshot.people.size.toBn()} জন • ${totalEvents.toBn()}টি ইভেন্ট"),
                                fontSize = 13.5.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                            )
                        }
                    }
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                }
            }
        }

        if (nextUp != null) {
            item {
                val (p, ev, daysLeft) = nextUp
                val badgeTxt = if (daysLeft == 0L) "আজ" else "আর ${daysLeft.toBn()} দিন বাকি"
                AcrylicCard(isDark = isDark, onClick = { onOpenEventDetail(p.id, ev) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    if (daysLeft == 0L) "আজকের বিশেষ দিন" else "আসন্ন বিশেষ দিন",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text("${p.name}-এর ${ev.name}", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(
                                styledBnText(formatBnDate(parseIsoDate(ev.date))),
                                fontSize = 12.5.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        ) {
                            Text(
                                styledBnText(badgeTxt),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            Text("ব্যক্তিসমূহ", fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 2.dp))
        }

        if (filteredPeople.isEmpty()) {
            item {
                AcrylicCard(isDark = isDark) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("স্বাগতম", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "আপনার প্রথম ব্যক্তি যোগ করুন এবং তাঁর জীবনের গুরুত্বপূর্ণ ঘটনাগুলো সংরক্ষণ করুন।",
                            textAlign = TextAlign.Center,
                            fontSize = 13.5.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                        )
                    }
                }
            }
        } else {
            itemsIndexed(items = filteredPeople, key = { _, p -> p.id }) { idx, p ->
                val (avBg, avFg) = avatarColors[idx % avatarColors.size]
                val upcomingCnt = p.events.count { nextAnniversaryDays(it.date) <= 90 }
                val meta = if (upcomingCnt > 0) "${upcomingCnt.toBn()}টি আসন্ন ইভেন্ট" else "মোট ${p.events.size.toBn()}টি ইভেন্ট"
                AcrylicCard(isDark = isDark, onClick = { onOpenPerson(p.id) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(13.dp)) {
                            Box(
                                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(avBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(getInitials(p.name), fontSize = 19.sp, fontWeight = FontWeight.Bold, color = avFg)
                            }
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text(p.name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    if (p.pinned) {
                                        Icon(Icons.Rounded.PushPin, null, tint = Color(0xFFD9A036), modifier = Modifier.size(14.dp))
                                    }
                                }
                                Text(
                                    styledBnText("${if (p.relation.isNotBlank()) "${p.relation} • " else ""}$meta"),
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                                )
                            }
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onAddPerson,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Icon(Icons.Rounded.Add, null)
                Spacer(Modifier.width(6.dp))
                Text("নতুন ব্যক্তি যোগ করুন", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

@Composable
fun PersonProfileScreen(
    person: PersonItem,
    categoryOf: (String) -> CategoryDef,
    isDark: Boolean,
    onBack: () -> Unit,
    onTogglePin: () -> Unit,
    onEditPerson: () -> Unit,
    onDeletePerson: () -> Unit,
    onShareSummary: () -> Unit,
    onAddEvent: () -> Unit,
    onOpenEventDetail: (EventItem) -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) }
    val sortedEvents = remember(person.events) { person.events.sortedByDescending { it.date } }
    val ascEvents = remember(person.events) { person.events.sortedBy { it.date } }

    var cmp1 by remember(ascEvents) { mutableStateOf(ascEvents.firstOrNull()?.id) }
    var cmp2 by remember(ascEvents) { mutableStateOf(ascEvents.lastOrNull()?.id) }

    val birthEv = person.events.find { it.category == "birth" || it.name.contains("জন্ম") }
    val birthStr = if (birthEv != null) formatBnDate(parseIsoDate(birthEv.date)) else "যোগ করা হয়নি"
    val ageStr = if (birthEv != null) durationFromToday(birthEv.date).second else "—"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)))
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, "ফিরে যান", tint = Color.White)
                        }
                        Row {
                            IconButton(onClick = onTogglePin) {
                                Icon(Icons.Rounded.PushPin, "পিন", tint = if (person.pinned) Color(0xFFF6D37F) else Color.White)
                            }
                            IconButton(onClick = onShareSummary) {
                                Icon(Icons.Rounded.Description, "সারাংশ", tint = Color.White)
                            }
                            IconButton(onClick = onEditPerson) {
                                Icon(Icons.Rounded.Edit, "এডিট", tint = Color.White)
                            }
                            IconButton(onClick = onDeletePerson) {
                                Icon(Icons.Rounded.DeleteOutline, "মুছুন", tint = Color.White)
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                            .border(2.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(22.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(getInitials(person.name), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(person.name, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(
                        styledBnText("${if (person.relation.isNotBlank()) "${person.relation} • " else ""}মোট ${person.events.size.toBn()}টি ইভেন্ট"),
                        fontSize = 13.5.sp,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    Spacer(Modifier.height(10.dp))
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AcrylicCard(modifier = Modifier.weight(1f), isDark = isDark) {
                    Text("জন্মদিন", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
                    Text(styledBnText(birthStr), fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                }
                AcrylicCard(modifier = Modifier.weight(1f), isDark = isDark) {
                    Text("বর্তমান বয়স", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
                    Text(styledBnText(ageStr), fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            TabRow(
                selectedTabIndex = subTab,
                containerColor = Color.Transparent,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Tab(selected = subTab == 0, onClick = { subTab = 0 }, text = { Text("ইভেন্টসমূহ", fontWeight = FontWeight.Bold) })
                Tab(selected = subTab == 1, onClick = { subTab = 1 }, text = { Text("সময় ব্যবধান", fontWeight = FontWeight.Bold) })
                Tab(selected = subTab == 2, onClick = { subTab = 2 }, text = { Text("পরিসংখ্যান", fontWeight = FontWeight.Bold) })
            }
            Spacer(Modifier.height(12.dp))
        }

        if (subTab == 0) {
            if (sortedEvents.isEmpty()) {
                item {
                    Box(Modifier.padding(horizontal = 16.dp)) {
                        AcrylicCard(isDark = isDark) {
                            Text("এখনো কোনো ইভেন্ট নেই। নিচের বাটনে চাপ দিয়ে যোগ করুন।", modifier = Modifier.padding(8.dp))
                        }
                    }
                }
            } else {
                items(items = sortedEvents, key = { it.id }) { ev ->
                    val cat = categoryOf(ev.category)
                    val (_, durStr, _) = durationFromToday(ev.date)
                    val refInfo = computeReferenceSpan(person, ev)
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp)) {
                        AcrylicCard(isDark = isDark, onClick = { onOpenEventDetail(ev) }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(cat.bg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(getCategoryIcon(ev.icon), null, tint = cat.color, modifier = Modifier.size(22.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ev.name, fontSize = 15.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        styledBnText("${formatBnDate(parseIsoDate(ev.date))} • $durStr"),
                                        fontSize = 12.5.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                                    )
                                    if (refInfo != null) {
                                        Spacer(Modifier.height(5.dp))
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.11f),
                                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            ) {
                                                Icon(Icons.Rounded.Link, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(13.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    text = styledBnText(refInfo.badgeText),
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f))
                            }
                        }
                    }
                }
            }
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    OutlinedButton(onClick = onAddEvent, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Icon(Icons.Rounded.Add, null)
                        Spacer(Modifier.width(6.dp))
                        Text("নতুন ইভেন্ট যোগ করুন", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else if (subTab == 1) {
            item {
                Box(Modifier.padding(horizontal = 16.dp)) {
                    AcrylicCard(isDark = isDark) {
                        Text("দুটি ঘটনার মধ্যকার ব্যবধান", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("যেমন: বিবাহ থেকে সন্তান জন্ম, বা ভর্তি থেকে গ্র্যাজুয়েশন", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
                        Spacer(Modifier.height(10.dp))
                        if (ascEvents.size < 2) {
                            Text("কমপক্ষে ২টি ইভেন্ট থাকলে ব্যবধান হিসাব করা যাবে।", fontSize = 13.5.sp)
                        } else {
                            var exp1 by remember { mutableStateOf(false) }
                            var exp2 by remember { mutableStateOf(false) }
                            val evA = ascEvents.find { it.id == cmp1 } ?: ascEvents.first()
                            val evB = ascEvents.find { it.id == cmp2 } ?: ascEvents.last()

                            Text("প্রথম ঘটনা:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Box {
                                OutlinedButton(onClick = { exp1 = true }, modifier = Modifier.fillMaxWidth()) {
                                    Text("${evA.name} (${formatBnDate(parseIsoDate(evA.date))})")
                                }
                                DropdownMenu(expanded = exp1, onDismissRequest = { exp1 = false }) {
                                    ascEvents.forEach { item ->
                                        DropdownMenuItem(text = { Text(item.name) }, onClick = { cmp1 = item.id; exp1 = false })
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text("দ্বিতীয় ঘটনা:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Box {
                                OutlinedButton(onClick = { exp2 = true }, modifier = Modifier.fillMaxWidth()) {
                                    Text("${evB.name} (${formatBnDate(parseIsoDate(evB.date))})")
                                }
                                DropdownMenu(expanded = exp2, onDismissRequest = { exp2 = false }) {
                                    ascEvents.forEach { item ->
                                        DropdownMenuItem(text = { Text(item.name) }, onClick = { cmp2 = item.id; exp2 = false })
                                    }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            val d1 = parseIsoDate(evA.date)
                            val d2 = parseIsoDate(evB.date)
                            val span = formatPeriodBn(d1, d2)
                            val days = abs(ChronoUnit.DAYS.between(d1, d2))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(14.dp)) {
                                    Text("মধ্যকার সময়কাল", fontSize = 12.sp)
                                    Text(styledBnText(span), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                    Text(styledBnText("মোট ${days.toBn()} দিন"), fontSize = 12.5.sp)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            item {
                val grouped = person.events.groupBy { it.category }
                Box(Modifier.padding(horizontal = 16.dp)) {
                    AcrylicCard(isDark = isDark) {
                        Text(styledBnText("ক্যাটাগরি অনুযায়ী ইভেন্ট (${person.events.size.toBn()}টি)"), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(8.dp))
                        grouped.forEach { (k, list) ->
                            val c = categoryOf(k)
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(Modifier.size(10.dp).clip(CircleShape).background(c.color))
                                    Text(c.label)
                                }
                                Text(styledBnText("${list.size.toBn()}টি"), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalendarScreen(
    snapshot: AppSnapshot,
    categoryOf: (String) -> CategoryDef,
    isDark: Boolean,
    onOpenEventDetail: (Long, EventItem) -> Unit
) {
    var ym by remember { mutableStateOf(YearMonth.now()) }
    var selectedDay by remember { mutableIntStateOf(LocalDate.now().dayOfMonth) }
    val today = LocalDate.now()

    val monthEvents = remember(snapshot.people, ym) {
        snapshot.people.flatMap { p ->
            p.events.mapNotNull { e ->
                val d = parseIsoDate(e.date)
                if (d.monthValue == ym.monthValue) Triple(p, e, d.dayOfMonth) else null
            }
        }
    }
    val dayEvents = monthEvents.filter { it.third == selectedDay }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().statusBarsPadding(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.CalendarMonth, null, tint = MaterialTheme.colorScheme.primary)
                    Text("ক্যালেন্ডার", fontSize = 21.sp, fontWeight = FontWeight.Bold)
                }
                TextButton(onClick = { ym = YearMonth.now(); selectedDay = today.dayOfMonth }) {
                    Text("আজ", fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            AcrylicCard(isDark = isDark) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { ym = ym.minusMonths(1); selectedDay = 1 }) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, null)
                    }
                    Text(styledBnText("${BN_MONTHS[ym.monthValue - 1]} ${ym.year.toBn()}"), fontSize = 17.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = { ym = ym.plusMonths(1); selectedDay = 1 }) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null)
                    }
                }
                val daysOfWeek = listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহ", "শুক্র", "শনি")
                Row(modifier = Modifier.fillMaxWidth()) {
                    daysOfWeek.forEach {
                        Text(it, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                }
                Spacer(Modifier.height(6.dp))
                val firstDayOffset = ym.atDay(1).dayOfWeek.value % 7
                val totalDays = ym.lengthOfMonth()
                val totalCells = ((firstDayOffset + totalDays + 6) / 7) * 7
                for (row in 0 until (totalCells / 7)) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (col in 0 until 7) {
                            val cellIdx = row * 7 + col
                            val dayNum = cellIdx - firstDayOffset + 1
                            if (dayNum in 1..totalDays) {
                                val isSel = dayNum == selectedDay
                                val hasEv = monthEvents.any { it.third == dayNum }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .padding(2.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSel) MaterialTheme.colorScheme.primary else Color.Transparent)
                                        .clickable { selectedDay = dayNum },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            styledBnText(dayNum.toBn()),
                                            color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface,
                                            fontSize = 14.sp
                                        )
                                        if (hasEv) {
                                            Box(
                                                Modifier.size(4.dp).clip(CircleShape)
                                                    .background(if (isSel) Color.White else Color(0xFFD9A036))
                                            )
                                        }
                                    }
                                }
                            } else {
                                Spacer(Modifier.weight(1f).aspectRatio(1f))
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(styledBnText("${selectedDay.toBn()} ${BN_MONTHS[ym.monthValue - 1]}-এর ইভেন্ট"), fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        if (dayEvents.isEmpty()) {
            item {
                AcrylicCard(isDark = isDark) {
                    Text("এই দিনে কোনো ইভেন্ট নেই", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            }
        } else {
            items(items = dayEvents) { (p, ev, _) ->
                val cat = categoryOf(ev.category)
                AcrylicCard(isDark = isDark, onClick = { onOpenEventDetail(p.id, ev) }) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(cat.bg), contentAlignment = Alignment.Center) {
                            Icon(getCategoryIcon(ev.icon), null, tint = cat.color)
                        }
                        Column(Modifier.weight(1f)) {
                            Text("${p.name}-এর ${ev.name}", fontWeight = FontWeight.Bold)
                            Text(styledBnText(formatBnDate(parseIsoDate(ev.date))), fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatsScreen(
    snapshot: AppSnapshot,
    categoryOf: (String) -> CategoryDef,
    isDark: Boolean,
    onOpenCalendar: () -> Unit,
    onOpenEventDetail: (Long, EventItem) -> Unit
) {
    var filterMode by remember { mutableIntStateOf(0) }
    var selectedPid by remember { mutableStateOf(snapshot.people.firstOrNull()?.id) }

    val allEvents = remember(snapshot.people) {
        snapshot.people.flatMap { p -> p.events.map { e -> p to e } }
    }
    val curYear = LocalDate.now().year
    val filtered = when (filterMode) {
        0 -> allEvents.filter { parseIsoDate(it.second.date).year == curYear }
        2 -> allEvents.filter { it.first.id == selectedPid }
        else -> allEvents
    }
    val grouped = filtered.groupBy { it.second.category }.mapValues { it.value.size }.toList().sortedByDescending { it.second }
    val upcoming = allEvents.map { Triple(it.first, it.second, nextAnniversaryDays(it.second.date)) }.sortedBy { it.third }.take(5)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.statusBarsPadding(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.BarChart, null, tint = MaterialTheme.colorScheme.primary)
                Text("পরিসংখ্যান", fontSize = 21.sp, fontWeight = FontWeight.Bold)
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("এই বছর", "সর্বমোট", "ব্যক্তি অনুযায়ী").forEachIndexed { idx, lbl ->
                    FilterChip(
                        selected = filterMode == idx,
                        onClick = { filterMode = idx; if (idx == 2 && selectedPid == null) selectedPid = snapshot.people.firstOrNull()?.id },
                        label = { Text(lbl) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (filterMode == 2 && snapshot.people.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(items = snapshot.people, key = { it.id }) { p ->
                        FilterChip(
                            selected = selectedPid == p.id,
                            onClick = { selectedPid = p.id },
                            label = { Text(p.name) }
                        )
                    }
                }
            }
        }

        item {
            AcrylicCard(isDark = isDark) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Box(modifier = Modifier.size(122.dp), contentAlignment = Alignment.Center) {
                        val total = filtered.size.toFloat()
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            if (total <= 0f) {
                                drawCircle(color = Color.Gray.copy(alpha = 0.2f), style = Stroke(width = 34f))
                            } else {
                                var startAngle = -90f
                                grouped.forEach { (catKey, count) ->
                                    val sweep = (count / total) * 360f
                                    drawArc(
                                        color = categoryOf(catKey).color,
                                        startAngle = startAngle,
                                        sweepAngle = (sweep - 2f).coerceAtLeast(1f),
                                        useCenter = false,
                                        style = Stroke(width = 34f, cap = StrokeCap.Butt),
                                        size = Size(size.width - 34f, size.height - 34f),
                                        topLeft = Offset(17f, 17f)
                                    )
                                    startAngle += sweep
                                }
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(styledBnText(filtered.size.toBn()), fontSize = 24.sp)
                            Text("টি ইভেন্ট", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (grouped.isEmpty()) {
                            Text("কোনো ইভেন্ট নেই", fontSize = 13.sp)
                        } else {
                            grouped.take(5).forEach { (k, cnt) ->
                                val c = categoryOf(k)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Box(Modifier.size(9.dp).clip(CircleShape).background(c.color))
                                        Text(c.label, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Text(styledBnText(cnt.toBn()), fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("আসন্ন ইভেন্ট", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                TextButton(onClick = onOpenCalendar) { Text("দেখুন সব →") }
            }
        }

        items(items = upcoming) { (p, ev, daysLeft) ->
            val cat = categoryOf(ev.category)
            val badge = if (daysLeft == 0L) "আজ" else "আর ${daysLeft.toBn()} দিন বাকি"
            AcrylicCard(isDark = isDark, onClick = { onOpenEventDetail(p.id, ev) }) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                        Box(Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(cat.bg), contentAlignment = Alignment.Center) {
                            Icon(getCategoryIcon(ev.icon), null, tint = cat.color)
                        }
                        Column {
                            Text("${p.name}-এর ${ev.name}", fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(styledBnText(formatBnDayMonth(parseIsoDate(ev.date))), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f))
                        }
                    }
                    Surface(shape = RoundedCornerShape(10.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)) {
                        Text(styledBnText(badge), fontSize = 11.5.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    snapshot: AppSnapshot,
    isDark: Boolean,
    onChangeTheme: (String) -> Unit,
    onChangeAccent: (Int) -> Unit,
    onAddCategory: () -> Unit,
    onOpenPin: () -> Unit,
    onCopyBackup: () -> Unit,
    onOpenBackupSheet: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val totalEvents = snapshot.people.sumOf { it.events.size }
    val totalCats = BUILTIN_CATEGORIES.size + snapshot.customCategories.size

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(modifier = Modifier.statusBarsPadding(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Settings, null, tint = MaterialTheme.colorScheme.primary)
                Text("সেটিংস", fontSize = 21.sp, fontWeight = FontWeight.Bold)
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary)))
                    .padding(18.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("আর-রিহলা", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text(styledBnText("নেটিভ Kotlin সংস্করণ • ৭.০"), fontSize = 12.5.sp, color = Color.White.copy(alpha = 0.85f))
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatChipWhite(snapshot.people.size.toBn(), "ব্যক্তি")
                            StatChipWhite(totalEvents.toBn(), "ইভেন্ট")
                            StatChipWhite(totalCats.toBn(), "ক্যাটাগরি")
                        }
                    }
                    Box(
                        modifier = Modifier.size(50.dp).clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.VerifiedUser, null, tint = Color.White, modifier = Modifier.size(26.dp))
                    }
                }
            }
        }

        item {
            AcrylicCard(isDark = isDark) {
                Text("থিম ও অ্যাকসেন্ট রং", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(
                        Triple("light", "লাইট", Icons.Rounded.LightMode),
                        Triple("dark", "ডার্ক", Icons.Rounded.DarkMode),
                        Triple("system", "সিস্টেম", Icons.Rounded.Contrast)
                    ).forEach { (key, label, ico) ->
                        val active = snapshot.theme == key
                        Surface(
                            onClick = { onChangeTheme(key) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else Color.Transparent,
                            border = BorderStroke(1.5.dp, if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(vertical = 10.dp)) {
                                Icon(ico, null, tint = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                                Spacer(Modifier.height(4.dp))
                                Text(label, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    ACCENT_THEMES.forEachIndexed { idx, acc ->
                        val sel = snapshot.accent == idx
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(acc.primaryLight)
                                .border(if (sel) 2.5.dp else 1.dp, if (sel) Color.White else Color.Transparent, RoundedCornerShape(12.dp))
                                .clickable { onChangeAccent(idx) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (sel) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        item {
            AcrylicCard(isDark = isDark) {
                Text("কাস্টমাইজেশন ও নিরাপত্তা", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                SettingsRowItem("নিজস্ব ক্যাটাগরি যোগ করুন", "নতুন আইকন ও রং দিয়ে ক্যাটাগরি বানান", Icons.Rounded.AddCircleOutline, onClick = onAddCategory)
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                SettingsRowItem(
                    "অ্যাপ লক (পিন কোড)",
                    if (snapshot.pinCode.isNotBlank()) "পিন সুরক্ষা চালু আছে" else "ব্যক্তিগত তথ্য লক করুন",
                    Icons.Rounded.Lock,
                    trailingText = if (snapshot.pinCode.isNotBlank()) "চালু" else "বন্ধ",
                    onClick = onOpenPin
                )
            }
        }

        item {
            AcrylicCard(isDark = isDark) {
                Text("ডেটা ও ব্যাকআপ", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                SettingsRowItem("দ্রুত ব্যাকআপ কপি", "সব তথ্য এক ক্লিকে ক্লিপবোর্ডে কপি করুন", Icons.Rounded.ContentCopy, onClick = onCopyBackup)
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                SettingsRowItem("ফাইল ব্যাকআপ ও রিস্টোর", "JSON শেয়ার বা পুরোনো ব্যাকআপ রিস্টোর করুন", Icons.Rounded.CloudSync, onClick = onOpenBackupSheet)
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                SettingsRowItem("অ্যাপ সম্পর্কে", "আর-রিহলা নেটিভ Kotlin তথ্য", Icons.Rounded.Info, onClick = onOpenAbout)
            }
        }
    }
}

@Composable
fun StatChipWhite(num: String, lbl: String) {
    Surface(shape = RoundedCornerShape(12.dp), color = Color.White.copy(alpha = 0.16f)) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
            Text(styledBnText(num), fontSize = 16.sp, color = Color.White)
            Text(lbl, fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.85f))
        }
    }
}

@Composable
fun SettingsRowItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    trailingText: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            }
            Column {
                Text(title, fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
                Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f))
            }
        }
        if (trailingText != null) {
            Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)) {
                Text(trailingText, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp))
            }
        } else {
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f))
        }
    }
}

@Composable
fun PersonFormDialog(
    existing: PersonItem?,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var relation by remember { mutableStateOf(existing?.relation ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing != null) "ব্যক্তির তথ্য এডিট করুন" else "নতুন ব্যক্তি যোগ করুন", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("ব্যক্তির নাম") }, singleLine = true)
                OutlinedTextField(value = relation, onValueChange = { relation = it }, label = { Text("সম্পর্ক (যেমন: ভাই, বোন, বন্ধু)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(onClick = { if (name.isNotBlank()) onSave(name.trim(), relation.trim()) }) { Text("সংরক্ষণ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বাতিল") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventFormDialog(
    people: List<PersonItem>,
    initialPersonId: Long,
    existingEvent: EventItem?,
    allCategories: List<CategoryDef>,
    categoryOf: (String) -> CategoryDef,
    onOpenNewCategory: () -> Unit,
    onDismiss: () -> Unit,
    onSave: (Long, String, String, String, String, Long?, String) -> Unit
) {
    var selectedPid by remember { mutableLongStateOf(initialPersonId) }
    var evName by remember { mutableStateOf(existingEvent?.name ?: "") }
    var catKey by remember { mutableStateOf(existingEvent?.category ?: "birth") }
    var dateStr by remember { mutableStateOf(existingEvent?.date ?: LocalDate.now().toString()) }
    var refId by remember { mutableStateOf<Long?>(existingEvent?.refEventId) }
    var note by remember { mutableStateOf(existingEvent?.note ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }

    val activePerson = people.find { it.id == selectedPid }
    val otherEvents = (activePerson?.events ?: emptyList()).filter { existingEvent == null || it.id != existingEvent.id }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existingEvent != null) "ইভেন্ট এডিট করুন" else "নতুন ইভেন্ট যোগ করুন", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("ব্যক্তি নির্বাচন করুন", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(items = people, key = { it.id }) { p ->
                        FilterChip(
                            selected = selectedPid == p.id,
                            onClick = { selectedPid = p.id; refId = null },
                            label = { Text(p.name) }
                        )
                    }
                }

                Text("ক্যাটাগরি নির্বাচন করুন", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(items = allCategories, key = { it.key }) { c ->
                        val active = catKey == c.key
                        Surface(
                            onClick = { catKey = c.key },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) c.bg else Color.Transparent,
                            border = BorderStroke(1.5.dp, if (active) c.color else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f))
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Icon(getCategoryIcon(c.icon), null, tint = c.color, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.height(3.dp))
                                Text(c.label, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    item {
                        Surface(
                            onClick = onOpenNewCategory,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Icon(Icons.Rounded.Add, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.height(3.dp))
                                Text("নতুন", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = evName,
                    onValueChange = { evName = it },
                    label = { Text("ইভেন্টের নাম") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedButton(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.CalendarToday, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(styledBnText("তারিখ: ${formatBnDate(parseIsoDate(dateStr))}"))
                }

                if (otherEvents.isNotEmpty()) {
                    var refExpanded by remember { mutableStateOf(false) }
                    val selectedRefEv = otherEvents.find { it.id == refId }
                    Text("কোন ঘটনার সাপেক্ষে সময় হিসাব দেখাবে?", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Box {
                        OutlinedButton(onClick = { refExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = selectedRefEv?.name ?: "স্বয়ংক্রিয় (জন্মদিন থাকলে জন্ম থেকে বয়স)",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        DropdownMenu(expanded = refExpanded, onDismissRequest = { refExpanded = false }) {
                            DropdownMenuItem(
                                text = { Text("স্বয়ংক্রিয় (জন্মদিন থাকলে জন্ম থেকে)") },
                                onClick = { refId = null; refExpanded = false }
                            )
                            otherEvents.forEach { oe ->
                                DropdownMenuItem(
                                    text = { Text("${oe.name} (${formatBnDate(parseIsoDate(oe.date))})") },
                                    onClick = { refId = oe.id; refExpanded = false }
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("নোট (ঐচ্ছিক)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                if (evName.isNotBlank()) {
                    val cat = categoryOf(catKey)
                    onSave(selectedPid, evName.trim(), catKey, cat.icon, dateStr, refId, note.trim())
                }
            }) { Text("সংরক্ষণ করুন") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বাতিল") } }
    )

    if (showDatePicker) {
        val initMillis = parseIsoDate(dateStr).toEpochDay() * 86400000L
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { ms ->
                        val picked = LocalDate.ofEpochDay(ms / 86400000L)
                        dateStr = picked.format(DateTimeFormatter.ISO_LOCAL_DATE)
                    }
                    showDatePicker = false
                }) { Text("ঠিক আছে") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("বাতিল") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
fun EventDetailDialog(
    person: PersonItem,
    event: EventItem,
    category: CategoryDef,
    onDismiss: () -> Unit,
    onShare: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val (isFuture, durText, totalDays) = durationFromToday(event.date)
    val refInfo = computeReferenceSpan(person, event)
    val nextAnniv = nextAnniversaryDays(event.date)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(category.bg), contentAlignment = Alignment.Center) {
                    Icon(getCategoryIcon(event.icon), null, tint = category.color)
                }
                Column {
                    Text(event.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(styledBnText("${person.name} • ${formatBnDate(parseIsoDate(event.date))}"), fontSize = 12.5.sp)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), modifier = Modifier.fillMaxWidth()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(12.dp)) {
                        Text(if (isFuture) "বাকি সময়" else "আজ অবধি অতিবাহিত", fontSize = 12.sp)
                        Text(styledBnText(durText), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(styledBnText("মোট ${totalDays.toBn()} দিন"), fontSize = 12.sp)
                    }
                }
                if (refInfo != null) {
                    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f), modifier = Modifier.fillMaxWidth()) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(12.dp)) {
                            Text(refInfo.detailTitle, fontSize = 12.sp)
                            Text(styledBnText(refInfo.detailMain), fontSize = 17.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            Text(styledBnText("মোট ${refInfo.totalDays.toBn()} দিন"), fontSize = 12.sp)
                        }
                    }
                }
                if (!isFuture) {
                    val annivStr = if (nextAnniv == 0L) "আজ" else "আর ${nextAnniv.toBn()} দিন বাকি"
                    Text(styledBnText("পরবর্তী বার্ষিকী: $annivStr"), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                if (event.note.isNotBlank()) {
                    Text("নোট: ${event.note}", fontSize = 13.5.sp)
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(onClick = onShare) { Text("শেয়ার") }
                TextButton(onClick = onEdit) { Text("এডিট") }
                TextButton(onClick = onDelete) { Text("মুছুন", color = MaterialTheme.colorScheme.error) }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বন্ধ") } }
    )
}

@Composable
fun AddCategoryDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Color, Color) -> Unit
) {
    var label by remember { mutableStateOf("") }
    var iconKey by remember { mutableStateOf("star") }
    var colorIdx by remember { mutableIntStateOf(0) }
    val presets = listOf(
        Color(0xFF175C4E) to Color(0xFFE5F3EA),
        Color(0xFF2563EB) to Color(0xFFDBEAFE),
        Color(0xFF9333EA) to Color(0xFFF3E8FF),
        Color(0xFFEC4899) to Color(0xFFFCE7F3),
        Color(0xFFD97706) to Color(0xFFFEF3C7),
        Color(0xFFDC2626) to Color(0xFFFEE2E2)
    )
    val icons = listOf("star", "baby", "heart", "briefcase", "car", "camera", "book", "mosque", "graduation", "ring", "trophy", "gift")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("নতুন ক্যাটাগরি যোগ করুন", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("ক্যাটাগরির নাম") }, singleLine = true)
                Text("আইকন নির্বাচন করুন", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(items = icons) { ik ->
                        val sel = iconKey == ik
                        Surface(
                            onClick = { iconKey = ik },
                            shape = RoundedCornerShape(10.dp),
                            color = if (sel) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Transparent,
                            border = BorderStroke(1.dp, if (sel) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.3f)),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) { Icon(getCategoryIcon(ik), null, modifier = Modifier.size(20.dp)) }
                        }
                    }
                }
                Text("রং নির্বাচন করুন", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    presets.forEachIndexed { idx, (fg, _) ->
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(fg)
                                .border(if (colorIdx == idx) 2.5.dp else 0.dp, Color.Black, CircleShape)
                                .clickable { colorIdx = idx }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (label.isNotBlank()) {
                    val (fg, bg) = presets[colorIdx]
                    onSave(label.trim(), iconKey, fg, bg)
                }
            }) { Text("সংরক্ষণ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বাতিল") } }
    )
}

@Composable
fun PinSetupDialog(
    currentPin: String,
    onDismiss: () -> Unit,
    onSavePin: (String) -> Unit
) {
    var pin by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("অ্যাপ লক (পিন কোড)", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(styledBnText("৪ সংখ্যার ইংরেজি পিন কোড লিখুন:"), fontSize = 13.sp)
                OutlinedTextField(
                    value = pin,
                    onValueChange = { if (it.length <= 4 && it.all { c -> c.isDigit() }) pin = it },
                    placeholder = { Text("1234") },
                    singleLine = true
                )
                if (currentPin.isNotBlank()) {
                    TextButton(onClick = { onSavePin("") }) {
                        Text("পিন লক বন্ধ করুন", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { if (pin.length == 4) onSavePin(pin) }) { Text("সেট করুন") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বাতিল") } }
    )
}

@Composable
fun PinUnlockScreen(expectedPin: String, onUnlocked: () -> Unit, onWrongPin: () -> Unit) {
    var entered by remember { mutableStateOf("") }
    Box(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
            Icon(Icons.Rounded.Lock, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(44.dp))
            Spacer(Modifier.height(12.dp))
            Text("পিন কোড দিন", fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                repeat(4) { i ->
                    Box(
                        modifier = Modifier
                            .size(15.dp)
                            .clip(CircleShape)
                            .background(if (i < entered.length) MaterialTheme.colorScheme.primary else Color.Transparent)
                            .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("", "0", "⌫"))
            rows.forEach { r ->
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                    r.forEach { key ->
                        if (key.isEmpty()) {
                            Spacer(Modifier.size(68.dp))
                        } else {
                            Surface(
                                onClick = {
                                    if (key == "⌫") {
                                        if (entered.isNotEmpty()) entered = entered.dropLast(1)
                                    } else if (entered.length < 4) {
                                        entered += key
                                        if (entered.length == 4) {
                                            if (entered == expectedPin) onUnlocked()
                                            else { entered = ""; onWrongPin() }
                                        }
                                    }
                                },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = 3.dp,
                                modifier = Modifier.size(68.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(styledBnText(key.toBnDigits()), fontSize = 24.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

fun copyToClipboard(context: Context, text: String) {
    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cb.setPrimaryClip(ClipData.newPlainText("Ar-Rihla Backup", text))
}

fun sharePlainText(context: Context, title: String, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, title))
}
