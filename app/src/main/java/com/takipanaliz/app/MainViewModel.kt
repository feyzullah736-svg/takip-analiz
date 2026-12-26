package com.takipanaliz.app

import android.app.Application
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.takipanaliz.app.data.AccountEntry
import com.takipanaliz.app.data.AnalysisSnapshot
import com.takipanaliz.app.data.AppSettings
import com.takipanaliz.app.data.ImportException
import com.takipanaliz.app.data.InstagramParser
import com.takipanaliz.app.data.LocalStore
import com.takipanaliz.app.data.MainTab
import com.takipanaliz.app.data.NonFollowerFilter
import com.takipanaliz.app.data.OpenProfileMode
import com.takipanaliz.app.data.PersistedData
import com.takipanaliz.app.data.SortOption
import com.takipanaliz.app.data.ThemeMode
import com.takipanaliz.app.worker.ReminderScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

data class UiState(
    val snapshot: AnalysisSnapshot? = null,
    val whitelist: Set<String> = emptySet(),
    val markedUnfollowed: Set<String> = emptySet(),
    val dailyCount: Int = 0,
    val settings: AppSettings = AppSettings(),
    val selectedTab: MainTab = MainTab.NON_FOLLOWERS,
    val selectedFilter: NonFollowerFilter = NonFollowerFilter.PENDING,
    val sortOption: SortOption = SortOption.NEWEST,
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val isImporting: Boolean = false,
    val activeQueueUsername: String? = null,
    val skippedInSession: Set<String> = emptySet()
) {
    val pendingNonFollowersCount: Int
        get() = snapshot?.nonFollowers?.count {
            it.username !in whitelist && it.username !in markedUnfollowed
        } ?: 0

    val lostFollowersEntries: List<AccountEntry>
        get() {
            val snap = snapshot ?: return emptyList()
            val followingByName = snap.following.associateBy { it.username }
            return snap.lostFollowers.map { username ->
                followingByName[username] ?: AccountEntry(username = username)
            }
        }

    val filteredItems: List<AccountEntry>
        get() {
            val snap = snapshot ?: return emptyList()
            val baseList = when (selectedTab) {
                MainTab.NON_FOLLOWERS -> when (selectedFilter) {
                    NonFollowerFilter.PENDING -> snap.nonFollowers.filter {
                        it.username !in whitelist && it.username !in markedUnfollowed
                    }
                    NonFollowerFilter.ALL -> snap.nonFollowers
                    NonFollowerFilter.UNFOLLOWED -> snap.nonFollowers.filter {
                        it.username in markedUnfollowed
                    }
                    NonFollowerFilter.WHITELIST -> snap.nonFollowers.filter {
                        it.username in whitelist
                    }
                }
                MainTab.NEW_UNFOLLOWERS -> lostFollowersEntries
                MainTab.FANS -> snap.fans
                MainTab.MUTUALS -> snap.mutuals
            }

            val query = searchQuery.trim().removePrefix("@").lowercase()
            val searched = if (query.isEmpty()) baseList else baseList.filter {
                it.username.contains(query)
            }

            return when (sortOption) {
                SortOption.NEWEST -> searched.sortedWith(
                    compareByDescending<AccountEntry> { it.timestampSeconds }.thenBy { it.username }
                )
                SortOption.OLDEST -> searched.sortedWith(
                    compareBy<AccountEntry> { if (it.timestampSeconds == 0L) Long.MAX_VALUE else it.timestampSeconds }
                        .thenBy { it.username }
                )
                SortOption.NAME_ASC -> searched.sortedBy { it.username }
                SortOption.NAME_DESC -> searched.sortedByDescending { it.username }
            }
        }

    val activeQueueEntry: AccountEntry?
        get() {
            val name = activeQueueUsername ?: return null
            val snap = snapshot ?: return null
            return snap.following.firstOrNull { it.username == name }
                ?: AccountEntry(username = name)
        }
}

sealed interface UiEvent {
    data class Message(val text: String, val undoUsername: String? = null) : UiEvent
    data class OpenProfile(val username: String) : UiEvent
    data class Error(val text: String) : UiEvent
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val store = LocalStore(application)
    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            val loaded = withContext(Dispatchers.IO) { store.load() }
            _uiState.update {
                it.copy(
                    snapshot = loaded.snapshot,
                    whitelist = loaded.whitelist,
                    markedUnfollowed = loaded.markedUnfollowed,
                    dailyCount = loaded.dailyCount,
                    settings = loaded.settings,
                    isLoading = false
                )
            }
        }
    }

    fun importZip(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isImporting = true) }
            try {
                val context = getApplication<Application>()
                val displayName = resolveDisplayName(uri) ?: "instagram_verisi.zip"
                val parsed = withContext(Dispatchers.IO) {
                    val stream = context.contentResolver.openInputStream(uri)
                        ?: throw ImportException("Seçilen dosya açılamadı.")
                    stream.use { InstagramParser.parseZipStream(it) }
                }
                applyImportResult(parsed.followers, parsed.following, parsed.pendingRequests, displayName)
            } catch (e: ImportException) {
                _uiState.update { it.copy(isImporting = false) }
                _events.emit(UiEvent.Error(e.message ?: "ZIP dosyası okunamadı."))
            } catch (e: Exception) {
                _uiState.update { it.copy(isImporting = false) }
                _events.emit(UiEvent.Error("Dosya işlenirken hata oluştu: ${e.localizedMessage ?: "Bilinmeyen hata"}"))
            }
        }
    }

    fun importJsonFiles(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isImporting = true) }
            try {
                val context = getApplication<Application>()
                val parsed = withContext(Dispatchers.IO) {
                    val namedStreams = uris.mapNotNull { uri ->
                        val name = resolveDisplayName(uri) ?: uri.lastPathSegment ?: "file.json"
                        val stream = context.contentResolver.openInputStream(uri) ?: return@mapNotNull null
                        name to stream
                    }
                    InstagramParser.parseJsonFiles(namedStreams)
                }
                applyImportResult(
                    parsed.followers,
                    parsed.following,
                    parsed.pendingRequests,
                    "${uris.size} JSON dosyası"
                )
            } catch (e: ImportException) {
                _uiState.update { it.copy(isImporting = false) }
                _events.emit(UiEvent.Error(e.message ?: "JSON dosyaları okunamadı."))
            } catch (e: Exception) {
                _uiState.update { it.copy(isImporting = false) }
                _events.emit(UiEvent.Error("JSON okunurken hata oluştu: ${e.localizedMessage ?: "Bilinmeyen hata"}"))
            }
        }
    }

    fun loadSampleData() {
        viewModelScope.launch {
            val sample = InstagramParser.createSampleSnapshot()
            _uiState.update { state ->
                state.copy(
                    snapshot = sample,
                    whitelist = setOf("minimal_dekor"),
                    markedUnfollowed = emptySet(),
                    dailyCount = 0,
                    activeQueueUsername = null,
                    skippedInSession = emptySet(),
                    selectedTab = MainTab.NON_FOLLOWERS,
                    selectedFilter = NonFollowerFilter.PENDING
                )
            }
            persistCurrentState()
            _events.emit(UiEvent.Message("Örnek veri yüklendi. Gerçek ZIP dosyanı istediğin zaman içe aktarabilirsin."))
        }
    }

    private suspend fun applyImportResult(
        followers: List<AccountEntry>,
        following: List<AccountEntry>,
        pending: List<AccountEntry>,
        sourceLabel: String
    ) {
        val prevSnap = _uiState.value.snapshot
        val prevFollowers = if (prevSnap != null && !prevSnap.isSample) {
            prevSnap.followerSet
        } else {
            emptySet()
        }

        val newSnapshot = AnalysisSnapshot(
            followers = followers,
            following = following,
            pendingRequests = pending,
            importedAtMillis = System.currentTimeMillis(),
            sourceLabel = sourceLabel,
            previousFollowerUsernames = prevFollowers,
            isSample = false
        )

        // Clean up markedUnfollowed for accounts that are no longer in `following`
        val stillFollowing = newSnapshot.followingSet
        val updatedMarked = if (prevSnap?.isSample == true) {
            emptySet()
        } else {
            _uiState.value.markedUnfollowed.intersect(stillFollowing)
        }
        val updatedWhitelist = if (prevSnap?.isSample == true) {
            emptySet()
        } else {
            _uiState.value.whitelist
        }

        _uiState.update {
            it.copy(
                snapshot = newSnapshot,
                whitelist = updatedWhitelist,
                markedUnfollowed = updatedMarked,
                isImporting = false,
                activeQueueUsername = null,
                skippedInSession = emptySet(),
                selectedTab = MainTab.NON_FOLLOWERS,
                selectedFilter = NonFollowerFilter.PENDING
            )
        }
        persistCurrentState()

        val lostCount = newSnapshot.lostFollowers.size
        val summary = if (lostCount > 0) {
            "Analiz tamamlandı: ${newSnapshot.nonFollowers.size} kişi geri takip etmiyor ($lostCount yeni çıkan)."
        } else {
            "Analiz tamamlandı: ${newSnapshot.nonFollowers.size} kişi geri takip etmiyor."
        }
        _events.emit(UiEvent.Message(summary))
    }

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun selectFilter(filter: NonFollowerFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun selectSort(sort: SortOption) {
        _uiState.update { it.copy(sortOption = sort) }
    }

    fun updateSearch(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleUnfollowed(username: String, fromQueue: Boolean = false) {
        val current = _uiState.value
        val wasMarked = username in current.markedUnfollowed
        val newMarked = if (wasMarked) {
            current.markedUnfollowed - username
        } else {
            current.markedUnfollowed + username
        }
        val newWhitelist = if (!wasMarked) current.whitelist - username else current.whitelist
        val newCount = when {
            !wasMarked -> current.dailyCount + 1
            current.dailyCount > 0 -> current.dailyCount - 1
            else -> 0
        }

        _uiState.update {
            it.copy(
                markedUnfollowed = newMarked,
                whitelist = newWhitelist,
                dailyCount = newCount,
                activeQueueUsername = if (fromQueue) null else it.activeQueueUsername
            )
        }
        persistCurrentState()
        if (fromQueue && !wasMarked) advanceQueue()

        viewModelScope.launch {
            if (!wasMarked) {
                _events.emit(UiEvent.Message("@$username çıkarıldı olarak işaretlendi.", undoUsername = username))
            } else {
                _events.emit(UiEvent.Message("@$username bekleyen listeye geri alındı."))
            }
        }
    }

    fun toggleWhitelist(username: String, fromQueue: Boolean = false) {
        val current = _uiState.value
        val wasWhitelisted = username in current.whitelist
        val newWhitelist = if (wasWhitelisted) {
            current.whitelist - username
        } else {
            current.whitelist + username
        }
        val newMarked = if (!wasWhitelisted) current.markedUnfollowed - username else current.markedUnfollowed

        _uiState.update {
            it.copy(
                whitelist = newWhitelist,
                markedUnfollowed = newMarked,
                activeQueueUsername = if (fromQueue) null else it.activeQueueUsername
            )
        }
        persistCurrentState()
        if (fromQueue && !wasWhitelisted) advanceQueue()

        viewModelScope.launch {
            if (!wasWhitelisted) {
                _events.emit(UiEvent.Message("@$username korunan listeye eklendi."))
            } else {
                _events.emit(UiEvent.Message("@$username korunan listeden çıkarıldı."))
            }
        }
    }

    fun openProfile(username: String) {
        viewModelScope.launch {
            _events.emit(UiEvent.OpenProfile(username))
        }
    }

    fun openNextInQueue() {
        val state = _uiState.value
        val snap = state.snapshot ?: return
        val candidates = snap.nonFollowers
            .filter {
                it.username !in state.whitelist &&
                    it.username !in state.markedUnfollowed &&
                    it.username !in state.skippedInSession
            }

        val sorted = when (state.sortOption) {
            SortOption.NEWEST -> candidates.sortedByDescending { it.timestampSeconds }
            SortOption.OLDEST -> candidates.sortedBy {
                if (it.timestampSeconds == 0L) Long.MAX_VALUE else it.timestampSeconds
            }
            SortOption.NAME_ASC -> candidates.sortedBy { it.username }
            SortOption.NAME_DESC -> candidates.sortedByDescending { it.username }
        }

        val next = sorted.firstOrNull()
        if (next == null) {
            if (state.skippedInSession.isNotEmpty()) {
                _uiState.update { it.copy(skippedInSession = emptySet()) }
                viewModelScope.launch {
                    _events.emit(UiEvent.Message("Atlanan hesaplar sıfırlandı. Tekrar dokunabilirsin."))
                }
            } else {
                viewModelScope.launch {
                    _events.emit(UiEvent.Message("Bekleyen hesap kalmadı."))
                }
            }
            return
        }

        _uiState.update { it.copy(activeQueueUsername = next.username) }
        viewModelScope.launch {
            _events.emit(UiEvent.OpenProfile(next.username))
        }
    }

    fun skipActiveQueueAccount() {
        val username = _uiState.value.activeQueueUsername ?: return
        _uiState.update {
            it.copy(
                skippedInSession = it.skippedInSession + username,
                activeQueueUsername = null
            )
        }
        advanceQueue()
    }

    /** Sırada işlem yapılınca sonraki profili kendiliğinden açar; günlük sınırda durur. */
    private fun advanceQueue() {
        val state = _uiState.value
        if (state.dailyCount >= state.settings.dailyLimit) {
            viewModelScope.launch {
                _events.emit(UiEvent.Message("Günlük sınıra ulaştın, sıra durdu."))
            }
            return
        }
        openNextInQueue()
    }

    fun dismissActiveQueue() {
        _uiState.update { it.copy(activeQueueUsername = null) }
    }

    fun updateDailyLimit(limit: Int) {
        _uiState.update { it.copy(settings = it.settings.copy(dailyLimit = limit.coerceIn(1, 5000))) }
        persistCurrentState()
    }

    fun updateOpenProfileMode(mode: OpenProfileMode) {
        _uiState.update { it.copy(settings = it.settings.copy(openProfileMode = mode)) }
        persistCurrentState()
    }

    fun updateDailyReminder(enabled: Boolean) {
        _uiState.update { it.copy(settings = it.settings.copy(dailyReminderEnabled = enabled)) }
        ReminderScheduler.updateDailyReminder(getApplication(), enabled)
        persistCurrentState()
    }

    fun updateRefreshReminderDays(days: Int) {
        _uiState.update { it.copy(settings = it.settings.copy(refreshReminderDays = days)) }
        ReminderScheduler.updateRefreshReminder(getApplication(), days)
        persistCurrentState()
    }

    fun updateThemeMode(mode: ThemeMode) {
        _uiState.update { it.copy(settings = it.settings.copy(themeMode = mode)) }
        persistCurrentState()
    }

    fun resetDailyCount() {
        _uiState.update { it.copy(dailyCount = 0) }
        persistCurrentState()
    }

    fun clearAllData() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { store.clearAll() }
            ReminderScheduler.updateDailyReminder(getApplication(), false)
            ReminderScheduler.updateRefreshReminder(getApplication(), 0)
            _uiState.update {
                UiState(isLoading = false)
            }
            _events.emit(UiEvent.Message("Tüm yerel veriler silindi."))
        }
    }

    private fun persistCurrentState() {
        val state = _uiState.value
        val data = PersistedData(
            snapshot = state.snapshot,
            whitelist = state.whitelist,
            markedUnfollowed = state.markedUnfollowed,
            dailyDateIso = LocalDate.now().toString(),
            dailyCount = state.dailyCount,
            settings = state.settings
        )
        viewModelScope.launch(Dispatchers.IO) {
            store.save(data)
        }
    }

    private fun resolveDisplayName(uri: Uri): String? {
        val resolver = getApplication<Application>().contentResolver
        return runCatching {
            resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull()
    }
}
