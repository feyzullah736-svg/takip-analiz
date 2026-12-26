package com.takipanaliz.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FolderZip
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PersonRemove
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.takipanaliz.app.UiState
import com.takipanaliz.app.data.AccountEntry
import com.takipanaliz.app.data.AnalysisSnapshot
import com.takipanaliz.app.data.MainTab
import com.takipanaliz.app.data.NonFollowerFilter
import com.takipanaliz.app.data.OpenProfileMode
import com.takipanaliz.app.data.SortOption
import com.takipanaliz.app.data.ThemeMode
import com.takipanaliz.app.ui.theme.AlertRed
import com.takipanaliz.app.ui.theme.BrandCoral
import com.takipanaliz.app.ui.theme.BrandPlum
import com.takipanaliz.app.ui.theme.BrandRose
import com.takipanaliz.app.ui.theme.GuardAmber
import com.takipanaliz.app.ui.theme.SuccessGreen
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.absoluteValue

private val TurkishLocale = Locale("tr", "TR")
private val ShortDateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", TurkishLocale)
private val ShortDateTimeFormatter = DateTimeFormatter.ofPattern("d MMM, HH:mm", TurkishLocale)

private val AvatarPalette = listOf(
    Color(0xFFE1306C),
    Color(0xFF833AB4),
    Color(0xFFFF6F61),
    Color(0xFF2D8CFF),
    Color(0xFF1F9D6B),
    Color(0xFFD9822B),
    Color(0xFF6B5B95),
    Color(0xFF00897B)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TakipAnalizScreen(
    state: UiState,
    snackbarHostState: SnackbarHostState,
    onPickZip: () -> Unit,
    onPickJson: () -> Unit,
    onLoadSample: () -> Unit,
    onSelectTab: (MainTab) -> Unit,
    onSelectFilter: (NonFollowerFilter) -> Unit,
    onSelectSort: (SortOption) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenProfile: (String) -> Unit,
    onToggleUnfollowed: (String, Boolean) -> Unit,
    onToggleWhitelist: (String, Boolean) -> Unit,
    onOpenNextInQueue: () -> Unit,
    onSkipQueue: () -> Unit,
    onDismissQueue: () -> Unit,
    onDailyLimitChange: (Int) -> Unit,
    onOpenProfileModeChange: (OpenProfileMode) -> Unit,
    onDailyReminderToggle: (Boolean) -> Unit,
    onRefreshReminderChange: (Int) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onResetDailyCount: () -> Unit,
    onClearAllData: () -> Unit
) {
    var showGuideDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showDailyLimitDialog by remember { mutableStateOf(false) }
    var showImportMenu by remember { mutableStateOf(false) }

    if (showGuideDialog) {
        HowToDownloadDialog(
            onDismiss = { showGuideDialog = false },
            onPickZip = onPickZip
        )
    }

    if (showDailyLimitDialog) {
        DailyLimitDialog(
            currentLimit = state.settings.dailyLimit,
            onDismiss = { showDailyLimitDialog = false },
            onSave = onDailyLimitChange
        )
    }

    if (showSettingsDialog) {
        SettingsDialog(
            settings = state.settings,
            dailyCount = state.dailyCount,
            onDismiss = { showSettingsDialog = false },
            onDailyLimitChange = onDailyLimitChange,
            onOpenProfileModeChange = onOpenProfileModeChange,
            onDailyReminderToggle = onDailyReminderToggle,
            onRefreshReminderChange = onRefreshReminderChange,
            onThemeModeChange = onThemeModeChange,
            onResetDailyCount = onResetDailyCount,
            onClearAllData = onClearAllData
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                title = {
                    Column {
                        Text(
                            text = "Takip Analiz",
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1
                        )
                        state.snapshot?.let { snap ->
                            val subtitle = if (snap.isSample) {
                                "Örnek veri • Gerçek ZIP yükle"
                            } else {
                                "Güncelleme: ${formatMillis(snap.importedAtMillis)}"
                            }
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (snap.isSample) GuardAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                actions = {
                    if (state.snapshot != null) {
                        Box {
                            IconButton(onClick = { showImportMenu = true }) {
                                Icon(
                                    imageVector = Icons.Outlined.UploadFile,
                                    contentDescription = "Veri İçe Aktar"
                                )
                            }
                            DropdownMenu(
                                expanded = showImportMenu,
                                onDismissRequest = { showImportMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("ZIP Dosyası Seç") },
                                    leadingIcon = { Icon(Icons.Outlined.FolderZip, null) },
                                    onClick = {
                                        showImportMenu = false
                                        onPickZip()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("JSON Dosyalarını Seç") },
                                    leadingIcon = { Icon(Icons.Outlined.Description, null) },
                                    onClick = {
                                        showImportMenu = false
                                        onPickJson()
                                    }
                                )
                            }
                        }
                    }
                    IconButton(onClick = { showGuideDialog = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                            contentDescription = "Nasıl İndirilir?"
                        )
                    }
                    IconButton(onClick = { showSettingsDialog = true }) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Ayarlar"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            val showFab = state.snapshot != null &&
                state.selectedTab == MainTab.NON_FOLLOWERS &&
                state.pendingNonFollowersCount > 0 &&
                !state.isImporting
            AnimatedVisibility(visible = showFab, enter = fadeIn(), exit = fadeOut()) {
                ExtendedFloatingActionButton(
                    onClick = onOpenNextInQueue,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    icon = { Icon(Icons.Outlined.PlayArrow, contentDescription = null) },
                    text = {
                        Text(
                            text = "Sıradakini Aç (${state.pendingNonFollowersCount})",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                state.isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                state.snapshot == null -> {
                    OnboardingView(
                        onPickZip = onPickZip,
                        onPickJson = onPickJson,
                        onShowGuide = { showGuideDialog = true },
                        onLoadSample = onLoadSample
                    )
                }
                else -> {
                    DashboardView(
                        state = state,
                        snapshot = state.snapshot,
                        onSelectTab = onSelectTab,
                        onSelectFilter = onSelectFilter,
                        onSelectSort = onSelectSort,
                        onSearchChange = onSearchChange,
                        onOpenProfile = onOpenProfile,
                        onToggleUnfollowed = onToggleUnfollowed,
                        onToggleWhitelist = onToggleWhitelist,
                        onSkipQueue = onSkipQueue,
                        onDismissQueue = onDismissQueue,
                        onPickZip = onPickZip,
                        onEditDailyLimit = { showDailyLimitDialog = true }
                    )
                }
            }

            if (state.isImporting) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.42f))
                        .clickable(enabled = false) {},
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        tonalElevation = 6.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 28.dp, vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator()
                            Text(
                                text = "Arşiv analiz ediliyor…",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Tüm işlem cihazında yapılıyor",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingView(
    onPickZip: () -> Unit,
    onPickJson: () -> Unit,
    onShowGuide: () -> Unit,
    onLoadSample: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Spacer(Modifier.height(8.dp))

        // Hero Gradient Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        listOf(BrandCoral, BrandRose, BrandPlum)
                    )
                )
                .padding(horizontal = 24.dp, vertical = 30.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.22f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Şifresiz • Çevrimdışı • Ban Riski Yok",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White
                        )
                    }
                }

                Text(
                    text = "Seni geri takip etmeyenleri saniyeler içinde bul",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
                Text(
                    text = "Instagram'ın resmi ZIP/JSON verisini içe aktar. " +
                        "Hızlı sıra modu ile güvenli şekilde profilleri açıp yönet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.92f)
                )
            }
        }

        // Primary Import Actions
        Button(
            onClick = onPickZip,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Outlined.FolderZip, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Instagram ZIP Dosyasını Seç",
                style = MaterialTheme.typography.labelLarge
            )
        }

        OutlinedButton(
            onClick = onPickJson,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Outlined.Description, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Text(text = "Ayrı JSON Dosyaları Seç")
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            TextButton(onClick = onShowGuide) {
                Icon(Icons.AutoMirrored.Outlined.HelpOutline, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Nasıl indirilir?")
            }
            TextButton(onClick = onLoadSample) {
                Icon(Icons.Outlined.PlayArrow, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Örnek veriyle dene")
            }
        }

        // Highlights card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                FeatureRow(
                    icon = Icons.Outlined.VerifiedUser,
                    title = "Tam Gizlilik",
                    desc = "Uygulamanın internet izni yoktur. Hiçbir veri telefonundan çıkmaz."
                )
                FeatureRow(
                    icon = Icons.Outlined.PersonRemove,
                    title = "Hızlı Sıra (Sıradakini Aç)",
                    desc = "Profilleri tek tek doğrudan Instagram'da açar, döndüğünde tek dokunuşla işaretlersin."
                )
                FeatureRow(
                    icon = Icons.Outlined.Shield,
                    title = "Korunan Liste & Günlük Limit",
                    desc = "Sevdiğin hesapları koruma altına al, günlük güvenli kota ile kısıtlama riskini önle."
                )
            }
        }
    }
}

@Composable
private fun FeatureRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    desc: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DashboardView(
    state: UiState,
    snapshot: AnalysisSnapshot,
    onSelectTab: (MainTab) -> Unit,
    onSelectFilter: (NonFollowerFilter) -> Unit,
    onSelectSort: (SortOption) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenProfile: (String) -> Unit,
    onToggleUnfollowed: (String, Boolean) -> Unit,
    onToggleWhitelist: (String, Boolean) -> Unit,
    onSkipQueue: () -> Unit,
    onDismissQueue: () -> Unit,
    onPickZip: () -> Unit,
    onEditDailyLimit: () -> Unit
) {
    val items = state.filteredItems
    var sortMenuExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        // Sample banner
        if (snapshot.isSample) {
            item(key = "sample_banner") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = GuardAmber.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, GuardAmber.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Örnek verileri görüntülüyorsun.",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onPickZip, contentPadding = PaddingValues(horizontal = 8.dp)) {
                            Text("ZIP Yükle")
                        }
                    }
                }
            }
        }

        // Stats Summary Cards
        item(key = "stats") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    label = "Takipçi",
                    value = snapshot.followers.size.toString(),
                    accent = MaterialTheme.colorScheme.secondary,
                    onClick = { onSelectTab(MainTab.FANS) }
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    label = "Takip",
                    value = snapshot.following.size.toString(),
                    accent = MaterialTheme.colorScheme.onSurface,
                    onClick = { onSelectTab(MainTab.MUTUALS) }
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    label = "Geri Yok",
                    value = snapshot.nonFollowers.size.toString(),
                    accent = BrandRose,
                    highlighted = state.selectedTab == MainTab.NON_FOLLOWERS,
                    onClick = { onSelectTab(MainTab.NON_FOLLOWERS) }
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    label = "Yeni Çıkan",
                    value = snapshot.lostFollowers.size.toString(),
                    accent = if (snapshot.lostFollowers.isNotEmpty()) GuardAmber else SuccessGreen,
                    highlighted = state.selectedTab == MainTab.NEW_UNFOLLOWERS,
                    onClick = { onSelectTab(MainTab.NEW_UNFOLLOWERS) }
                )
            }
        }

        // Daily Safe Limit Progress Bar
        item(key = "quota") {
            val limit = state.settings.dailyLimit
            val progress = (state.dailyCount.toFloat() / limit.toFloat()).coerceIn(0f, 1f)
            val reachedLimit = state.dailyCount >= limit

            Card(
                onClick = onEditDailyLimit,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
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
                            Text(
                                text = "Bugünkü Çıkarma Hedefi",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "Sayıyı değiştir",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Text(
                            text = "${state.dailyCount} / $limit",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (reachedLimit) AlertRed else MaterialTheme.colorScheme.primary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (reachedLimit) AlertRed else MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round
                    )
                    Text(
                        text = if (reachedLimit) {
                            "Belirlediğin günlük sayıya ulaştın. Değiştirmek için dokun."
                        } else {
                            "Bekleyen ${state.pendingNonFollowersCount} hesap • Sayıyı değiştirmek için dokun"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Active Queue Return Card (shown after tapping "Sıradakini Aç")
        val queueEntry = state.activeQueueEntry
        if (queueEntry != null) {
            item(key = "active_queue") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Son Açılan Profil",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "@${queueEntry.username}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            IconButton(onClick = onDismissQueue, modifier = Modifier.size(32.dp)) {
                                Icon(
                                    Icons.Outlined.Close,
                                    contentDescription = "Kapat",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onToggleUnfollowed(queueEntry.username, true) },
                                modifier = Modifier.weight(1.2f),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Icon(Icons.Outlined.Check, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Çıkarıldı", maxLines = 1)
                            }
                            FilledTonalButton(
                                onClick = { onToggleWhitelist(queueEntry.username, true) },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Icon(Icons.Outlined.Shield, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Koru", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = onSkipQueue,
                                modifier = Modifier.weight(0.9f),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                            ) {
                                Icon(Icons.Outlined.SkipNext, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(2.dp))
                                Text("Geç", maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // Tabs
        item(key = "tabs") {
            Spacer(Modifier.height(6.dp))
            ScrollableTabRow(
                selectedTabIndex = MainTab.entries.indexOf(state.selectedTab),
                containerColor = MaterialTheme.colorScheme.background,
                edgePadding = 12.dp
            ) {
                MainTab.entries.forEach { tab ->
                    val count = when (tab) {
                        MainTab.NON_FOLLOWERS -> snapshot.nonFollowers.size
                        MainTab.NEW_UNFOLLOWERS -> snapshot.lostFollowers.size
                        MainTab.FANS -> snapshot.fans.size
                        MainTab.MUTUALS -> snapshot.mutuals.size
                    }
                    Tab(
                        selected = state.selectedTab == tab,
                        onClick = { onSelectTab(tab) },
                        text = {
                            Text(
                                text = "${tab.label} ($count)",
                                fontWeight = if (state.selectedTab == tab) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1
                            )
                        }
                    )
                }
            }
        }

        // Search + Sort row
        item(key = "search_sort") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Kullanıcı adı ara…") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Temizle")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )

                Box {
                    Surface(
                        onClick = { sortMenuExpanded = true },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.Sort, contentDescription = "Sırala", modifier = Modifier.size(20.dp))
                        }
                    }
                    DropdownMenu(
                        expanded = sortMenuExpanded,
                        onDismissRequest = { sortMenuExpanded = false }
                    ) {
                        SortOption.entries.forEach { opt ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = opt.label,
                                        fontWeight = if (state.sortOption == opt) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                trailingIcon = if (state.sortOption == opt) {
                                    { Icon(Icons.Outlined.Check, null, tint = MaterialTheme.colorScheme.primary) }
                                } else null,
                                onClick = {
                                    sortMenuExpanded = false
                                    onSelectSort(opt)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Filter chips (only for Non-Followers tab)
        if (state.selectedTab == MainTab.NON_FOLLOWERS) {
            item(key = "filter_chips") {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(NonFollowerFilter.entries) { filter ->
                        val count = when (filter) {
                            NonFollowerFilter.PENDING -> state.pendingNonFollowersCount
                            NonFollowerFilter.ALL -> snapshot.nonFollowers.size
                            NonFollowerFilter.UNFOLLOWED -> snapshot.nonFollowers.count { it.username in state.markedUnfollowed }
                            NonFollowerFilter.WHITELIST -> snapshot.nonFollowers.count { it.username in state.whitelist }
                        }
                        FilterChip(
                            selected = state.selectedFilter == filter,
                            onClick = { onSelectFilter(filter) },
                            label = { Text("${filter.label} ($count)") }
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
        }

        // Empty list state
        if (items.isEmpty()) {
            item(key = "empty_list") {
                val emptyMessage = when {
                    state.searchQuery.isNotBlank() -> "\"${state.searchQuery}\" ile eşleşen hesap bulunamadı."
                    state.selectedTab == MainTab.NEW_UNFOLLOWERS && snapshot.previousFollowerUsernames.isEmpty() ->
                        "Karşılaştırma için ileride yeni bir Instagram ZIP dosyası yüklediğinde sonradan takipten çıkanlar burada görünecek."
                    state.selectedTab == MainTab.NEW_UNFOLLOWERS ->
                        "Harika! Önceki yüklemeye göre yeni takipten çıkan yok."
                    state.selectedTab == MainTab.NON_FOLLOWERS && state.selectedFilter == NonFollowerFilter.PENDING ->
                        "Tebrikler! Bekleyen hesap kalmadı."
                    else -> "Bu listede gösterilecek hesap yok."
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp, vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = emptyMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(items, key = { "${state.selectedTab.name}_${it.username}" }) { entry ->
                val isWhitelisted = entry.username in state.whitelist
                val isMarked = entry.username in state.markedUnfollowed
                val isLost = entry.username in snapshot.lostFollowers
                AccountRowCard(
                    entry = entry,
                    isWhitelisted = isWhitelisted,
                    isMarkedUnfollowed = isMarked,
                    isLostFollower = isLost,
                    showActionToggles = state.selectedTab == MainTab.NON_FOLLOWERS ||
                        state.selectedTab == MainTab.NEW_UNFOLLOWERS,
                    onOpenProfile = { onOpenProfile(entry.username) },
                    onToggleUnfollowed = { onToggleUnfollowed(entry.username, false) },
                    onToggleWhitelist = { onToggleWhitelist(entry.username, false) }
                )
            }
        }
    }
}

@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    accent: Color,
    highlighted: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier,
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (highlighted) {
            accent.copy(alpha = 0.12f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(
            width = if (highlighted) 1.5.dp else 1.dp,
            color = if (highlighted) accent.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accent,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AccountRowCard(
    entry: AccountEntry,
    isWhitelisted: Boolean,
    isMarkedUnfollowed: Boolean,
    isLostFollower: Boolean,
    showActionToggles: Boolean,
    onOpenProfile: () -> Unit,
    onToggleUnfollowed: () -> Unit,
    onToggleWhitelist: () -> Unit
) {
    val avatarColor = remember(entry.username) {
        AvatarPalette[entry.username.hashCode().absoluteValue % AvatarPalette.size]
    }
    val initial = entry.username.firstOrNull()?.uppercaseChar()?.toString() ?: "?"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isMarkedUnfollowed) {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpenProfile)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar initial circle
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(avatarColor.copy(alpha = if (isMarkedUnfollowed) 0.45f else 1f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initial,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "@${entry.username}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textDecoration = if (isMarkedUnfollowed) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (isMarkedUnfollowed) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (entry.timestampSeconds > 0L) {
                        Text(
                            text = formatTimestamp(entry.timestampSeconds),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (isLostFollower) {
                        StatusTag(text = "Yeni çıktı", color = GuardAmber)
                    }
                    if (isWhitelisted) {
                        StatusTag(text = "Korunan", color = SuccessGreen)
                    }
                    if (isMarkedUnfollowed) {
                        StatusTag(text = "Çıkarıldı", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            if (showActionToggles) {
                IconButton(
                    onClick = onToggleWhitelist,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = if (isWhitelisted) Icons.Rounded.Shield else Icons.Outlined.Shield,
                        contentDescription = if (isWhitelisted) "Korumayı Kaldır" else "Koru",
                        tint = if (isWhitelisted) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onToggleUnfollowed,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = if (isMarkedUnfollowed) Icons.Rounded.CheckCircle else Icons.Outlined.CheckCircle,
                        contentDescription = if (isMarkedUnfollowed) "Geri Al" else "Çıkarıldı İşaretle",
                        tint = if (isMarkedUnfollowed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            FilledTonalButton(
                onClick = onOpenProfile,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(34.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Text("Aç", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.width(3.dp))
                Icon(Icons.AutoMirrored.Outlined.OpenInNew, null, modifier = Modifier.size(13.dp))
            }
        }
    }
}

@Composable
private fun StatusTag(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = color.copy(alpha = 0.14f)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
    }
}

private fun formatTimestamp(seconds: Long): String {
    return runCatching {
        Instant.ofEpochSecond(seconds)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
            .format(ShortDateFormatter)
    }.getOrDefault("")
}

private fun formatMillis(millis: Long): String {
    if (millis <= 0L) return ""
    return runCatching {
        Instant.ofEpochMilli(millis)
            .atZone(ZoneId.systemDefault())
            .toLocalDateTime()
            .format(ShortDateTimeFormatter)
    }.getOrDefault("")
}
