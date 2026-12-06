package com.reeltracker

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.net.Uri
import android.os.Bundle
import android.widget.VideoView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.reeltracker.data.FollowedAccount
import com.reeltracker.data.ReelItem
import com.reeltracker.data.ReelTrackerDatabase
import com.reeltracker.download.PermittedReelDownloader
import com.reeltracker.sync.AccountSyncWorker
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    private val dao by lazy { ReelTrackerDatabase.get(applicationContext).dao() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
            var accounts by remember { mutableStateOf(emptyList<FollowedAccount>()) }
            var reels by remember { mutableStateOf(emptyList<ReelItem>()) }
            var downloaded by remember { mutableStateOf(emptyList<ReelItem>()) }
            var username by remember { mutableStateOf("") }
            var status by remember { mutableStateOf("En fazla 10 herkese açık hesabı listeye ekleyebilirsin.") }
            var selectedReel by remember { mutableStateOf<ReelItem?>(null) }

            LaunchedEffect(Unit) {
                dao.observeAccounts().collect { accounts = it }
            }
            LaunchedEffect(Unit) {
                dao.observeReels().collect { reels = it }
            }
            LaunchedEffect(Unit) {
                dao.observeDownloadedReels().collect { downloaded = it }
            }

            ReelTrackerApp(
                accounts = accounts,
                reels = reels,
                downloaded = downloaded,
                username = username,
                status = status,
                selectedReel = selectedReel,
                onSelectReel = { selectedReel = it },
                onDismissReel = { selectedReel = null },
                onUsernameChange = { username = it },
                onAdd = {
                    val normalized = username.trim().removePrefix("@").lowercase()
                    if (!normalized.matches(Regex("^[a-z0-9._]{1,30}$"))) {
                        status = "Geçerli bir Instagram kullanıcı adı gir."
                    } else {
                        lifecycleScope.launch {
                            if (dao.accountCount() >= 10) {
                                status = "Takip listesi 10 hesapla sınırlı."
                            } else {
                                val id = dao.insertAccount(FollowedAccount(username = normalized))
                                status = if (id == -1L) "Bu hesap zaten listede." else "@$normalized eklendi."
                                if (id != -1L) username = ""
                            }
                        }
                    }
                },
                onRemove = { id -> lifecycleScope.launch { dao.deleteAccount(id) } },
                onSaveToGallery = { reel ->
                    val downloadId = PermittedReelDownloader(this).enqueue(reel)
                    if (downloadId == null) {
                        status = "Bu Reels için izinli video bağlantısı henüz mevcut değil."
                    } else {
                        lifecycleScope.launch { dao.updateDownloadState(reel.id, "queued") }
                        status = "Video indirme kuyruğuna eklendi. Tamamlandığında Galeri > Movies/ReelTracker içinde görünür."
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReelTrackerApp(
    accounts: List<FollowedAccount>,
    reels: List<ReelItem>,
    downloaded: List<ReelItem>,
    username: String,
    status: String,
    selectedReel: ReelItem?,
    onSelectReel: (ReelItem) -> Unit,
    onDismissReel: () -> Unit,
    onUsernameChange: (String) -> Unit,
    onAdd: () -> Unit,
    onRemove: (Long) -> Unit,
    onSaveToGallery: (ReelItem) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var sharedLinks by remember { mutableStateOf(readSharedReelLinks(context)) }
    var manualLink by remember { mutableStateOf("") }
    var linkStatus by remember { mutableStateOf("") }
    val syncPrefs = remember(context) { context.getSharedPreferences("meta_sync", Context.MODE_PRIVATE) }
    var backendUrl by remember { mutableStateOf(syncPrefs.getString("backend_url", "").orEmpty()) }
    var syncApiKey by remember { mutableStateOf(syncPrefs.getString("sync_api_key", "").orEmpty()) }
    var syncStatus by remember { mutableStateOf("Meta bağlantısı yapılandırılmadı.") }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                sharedLinks = readSharedReelLinks(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Scaffold(topBar = { CenterAlignedTopAppBar(title = { Text("ReelTracker") }) }) { padding ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Text("Otomatik takip bağlantısı", style = MaterialTheme.typography.titleLarge)
                        Text("Meta API erişimi olan güvenli HTTPS sunucu adresini ve ReelTracker senkronizasyon anahtarını gir. Meta erişim belirteci yalnızca sunucuda tutulur.", style = MaterialTheme.typography.bodySmall)
                        OutlinedTextField(value = backendUrl, onValueChange = { backendUrl = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Backend HTTPS adresi") }, placeholder = { Text("https://api.ornek.com") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri))
                        OutlinedTextField(value = syncApiKey, onValueChange = { syncApiKey = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Senkronizasyon anahtarı") }, singleLine = true)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = {
                                if (!backendUrl.trim().startsWith("https://") || syncApiKey.isBlank()) { syncStatus = "HTTPS adresi ve API anahtarı gerekli." }
                                else {
                                    syncPrefs.edit().putString("backend_url", backendUrl.trim().trimEnd('/')).putString("sync_api_key", syncApiKey.trim()).apply()
                                    AccountSyncWorker.schedule(context)
                                    AccountSyncWorker.runNow(context)
                                    syncStatus = "Otomatik kontrol etkin. Android uygun olduğunda yaklaşık 6 saatte bir kontrol eder."
                                }
                            }) { Text("Takibi etkinleştir") }
                            TextButton(onClick = { AccountSyncWorker.runNow(context); syncStatus = "Kontrol kuyruğa alındı." }) { Text("Şimdi kontrol et") }
                        }
                        Text(syncStatus, style = MaterialTheme.typography.bodySmall)
                    }
                    item {
                        Text("Hesap listesi", style = MaterialTheme.typography.headlineSmall)
                        Text("Kaydedilen hesap: ${accounts.size}/10")
                        Text("Otomatik kontrol, yalnızca Meta Business Discovery tarafından erişilebilen herkese açık Business/Creator profillerinde çalışır. Kişisel veya gizli hesaplar desteklenmez.", style = MaterialTheme.typography.bodySmall)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = username,
                                onValueChange = onUsernameChange,
                                modifier = Modifier.weight(1f),
                                label = { Text("Kaydetmek istediğin kullanıcı adı") },
                                placeholder = { Text("ornek_hesap") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii)
                            )
                            Button(
                                onClick = onAdd,
                                enabled = accounts.size < 10 && username.isNotBlank(),
                                modifier = Modifier.padding(start = 8.dp)
                            ) { Text("Ekle") }
                        }
                        Text(status, style = MaterialTheme.typography.bodySmall)
                        Text("Takip listen", style = MaterialTheme.typography.titleMedium)
                    }
                    items(accounts, key = { "account-${it.id}" }) { account ->
                        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("@${account.username}", style = MaterialTheme.typography.titleMedium)
                                    Text(if (account.enabled) "Takip listesinde" else "Duraklatıldı")
                                }
                                TextButton(onClick = { onRemove(account.id) }) { Text("Sil") }
                            }
                        }
                    }
                    item {
                        Text("Kaydedilen Reels bağlantıları", style = MaterialTheme.typography.titleLarge)
                        Text("Bağlantı arşivi Reels adreslerini saklar; Instagram sayfasından video dosyası çekmez. Video kaydı yalnızca izinli bir medya URL’si sağlandığında kullanılabilir.", style = MaterialTheme.typography.bodySmall)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = manualLink,
                                onValueChange = { manualLink = it },
                                modifier = Modifier.weight(1f),
                                label = { Text("Reels bağlantısı") },
                                placeholder = { Text("https://www.instagram.com/reel/...") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
                            )
                            Button(
                                onClick = {
                                    val normalized = InstagramLinkParser.normalize(manualLink)
                                    if (normalized == null) {
                                        linkStatus = "Geçerli bir Instagram Reels bağlantısı gir."
                                    } else {
                                        addSharedReelLink(context, normalized)
                                        sharedLinks = readSharedReelLinks(context)
                                        manualLink = ""
                                        linkStatus = "Bağlantı arşive eklendi."
                                    }
                                },
                                enabled = manualLink.isNotBlank(),
                                modifier = Modifier.padding(start = 8.dp)
                            ) { Text("Ekle") }
                        }
                        if (linkStatus.isNotBlank()) Text(linkStatus, style = MaterialTheme.typography.bodySmall)
                        if (sharedLinks.isEmpty()) {
                            Text("Instagram'da bir Reels için Paylaş > ReelTracker seç.")
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                sharedLinks.forEach { link ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(link, modifier = Modifier.weight(1f), maxLines = 2)
                                        TextButton(onClick = {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            clipboard.setPrimaryClip(ClipData.newPlainText("Instagram Reels bağlantısı", link))
                                        }) { Text("Kopyala") }
                                        TextButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link))) }) { Text("Aç") }
                                        TextButton(onClick = {
                                            removeSharedReelLink(context, link)
                                            sharedLinks = readSharedReelLinks(context)
                                        }) { Text("Sil") }
                                    }
                                }
                            }
                        }
                    }
                    item { Text("API arşivi", style = MaterialTheme.typography.titleLarge) }
                    if (reels.isEmpty()) {
                        item { Text("Yetkili veri sağlayıcısından henüz Reels alınmadı. Paylaşılan bağlantılar yukarıdaki yerel arşivde tutulur.") }
                    } else {
                        items(reels, key = { "reel-${it.id}" }) { reel ->
                            ReelCard(reel = reel, onClick = { onSelectReel(reel) })
                        }
                    }
                    item { Text("İndirme geçmişi", style = MaterialTheme.typography.titleLarge) }
                    if (downloaded.isEmpty()) {
                        item { Text("Henüz indirme kuyruğuna alınmış video yok.") }
                    } else {
                        items(downloaded, key = { "download-${it.id}" }) { reel ->
                            ReelCard(reel = reel, onClick = { onSelectReel(reel) })
                        }
                    }
                    item {
                        Text(
                            "Not: Otomatik yeni Reels kontrolü, Meta'nın resmî API erişimi sağlandığında çalışacak.",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(bottom = 20.dp)
                        )
                    }
                }
            }

            val reelToShow = selectedReel
            if (reelToShow != null) {
                ReelDetailsDialog(
                    reel = reelToShow,
                    onDismiss = onDismissReel,
                    onSaveToGallery = { onSaveToGallery(reelToShow) },
                    onCopyCaption = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Reels açıklaması", reelToShow.caption))
                    },
                    onOpenInstagram = {
                        val link = reelToShow.permalink ?: "https://www.instagram.com/"
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)))
                    }
                )
            }
        }
    }
}

@Composable
private fun ReelCard(reel: ReelItem, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text("@${reel.accountUsername}", style = MaterialTheme.typography.titleMedium)
            Text(reel.caption.ifBlank { "Açıklama bulunmuyor." }, maxLines = 2)
            Text(
                when (reel.downloadState) {
                    "queued" -> "İndirme sürüyor"
                    "downloaded" -> "İndirildi"
                    "failed" -> "İndirme başarısız"
                    else -> "Arşivlendi"
                },
                style = MaterialTheme.typography.labelSmall
            )
            Text("Detayları görmek için dokun", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun ReelDetailsDialog(
    reel: ReelItem,
    onDismiss: () -> Unit,
    onSaveToGallery: () -> Unit,
    onCopyCaption: () -> Unit,
    onOpenInstagram: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("@${reel.accountUsername} • Reels") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!reel.mediaUrl.isNullOrBlank()) {
                    AndroidView(
                        factory = { ctx ->
                            VideoView(ctx).apply {
                                setVideoURI(Uri.parse(reel.mediaUrl))
                                setOnPreparedListener { player ->
                                    player.isLooping = true
                                    player.setVolume(0f, 0f)
                                    start()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(280.dp)
                    )
                } else {
                    Text("Video önizlemesi API tarafından henüz sağlanmadı. Instagram'da açarak Reels'i görüntüleyebilirsin.")
                }
                Text("Gönderi açıklaması", style = MaterialTheme.typography.titleSmall)
                Text(reel.caption.ifBlank { "Açıklama bulunmuyor." })
                Text("Paylaşım zamanı: ${reel.publishedAtEpochMs?.let { java.text.DateFormat.getDateTimeInstance().format(java.util.Date(it)) } ?: "Bilinmiyor"}")
            }
        },
        confirmButton = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Button(onClick = onSaveToGallery, enabled = !reel.mediaUrl.isNullOrBlank()) {
                    Text("Galeriye kaydet")
                }
                Button(onClick = onCopyCaption) { Text("Açıklamayı kopyala") }
                Button(onClick = onOpenInstagram, enabled = !reel.permalink.isNullOrBlank()) {
                    Text("Reels'te aç")
                }
                TextButton(onClick = onDismiss) { Text("Kapat") }
            }
        }
    )
}


private fun readSharedReelLinks(context: Context): List<String> =
    context.getSharedPreferences("shared_reels", Context.MODE_PRIVATE)
        .getStringSet("links", emptySet())
        .orEmpty()
        .toList()
        .sortedDescending()

private fun addSharedReelLink(context: Context, link: String) {
    val prefs = context.getSharedPreferences("shared_reels", Context.MODE_PRIVATE)
    val links = prefs.getStringSet("links", emptySet()).orEmpty().toMutableSet()
    links.add(link)
    prefs.edit().putStringSet("links", links).apply()
}

private fun removeSharedReelLink(context: Context, link: String) {
    val prefs = context.getSharedPreferences("shared_reels", Context.MODE_PRIVATE)
    val links = prefs.getStringSet("links", emptySet()).orEmpty().toMutableSet()
    links.remove(link)
    prefs.edit().putStringSet("links", links).apply()
}
