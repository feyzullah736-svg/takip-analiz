package com.takipanaliz.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.takipanaliz.app.data.AppSettings
import com.takipanaliz.app.data.OpenProfileMode
import com.takipanaliz.app.data.ThemeMode
import com.takipanaliz.app.ui.theme.GuardAmber

@Composable
fun HowToDownloadDialog(
    onDismiss: () -> Unit,
    onPickZip: () -> Unit
) {
    val steps = listOf(
        "Instagram uygulamasını aç ve Profil → Menü (☰) → Hesaplar Merkezi'ne gir.",
        "Bilgilerin ve izinlerin → Bilgilerini dışa aktar / indir yolunu izle.",
        "Bilgi seç bölümünde yalnızca 'Takipçiler ve takip edilenler' kutucuğunu işaretle.",
        "Tarih aralığını 'Tüm zamanlar', biçimi mutlaka 'JSON' olarak seç ve talep oluştur.",
        "İndirme hazır olunca ZIP dosyasını telefonuna kaydet ve bu uygulamada 'ZIP Seç' ile yükle."
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Instagram Verisi Nasıl İndirilir?",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Şifren istenmez. Bu uygulamanın internet izni yoktur; veriler yalnızca telefonunda kalır.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                steps.forEachIndexed { index, text ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${index + 1}",
                                color = MaterialTheme.colorScheme.onPrimary,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = text,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onDismiss()
                onPickZip()
            }) {
                Text("ZIP Seç")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Kapat")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyLimitDialog(
    currentLimit: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    var inputText by remember(currentLimit) { mutableStateOf(currentLimit.toString()) }
    val parsedValue = inputText.toIntOrNull()
    val isValid = parsedValue != null && parsedValue in 1..5000

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Çıkarma Sayısını Belirle",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Günlük hedef / çıkarma kotanı istediğin bir sayı olarak yazabilirsin (1 – 5000).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalIconButton(
                        onClick = {
                            val next = ((parsedValue ?: currentLimit) - 5).coerceAtLeast(1)
                            inputText = next.toString()
                        }
                    ) {
                        Icon(Icons.Outlined.Remove, contentDescription = "5 azalt")
                    }

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { raw ->
                            val digits = raw.filter { it.isDigit() }.take(4)
                            inputText = digits
                        },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        label = { Text("Kişi sayısı") },
                        textStyle = MaterialTheme.typography.titleMedium.copy(
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = inputText.isNotEmpty() && !isValid
                    )

                    FilledTonalIconButton(
                        onClick = {
                            val next = ((parsedValue ?: currentLimit) + 5).coerceAtMost(5000)
                            inputText = next.toString()
                        }
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = "5 artır")
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(10, 20, 25, 30, 50, 100, 200).forEach { preset ->
                        FilterChip(
                            selected = parsedValue == preset,
                            onClick = { inputText = preset.toString() },
                            label = { Text("$preset") }
                        )
                    }
                }

                if (parsedValue != null && parsedValue > 50) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(GuardAmber.copy(alpha = 0.14f))
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Shield,
                            contentDescription = null,
                            tint = GuardAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Yüksek sayı seçtin. Hesabın geçici kısıtlanmaması için işlemleri gün içine yaymanı öneririz.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = isValid,
                onClick = {
                    parsedValue?.let { onSave(it) }
                    onDismiss()
                }
            ) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsDialog(
    settings: AppSettings,
    dailyCount: Int,
    onDismiss: () -> Unit,
    onDailyLimitChange: (Int) -> Unit,
    onOpenProfileModeChange: (OpenProfileMode) -> Unit,
    onDailyReminderToggle: (Boolean) -> Unit,
    onRefreshReminderChange: (Int) -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onResetDailyCount: () -> Unit,
    onClearAllData: () -> Unit
) {
    var showConfirmDelete by remember { mutableStateOf(false) }
    var showCustomLimitDialog by remember { mutableStateOf(false) }

    if (showCustomLimitDialog) {
        DailyLimitDialog(
            currentLimit = settings.dailyLimit,
            onDismiss = { showCustomLimitDialog = false },
            onSave = onDailyLimitChange
        )
    }

    if (showConfirmDelete) {
        AlertDialog(
            onDismissRequest = { showConfirmDelete = false },
            title = { Text("Tüm veriler silinsin mi?") },
            text = {
                Text("İçe aktarılan liste, korunan (beyaz liste) hesaplar ve günlük sayaç tamamen silinecek.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showConfirmDelete = false
                        onDismiss()
                        onClearAllData()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Evet, Sil")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDelete = false }) {
                    Text("Vazgeç")
                }
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Ayarlar",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Daily custom limit
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Günlük Çıkarma Sayısı",
                            style = MaterialTheme.typography.titleMedium
                        )
                        TextButton(
                            onClick = { showCustomLimitDialog = true },
                            contentPadding = ButtonDefaults.TextButtonWithIconContentPadding
                        ) {
                            Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("${settings.dailyLimit} kişi")
                        }
                    }
                    Text(
                        text = "İstediğin sayıyı yukarıdaki butona dokunarak elle girebilir veya hazır seçeneklerden seçebilirsin.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(10, 25, 50, 100).forEach { limit ->
                            FilterChip(
                                selected = settings.dailyLimit == limit,
                                onClick = { onDailyLimitChange(limit) },
                                label = { Text("$limit") }
                            )
                        }
                        FilterChip(
                            selected = settings.dailyLimit !in listOf(10, 25, 50, 100),
                            onClick = { showCustomLimitDialog = true },
                            label = {
                                Text(
                                    if (settings.dailyLimit !in listOf(10, 25, 50, 100)) {
                                        "Özel (${settings.dailyLimit})"
                                    } else {
                                        "Özel…"
                                    }
                                )
                            }
                        )
                    }
                    if (dailyCount > 0) {
                        TextButton(
                            onClick = onResetDailyCount,
                            contentPadding = ButtonDefaults.TextButtonWithIconContentPadding
                        ) {
                            Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Bugünkü sayacı sıfırla ($dailyCount)")
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Open profile mode + Samsung Secure Folder guide
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Profil Açma Yöntemi",
                        style = MaterialTheme.typography.titleMedium
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        OpenProfileMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.openProfileMode == mode,
                                onClick = { onOpenProfileModeChange(mode) },
                                label = { Text(mode.label) }
                            )
                        }
                    }

                    // Samsung Secure Folder guidance box
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Samsung Güvenli Klasör İpucu",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        Text(
                            text = "Samsung güvenlik yalıtımı nedeniyle dışarıdaki bir uygulama Güvenli Klasör içindeki Instagram'ı doğrudan açamaz.\n" +
                                "Çözüm: Takip Analiz uygulamasını Güvenli Klasör → (+) Uygulama Ekle bölümünden Güvenli Klasör içine de ekle. " +
                                "Oradan açtığında 'Instagram Uygulaması' modu doğrudan gizli klasördeki Instagram'ı çalıştırır.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Background reminders (WorkManager)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Outlined.Notifications,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Günlük hatırlatma",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Kalan kota varsa günde 1 bildirim",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = settings.dailyReminderEnabled,
                            onCheckedChange = onDailyReminderToggle
                        )
                    }

                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Yeni ZIP indirme hatırlatması",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(0 to "Kapalı", 7 to "7 gün", 14 to "14 gün", 30 to "30 gün").forEach { (days, label) ->
                            FilterChip(
                                selected = settings.refreshReminderDays == days,
                                onClick = { onRefreshReminderChange(days) },
                                label = { Text(label) }
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Theme selector
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Görünüm",
                        style = MaterialTheme.typography.titleMedium
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.themeMode == mode,
                                onClick = { onThemeModeChange(mode) },
                                label = { Text(mode.label) }
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                // Danger zone
                OutlinedButton(
                    onClick = { showConfirmDelete = true },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Tüm Yerel Verileri Temizle")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tamam")
            }
        }
    )
}
