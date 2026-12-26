package com.takipanaliz.app.data

data class AccountEntry(
    val username: String,
    val href: String = "https://www.instagram.com/$username/",
    val timestampSeconds: Long = 0L
)

data class AnalysisSnapshot(
    val followers: List<AccountEntry> = emptyList(),
    val following: List<AccountEntry> = emptyList(),
    val pendingRequests: List<AccountEntry> = emptyList(),
    val importedAtMillis: Long = 0L,
    val sourceLabel: String = "",
    val previousFollowerUsernames: Set<String> = emptySet(),
    val isSample: Boolean = false
) {
    val followerSet: Set<String> by lazy { followers.map { it.username }.toSet() }
    val followingSet: Set<String> by lazy { following.map { it.username }.toSet() }

    /** Accounts you follow who do NOT follow you back. */
    val nonFollowers: List<AccountEntry> by lazy {
        following.filter { it.username !in followerSet }
    }

    /** Accounts who follow you whom you do NOT follow back (fans). */
    val fans: List<AccountEntry> by lazy {
        followers.filter { it.username !in followingSet }
    }

    /** Mutual follows. */
    val mutuals: List<AccountEntry> by lazy {
        following.filter { it.username in followerSet }
    }

    /** Accounts that were in the previous import's followers list but are missing now. */
    val lostFollowers: Set<String> by lazy {
        if (previousFollowerUsernames.isEmpty()) emptySet()
        else previousFollowerUsernames - followerSet
    }
}

enum class MainTab(val label: String) {
    NON_FOLLOWERS("Takip Etmeyen"),
    NEW_UNFOLLOWERS("Yeni Çıkan"),
    FANS("Hayranlar"),
    MUTUALS("Karşılıklı")
}

enum class NonFollowerFilter(val label: String) {
    PENDING("Bekleyen"),
    ALL("Tümü"),
    UNFOLLOWED("Çıkarılan"),
    WHITELIST("Korunan")
}

enum class SortOption(val label: String) {
    NEWEST("En Yeni"),
    OLDEST("En Eski"),
    NAME_ASC("A → Z"),
    NAME_DESC("Z → A")
}

enum class ThemeMode(val label: String) {
    SYSTEM("Sistem"),
    LIGHT("Açık"),
    DARK("Koyu")
}

enum class OpenProfileMode(val label: String) {
    INSTAGRAM_APP("Instagram Uygulaması"),
    CHOOSER("Uygulama Seçici"),
    BROWSER("Tarayıcı")
}

data class AppSettings(
    val dailyLimit: Int = 25,
    val dailyReminderEnabled: Boolean = false,
    val refreshReminderDays: Int = 0, // 0 = disabled, 7 / 14 / 30
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val openProfileMode: OpenProfileMode = OpenProfileMode.INSTAGRAM_APP
)

data class PersistedData(
    val snapshot: AnalysisSnapshot? = null,
    val whitelist: Set<String> = emptySet(),
    val markedUnfollowed: Set<String> = emptySet(),
    val dailyDateIso: String = "",
    val dailyCount: Int = 0,
    val settings: AppSettings = AppSettings()
)
