package com.example.ui

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Dua
import com.example.data.DuaData
import com.example.viewmodel.DuaViewModel

@Composable
fun FeaturedDuaCard(
    dua: Dua,
    onCardClick: () -> Unit,
    onSpeakClick: () -> Unit,
    isCurrentPlaying: Boolean
) {
    val isDark = isSystemInDarkTheme()
    val cardBgColor = if (isDark) Color(0xFF1E2E1F) else Color(0xFFD7E8CD)
    val badgeTextColor = if (isDark) Color(0xFF9FD695) else Color(0xFF3A6931)
    val titleTextColor = if (isDark) Color(0xFFE2E3DC) else Color(0xFF00210A)
    val subTextColor = if (isDark) Color(0xFFC4C8C0) else Color(0xFF3F493E)
    val innerCardBg = if (isDark) Color.Black.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.5f)
    val innerCardBorder = if (isDark) Color.White.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.4f)

    Card(
        onClick = onCardClick,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(1.dp, RoundedCornerShape(28.dp))
            .testTag("featured_dua_card"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = cardBgColor)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Star,
                        contentDescription = "Maanta iyo Ducada",
                        tint = badgeTextColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "MAANTA IYO DUCADA",
                        color = badgeTextColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                }

                FilledIconButton(
                    onClick = {
                        onSpeakClick()
                    },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = if (isCurrentPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        contentColor = if (isCurrentPlaying) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = if (isCurrentPlaying) Icons.Filled.Stop else Icons.Outlined.VolumeUp,
                        contentDescription = if (isCurrentPlaying) "Jooji codka" else "Ku dhawaaq",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = dua.title,
                color = titleTextColor,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (dua.id == 1) "Marka hurdada laga soo kaco" else (dua.subtitle ?: dua.category),
                color = subTextColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(12.dp))
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(innerCardBg, RoundedCornerShape(18.dp))
                    .border(1.dp, innerCardBorder, RoundedCornerShape(18.dp))
                    .padding(14.dp)
            ) {
                Column {
                    Text(
                        text = dua.arabic,
                        color = titleTextColor,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "\"${dua.somali}\"",
                        color = titleTextColor.copy(alpha = 0.85f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        lineHeight = 17.sp
                    )
                }
            }
        }
    }
}

@Composable
fun XisnulMuslimApp(
    viewModel: DuaViewModel,
    onPlayDua: (Dua, Boolean) -> Unit,
    onStopSpeak: () -> Unit
) {
    val context = LocalContext.current
    val filteredDuas by viewModel.filteredDuas.collectAsState()
    val selectedTheme by viewModel.selectedTheme.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val favoritesOnly by viewModel.favoritesOnly.collectAsState()
    val audioOnly by viewModel.audioOnly.collectAsState()
    val favoriteIds by viewModel.favoriteIds.collectAsState()
    val currentDua by viewModel.currentDua.collectAsState()
    val reminderEnabled by viewModel.reminderEnabled.collectAsState()

    // Audio states collected from viewModel
    val isAudioPlaying by viewModel.isAudioPlaying.collectAsState()
    val currentlyPlayingDuaId by viewModel.currentlyPlayingDuaId.collectAsState()

    val toggleSpeak: (Dua) -> Unit = { dua ->
        if (isAudioPlaying && currentlyPlayingDuaId == dua.id) {
            onStopSpeak()
        } else {
            onPlayDua(dua, true)
        }
    }

    var showSettings by remember { mutableStateOf(false) }
    var showReminders by remember { mutableStateOf(false) }

    // Load reminder preferences on launch
    LaunchedEffect(Unit) {
        viewModel.loadReminders(context)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Main App Header (with decorative background banner)
            HeaderSection(
                themeName = selectedTheme,
                onSettingsClick = { 
                    showSettings = !showSettings 
                    showReminders = false
                },
                onThemeChange = { viewModel.setTheme(it) },
                favoritesOnly = favoritesOnly,
                onFavoritesToggle = { viewModel.favoritesOnly.value = !favoritesOnly },
                remindersEnabled = reminderEnabled,
                onRemindersClick = {
                    showReminders = !showReminders
                    showSettings = false
                }
            )

            // Search Bar & Filter chips
            SearchAndFilterSection(
                searchQuery = searchQuery,
                onSearchChange = { viewModel.searchQuery.value = it },
                selectedCategory = selectedCategory,
                onCategorySelect = { viewModel.selectedCategory.value = it },
                audioOnly = audioOnly,
                onAudioOnlyToggle = { viewModel.audioOnly.value = !audioOnly },
                audioCount = DuaData.recordedAudioCount
            )

            // Supplications List
            if (filteredDuas.isEmpty()) {
                EmptyStateSection(
                    favoritesOnly = favoritesOnly,
                    searchQuery = searchQuery,
                    selectedCategory = selectedCategory
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (searchQuery.isEmpty() && selectedCategory == null && !favoritesOnly && !audioOnly) {
                        item {
                            val dailyDua = DuaData.list.firstOrNull { it.id == 1 }
                            if (dailyDua != null) {
                                FeaturedDuaCard(
                                    dua = dailyDua,
                                    onCardClick = { viewModel.currentDuaId.value = dailyDua.id },
                                    onSpeakClick = { toggleSpeak(dailyDua) },
                                    isCurrentPlaying = isAudioPlaying && (currentlyPlayingDuaId == dailyDua.id)
                                )
                            }
                        }
                    }

                    items(filteredDuas, key = { it.id }) { dua ->
                        DuaItemCard(
                            dua = dua,
                            isFavorite = favoriteIds.contains(dua.id),
                            onCardClick = { viewModel.currentDuaId.value = dua.id },
                            onFavoriteClick = { viewModel.toggleFavorite(dua.id) },
                            onSpeakClick = { toggleSpeak(dua) },
                            isCurrentPlaying = isAudioPlaying && (currentlyPlayingDuaId == dua.id)
                        )
                    }
                }
            }
        }

        // Custom Font Settings Panel (Animates in from bottom/right)
        AnimatedVisibility(
            visible = showSettings,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            SettingsPanel(
                viewModel = viewModel,
                onClose = { showSettings = false }
            )
        }

        // Custom Reminders Settings Panel (Animates in from bottom)
        AnimatedVisibility(
            visible = showReminders,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            ReminderPanel(
                viewModel = viewModel,
                onClose = { showReminders = false }
            )
        }

        // Immersive Detail View Overlay (Animates in from bottom full bleed)
        AnimatedVisibility(
            visible = currentDua != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            currentDua?.let { dua ->
                val counterValue by viewModel.activeCounterValue.collectAsState()
                val isFav = favoriteIds.contains(dua.id)
                val arabicSize by viewModel.arabicFontSize.collectAsState()
                val somaliSize by viewModel.somaliFontSize.collectAsState()

                val speechRate by viewModel.speechRate.collectAsState()
                DuaDetailScreen(
                    dua = dua,
                    isFavorite = isFav,
                    counterValue = counterValue,
                    arabicFontSize = arabicSize,
                    somaliFontSize = somaliSize,
                    onBack = {
                        onStopSpeak()
                        viewModel.currentDuaId.value = null
                    },
                    onFavoriteClick = { viewModel.toggleFavorite(dua.id) },
                    onIncrementCounter = { viewModel.decrementCounter(dua.id, dua.defaultRepetitions) },
                    onResetCounter = { viewModel.resetCounter(dua.id) },
                    onPlayDua = { targetDua, isAr ->
                        onPlayDua(targetDua, isAr)
                    },
                    isAudioPlaying = isAudioPlaying && (currentlyPlayingDuaId == dua.id),
                    speechRate = speechRate,
                    onSpeedChange = { rate -> viewModel.speechRate.value = rate },
                    onStopSpeak = {
                        onStopSpeak()
                    }
                )
            }
        }
    }
}

@Composable
fun HeaderSection(
    themeName: String,
    onSettingsClick: () -> Unit,
    onThemeChange: (String) -> Unit,
    favoritesOnly: Boolean,
    onFavoritesToggle: () -> Unit,
    remindersEnabled: Boolean,
    onRemindersClick: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .shadow(4.dp, RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
            .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
    ) {
        // Decorative Hero Image
        Image(
            painter = painterResource(id = R.drawable.img_hero_banner),
            contentDescription = "Hero Islamic geometric banner",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Gradient overlay for visual contrast
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.4f),
                            Color.Black.copy(alpha = 0.75f)
                        )
                    )
                )
        )

        // Contents
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "XISNUL MUSLIM",
                        color = Color(0xFFFFD700), // Gold
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.5.sp,
                        fontFamily = FontFamily.Serif
                    )
                    Text(
                        text = "Ducooyinka & Adkaarta Af-Soomaali",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Reminders toggle bell icon
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                            onRemindersClick()
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                Color.White.copy(alpha = if (remindersEnabled) 0.3f else 0.12f),
                                CircleShape
                            )
                            .testTag("reminders_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (remindersEnabled) Icons.Filled.NotificationsActive else Icons.Outlined.Notifications,
                            contentDescription = "Daily Reminders",
                            tint = if (remindersEnabled) Color(0xFFFFD700) else Color.White
                        )
                    }

                    // Favorites filter toggle
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                            onFavoritesToggle()
                        },
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                Color.White.copy(alpha = if (favoritesOnly) 0.3f else 0.12f),
                                CircleShape
                            )
                            .testTag("favorites_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (favoritesOnly) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Show Bookmarks",
                            tint = if (favoritesOnly) Color(0xFFFF4081) else Color.White
                        )
                    }

                    // Settings toggle
                    IconButton(
                        onClick = onSettingsClick,
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color.White.copy(alpha = 0.12f), CircleShape)
                            .testTag("settings_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Settings and Font sizing",
                            tint = Color.White
                        )
                    }
                }
            }

            // Theme (Aura) Switcher Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Aura (Midabka Appka):",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ThemeCircle(color = Color(0xFF0E7055), isSelected = themeName == "Emerald", onClick = { onThemeChange("Emerald") })
                    ThemeCircle(color = Color(0xFF1E5675), isSelected = themeName == "DeepOcean", onClick = { onThemeChange("DeepOcean") })
                    ThemeCircle(color = Color(0xFF8E5C38), isSelected = themeName == "WarmSand", onClick = { onThemeChange("WarmSand") })
                    ThemeCircle(color = Color(0xFF2F3E46), isSelected = themeName == "DarkSlate", onClick = { onThemeChange("DarkSlate") })
                }
            }
        }
    }
}

@Composable
fun ThemeCircle(
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .background(color, CircleShape)
            .border(
                width = if (isSelected) 2.5.dp else 1.dp,
                color = if (isSelected) Color(0xFFFFD700) else Color.White.copy(alpha = 0.4f),
                shape = CircleShape
            )
            .clickable(onClick = onClick)
    )
}

@Composable
fun SearchAndFilterSection(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    selectedCategory: String?,
    onCategorySelect: (String?) -> Unit,
    audioOnly: Boolean,
    onAudioOnlyToggle: () -> Unit,
    audioCount: Int
) {
    val categories = listOf(
        "Dhamaan" to null,
        "Salaadda & Cibaadada" to "Salaadda & Cibaadada",
        "Subax & Galab" to "Subax & Galab",
        "Walbahaar & Bukaan" to "Walbahaar & Bukaan",
        "Safarka & Dhoofka" to "Safarka & Dhoofka",
        "Cunto & Cabitaan" to "Cunto & Cabitaan",
        "Hurdada & Dharka" to "Hurdada & Dharka",
        "Guri & Qoys" to "Guri & Qoys",
        "Roobka & Dabeysha" to "Roobka & Dabeysha",
        "Xajka & Cumrada" to "Xajka & Cumrada",
        "Guud" to "Ducooyin Guud",
        "Cilmi & Hanuun" to "Cilmi & Hanuun"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Styled Search Field
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_field"),
            placeholder = {
                Text(
                    text = "Raadi duco (Soomaali ama Carabi)...",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                    fontSize = 14.sp
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear search",
                            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Horizontal Category Row
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(end = 16.dp)
        ) {
            item {
                FilterChip(
                    selected = audioOnly,
                    onClick = onAudioOnlyToggle,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Headphones,
                            contentDescription = "Cod dhab ah",
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        Text(
                            text = if (audioCount > 0) "Cod Leh ($audioCount)" else "Cod Leh",
                            fontSize = 12.sp,
                            fontWeight = if (audioOnly) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                        containerColor = MaterialTheme.colorScheme.surface,
                        labelColor = MaterialTheme.colorScheme.primary,
                        iconColor = MaterialTheme.colorScheme.primary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = audioOnly,
                        selectedBorderColor = Color.Transparent,
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("audio_only_chip")
                )
            }
            items(categories) { (label, value) ->
                val isSelected = selectedCategory == value
                FilterChip(
                    selected = isSelected,
                    onClick = { onCategorySelect(value) },
                    label = {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        containerColor = MaterialTheme.colorScheme.surface,
                        labelColor = MaterialTheme.colorScheme.primary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        selectedBorderColor = Color.Transparent,
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }
    }
}

@Composable
fun DuaItemCard(
    dua: Dua,
    isFavorite: Boolean,
    onCardClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onSpeakClick: () -> Unit,
    isCurrentPlaying: Boolean
) {
    val haptic = LocalHapticFeedback.current
    val isDark = isSystemInDarkTheme()

    Card(
        onClick = onCardClick,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(0.5.dp, RoundedCornerShape(24.dp))
            .border(
                width = 1.dp,
                color = if (isDark) MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f) else Color(0xFFDCE5D8),
                shape = RoundedCornerShape(24.dp)
            )
            .testTag("dua_card_${dua.id}"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Circle ID Badge
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = if (isDark) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color(0xFFD7E8CD),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (dua.id >= 1000) (dua.hisnulId ?: dua.id).toString() else dua.id.toString().padStart(2, '0'),
                    color = if (isDark) MaterialTheme.colorScheme.primary else Color(0xFF3A6931),
                    fontWeight = FontWeight.Bold,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    fontFamily = FontFamily.Serif,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Text Info
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                Text(
                    text = dua.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Category badge + recorded MP3 badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = dua.category,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    if (dua.hasRecordedAudio) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier
                                .background(
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = 5.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.GraphicEq,
                                contentDescription = "Cod dhab ah",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = "MP3",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = dua.somali,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Actions Row (Play Audio & Bookmark)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                        onSpeakClick()
                    },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("play_audio_btn_${dua.id}")
                ) {
                    Icon(
                        imageVector = if (isCurrentPlaying) Icons.Filled.Stop else Icons.Outlined.VolumeUp,
                        contentDescription = if (isCurrentPlaying) "Jooji codka" else "Ku dhawaaq",
                        tint = if (isCurrentPlaying) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                    )
                }

                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                        onFavoriteClick()
                    },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Bookmark",
                        tint = if (isFavorite) Color(0xFFFF4081) else MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsPanel(
    viewModel: DuaViewModel,
    onClose: () -> Unit
) {
    val arabicSize by viewModel.arabicFontSize.collectAsState()
    val somaliSize by viewModel.somaliFontSize.collectAsState()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .testTag("settings_panel"),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Nidaaminta Qoraalka",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                IconButton(onClick = onClose) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close Settings")
                }
            }

            Divider(modifier = Modifier.padding(vertical = 12.dp))

            // Arabic text scaling row
            FontSizeScaleRow(
                title = "Xajmiga Qoraalka Carabiga:",
                currentValue = arabicSize.toInt(),
                onDecrease = { viewModel.changeFontSize(isArabic = true, increase = false) },
                onIncrease = { viewModel.changeFontSize(isArabic = true, increase = true) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Somali text scaling row
            FontSizeScaleRow(
                title = "Xajmiga Qoraalka Soomaaliga:",
                currentValue = somaliSize.toInt(),
                onDecrease = { viewModel.changeFontSize(isArabic = false, increase = false) },
                onIncrease = { viewModel.changeFontSize(isArabic = false, increase = true) }
            )
        }
    }
}

@Composable
fun ReminderPanel(
    viewModel: DuaViewModel,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    
    val reminderEnabled by viewModel.reminderEnabled.collectAsState()
    val reminderHour by viewModel.reminderHour.collectAsState()
    val reminderMinute by viewModel.reminderMinute.collectAsState()
    val reminderDuaId by viewModel.reminderDuaId.collectAsState()
    val favoriteIds by viewModel.favoriteIds.collectAsState()
    
    // Fetch all favorite Duas objects
    val favoriteDuas = remember(favoriteIds) {
        DuaData.list.filter { favoriteIds.contains(it.id) }
    }

    val isDark = isSystemInDarkTheme()

    // Permission launcher for Android 13+ notifications
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.updateReminder(context, true, reminderHour, reminderMinute, reminderDuaId)
            Toast.makeText(context, "Ogeysiisyada waa la ogolaaday!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Muu ogolaanin ogeysiisyada. Fadlan ka ogolow Settings-ka.", Toast.LENGTH_LONG).show()
            viewModel.updateReminder(context, false, reminderHour, reminderMinute, reminderDuaId)
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .testTag("reminder_panel"),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .navigationBarsPadding()
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Xasuusiyaha Maalin laha ah",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(onClick = onClose) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close Reminders")
                }
            }

            Divider(modifier = Modifier.padding(vertical = 12.dp))

            // Enable/Disable Switch Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Daar Xasuusinta",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Hel ogeysiis maalinle ah si aad u akhriso adkaarta.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }

                Switch(
                    checked = reminderEnabled,
                    onCheckedChange = { isEnabled ->
                        haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                        if (isEnabled) {
                            // On Android 13+, check and request notification permissions
                            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                                val permission = android.Manifest.permission.POST_NOTIFICATIONS
                                val hasPermission = androidx.core.content.ContextCompat.checkSelfPermission(
                                    context, permission
                                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                                
                                if (!hasPermission) {
                                    permissionLauncher.launch(permission)
                                } else {
                                    viewModel.updateReminder(context, true, reminderHour, reminderMinute, reminderDuaId)
                                }
                            } else {
                                viewModel.updateReminder(context, true, reminderHour, reminderMinute, reminderDuaId)
                            }
                        } else {
                            viewModel.updateReminder(context, false, reminderHour, reminderMinute, reminderDuaId)
                        }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("reminder_switch")
                )
            }

            // If reminder is enabled, show configuration options
            AnimatedVisibility(visible = reminderEnabled) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Time selection row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Waqtiga ogeysiiska:",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                        )

                        Button(
                            onClick = {
                                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                android.app.TimePickerDialog(
                                    context,
                                    { _, selectedHour, selectedMinute ->
                                        viewModel.updateReminder(context, true, selectedHour, selectedMinute, reminderDuaId)
                                    },
                                    reminderHour,
                                    reminderMinute,
                                    false
                                ).show()
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                contentColor = MaterialTheme.colorScheme.primary
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AccessTime,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = formatReminderTime(reminderHour, reminderMinute),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    // Selected Dua selection row
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Duca xasuusinta la socota:",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                        )

                        if (favoriteDuas.isEmpty()) {
                            // Helpful instructions if no bookmarks exist
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (isDark) Color(0xFF1E241E) else Color(0xFFF0F4EF),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .border(
                                        1.dp,
                                        if (isDark) Color.White.copy(alpha = 0.1f) else Color(0xFFDCE5D8),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "Ma jiraan ducooyin aad bookmark-garaysatay. Guud ahaan adkaarta ayaa lagu xasuusin doonaa. Ku darso mid la jecelyahay si aad halkan uga doorato.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                    lineHeight = 16.sp
                                )
                            }
                        } else {
                            // Display horizontal chip list of favorites to pick from
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(vertical = 4.dp)
                            ) {
                                // Default option "All favorites"
                                item {
                                    @OptIn(ExperimentalMaterial3Api::class)
                                    FilterChip(
                                        selected = reminderDuaId == -1,
                                        onClick = {
                                            viewModel.updateReminder(context, true, reminderHour, reminderMinute, -1)
                                        },
                                        label = { Text("Guud ahaan") }
                                    )
                                }

                                items(favoriteDuas) { dua ->
                                    @OptIn(ExperimentalMaterial3Api::class)
                                    FilterChip(
                                        selected = reminderDuaId == dua.id,
                                        onClick = {
                                            viewModel.updateReminder(context, true, reminderHour, reminderMinute, dua.id)
                                        },
                                        label = { Text(dua.title) }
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

// Helper to format time beautifully
private fun formatReminderTime(hour: Int, minute: Int): String {
    val amPm = if (hour < 12) "AM" else "PM"
    val displayHour = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    val displayMinute = minute.toString().padStart(2, '0')
    return "$displayHour:$displayMinute $amPm"
}

@Composable
fun FontSizeScaleRow(
    title: String,
    currentValue: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FilledIconButton(
                onClick = onDecrease,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.size(36.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    contentColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text("-", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            }

            Text(
                text = "${currentValue}sp",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            FilledIconButton(
                onClick = onIncrease,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.size(36.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    contentColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text("+", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            }
        }
    }
}

@Composable
fun EqualizerWaveform(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary
) {
    val infiniteTransition = rememberInfiniteTransition(label = "equalizer")
    
    val height1 by infiniteTransition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 350, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "h1"
    )
    val height2 by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "h2"
    )
    val height3 by infiniteTransition.animateFloat(
        initialValue = 0.10f,
        targetValue = 0.70f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 300, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "h3"
    )
    val height4 by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.90f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 440, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "h4"
    )

    Row(
        modifier = modifier.height(20.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.width(3.dp).fillMaxHeight(height1).background(color, RoundedCornerShape(2.dp)))
        Box(Modifier.width(3.dp).fillMaxHeight(height2).background(color, RoundedCornerShape(2.dp)))
        Box(Modifier.width(3.dp).fillMaxHeight(height3).background(color, RoundedCornerShape(2.dp)))
        Box(Modifier.width(3.dp).fillMaxHeight(height4).background(color, RoundedCornerShape(2.dp)))
    }
}

@Composable
fun DuaDetailScreen(
    dua: Dua,
    isFavorite: Boolean,
    counterValue: Int,
    arabicFontSize: Float,
    somaliFontSize: Float,
    onBack: () -> Unit,
    onFavoriteClick: () -> Unit,
    onIncrementCounter: () -> Unit,
    onResetCounter: () -> Unit,
    onPlayDua: (Dua, Boolean) -> Unit,
    isAudioPlaying: Boolean,
    speechRate: Float,
    onSpeedChange: (Float) -> Unit,
    onStopSpeak: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current
    val displayNumber = if (dua.id >= 1000) (dua.hisnulId ?: dua.id) else dua.id

    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = {
                    Text(
                        text = if (dua.id >= 1000) "Xisnul #$displayNumber" else "Duco $displayNumber",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        fontFamily = FontFamily.Serif
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Ka bogo"
                        )
                    }
                },
                actions = {
                    // Copy action
                    IconButton(onClick = {
                        haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                        val translationLabel = if (dua.id >= 1000) "English" else "Soomaali"
                        val fullText = buildString {
                            append(dua.title)
                            append("\n\nCarabi:\n")
                            append(dua.arabic)
                            append("\n\n$translationLabel:\n")
                            append(dua.somali)
                            if (dua.id < 1000 && !dua.english.isNullOrBlank()) {
                                append("\n\nEnglish:\n")
                                append(dua.english)
                            }
                            if (!dua.reference.isNullOrBlank()) {
                                append("\n\nTixraac: ")
                                append(dua.reference)
                            }
                        }
                        clipboard.setText(AnnotatedString(fullText))
                        android.widget.Toast.makeText(context, "Waa la koobiyeeyay ducada!", android.widget.Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(imageVector = Icons.Outlined.ContentCopy, contentDescription = "Koobiyeey")
                    }

                    // Share action
                    IconButton(onClick = {
                        val translationLabel = if (dua.id >= 1000) "English" else "Soomaali"
                        val shareBody = buildString {
                            append(dua.title)
                            append("\n\nCarabi:\n")
                            append(dua.arabic)
                            append("\n\n$translationLabel:\n")
                            append(dua.somali)
                            if (dua.id < 1000 && !dua.english.isNullOrBlank()) {
                                append("\n\nEnglish:\n")
                                append(dua.english)
                            }
                            if (!dua.reference.isNullOrBlank()) {
                                append("\n\nTixraac: ")
                                append(dua.reference)
                            }
                            append("\n\n- Xisnul Muslim App")
                        }
                        val shareIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_SUBJECT, dua.title)
                            putExtra(Intent.EXTRA_TEXT, shareBody)
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "La wadaag ducada"))
                    }) {
                        Icon(imageVector = Icons.Outlined.Share, contentDescription = "La wadaag")
                    }

                    // Favorite toggle
                    IconButton(onClick = onFavoriteClick) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Bookmark",
                            tint = if (isFavorite) Color(0xFFFF4081) else MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Title Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = dua.title,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Qeybta: ${dua.category}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                    )
                    if (!dua.reference.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = dua.reference,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                        )
                    }
                }
            }

            // Arabic text panel (styled with serif and RTL orientation)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "الْعَرَبِيَّةُ (Carabi)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                        )

                        // Arabic Audio Button (toggles Play/Stop; MP3 if available, TTS fallback otherwise)
                        IconButton(
                            onClick = {
                                if (isAudioPlaying) onStopSpeak() else onPlayDua(dua, true)
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = if (isAudioPlaying) Icons.Filled.Stop else Icons.Outlined.VolumeUp,
                                contentDescription = if (isAudioPlaying) "Jooji codka" else "Ku dhawaaq Carabiga",
                                tint = if (isAudioPlaying) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = dua.arabic,
                        fontSize = arabicFontSize.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        lineHeight = (arabicFontSize * 1.5).sp,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            // Somali text panel
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (dua.id >= 1000) "ENGLISH (Turjumaad)" else "SOOMAALI (Turjumaad)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                        )

                        // Translation TTS Button (toggles Play/Stop)
                        IconButton(
                            onClick = {
                                if (isAudioPlaying) onStopSpeak() else onPlayDua(dua, false)
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = if (isAudioPlaying) Icons.Filled.Stop else Icons.Outlined.VolumeUp,
                                contentDescription = if (isAudioPlaying) "Jooji codka" else "Ku dhawaaq turjumaadda",
                                tint = if (isAudioPlaying) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = dua.somali,
                        fontSize = somaliFontSize.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = (somaliFontSize * 1.5).sp,
                        textAlign = TextAlign.Left,
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Show English reference translation below Somali when both are present
                    if (dua.id < 1000 && !dua.english.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = dua.english,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f)
                        )
                    }
                }
            }

            // Audio Controls & Speed Customization Dashboard
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    // Header of Audio controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.VolumeUp,
                                contentDescription = "Maqalka iyo Codka",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "MAQALKA & CODKA",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (dua.hasRecordedAudio) "Cod dhab ah (MP3)" else "Codka Aaladda (TTS)",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }

                        // Live Equalizer Visualizer when speaking
                        if (isAudioPlaying) {
                            EqualizerWaveform()
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Audio Controls Actions (Play or Stop)
                    if (isAudioPlaying) {
                        // High prominence stop button when speaking
                        Button(
                            onClick = onStopSpeak,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.9f),
                                contentColor = MaterialTheme.colorScheme.onError
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Stop,
                                contentDescription = "Jooji Codka",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Jooji Codka (Stop Audio)",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    } else {
                        // Two options: play arabic or play somali
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { onPlayDua(dua, true) },
                                modifier = Modifier.weight(1f).testTag("play_arabic_btn"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = "Carabi",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (dua.hasRecordedAudio) "Carabi (MP3)" else "Carabi",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            OutlinedButton(
                                onClick = { onPlayDua(dua, false) },
                                modifier = Modifier.weight(1f).testTag("play_translation_btn"),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PlayArrow,
                                    contentDescription = "Turjumaad",
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (dua.id >= 1000) "English" else "Soomaali",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                    Spacer(modifier = Modifier.height(12.dp))

                    // Speech Rate Customizer Control (Speed)
                    Text(
                        text = "Xawaaraha Hadalka (Speech Rate)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val speeds = listOf(
                            0.75f to "0.75x (Aayar)",
                            1.00f to "1.00x (Caadi)",
                            1.25f to "1.25x (Degdeg)"
                        )

                        speeds.forEach { (rate, label) ->
                            val isSelected = speechRate == rate
                            val containerColor = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.06f)
                            }
                            val contentColor = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.primary
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(containerColor)
                                    .clickable { onSpeedChange(rate) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = contentColor
                                )
                            }
                        }
                    }
                }
            }

            // Counter Circle Panel (Highly interactive repetition system)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Ku Celis: ${dua.defaultRepetitions} jeer",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    val ringColor = if (counterValue == 0) Color(0xFF2ECC71) else MaterialTheme.colorScheme.primary
                    val scaleFactor by animateFloatAsState(
                        targetValue = if (counterValue == 0) 1.05f else 1.0f,
                        animationSpec = tween(durationMillis = 300)
                    )

                    // Large circular Clicker Button
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .shadow(2.dp, CircleShape)
                            .background(ringColor.copy(alpha = 0.08f), CircleShape)
                            .border(width = 4.dp, color = ringColor, shape = CircleShape)
                            .clickable {
                                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                onIncrementCounter()
                            }
                            .testTag("counter_clicker_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            if (counterValue == 0) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Done",
                                    tint = Color(0xFF2ECC71),
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = "Waa dhamaaday",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2ECC71)
                                )
                            } else {
                                Text(
                                    text = "$counterValue",
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Ka dhiman",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Reset button
                    if (counterValue < dua.defaultRepetitions) {
                        TextButton(
                            onClick = {
                                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                onResetCounter()
                            },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reset")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Dib u bilaaw tirada", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Text(
                            text = "Taabo goobada si aad u xisaabiso markaad akhrido.",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStateSection(
    favoritesOnly: Boolean,
    searchQuery: String,
    selectedCategory: String?
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (favoritesOnly) Icons.Default.FavoriteBorder else Icons.Default.SearchOff,
                contentDescription = "Lama helin",
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (favoritesOnly) "Ma jiro ducooyin aad calaamadsatay wali." else "Natiijo la'aan",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (favoritesOnly) "Kordhi ducooyinka aad jeceshahay adoo taabanaaya wadnaha ku dhex jira ducada." else "Fadlan isku day ereyo kale ama bedel filter-ka si aad u hesho ducooyinka.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        }
    }
}
