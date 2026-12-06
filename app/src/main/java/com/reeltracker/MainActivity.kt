package com.reeltracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.reeltracker.data.FollowedAccount
import com.reeltracker.data.ReelTrackerDatabase
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val dao by lazy { ReelTrackerDatabase.get(applicationContext).dao() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var accounts by remember { mutableStateOf(emptyList<FollowedAccount>()) }
            var username by remember { mutableStateOf("") }
            var status by remember { mutableStateOf("En fazla 10 herkese açık hesabı listeye ekleyebilirsin.") }

            LaunchedEffect(Unit) {
                dao.observeAccounts().collect { accounts = it }
            }

            ReelTrackerApp(
                accounts = accounts,
                username = username,
                status = status,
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
                onRemove = { id ->
                    lifecycleScope.launch { dao.deleteAccount(id) }
                }
            )
        }
    }
}

@Composable
private fun ReelTrackerApp(
    accounts: List<FollowedAccount>,
    username: String,
    status: String,
    onUsernameChange: (String) -> Unit,
    onAdd: () -> Unit,
    onRemove: (Long) -> Unit
) {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Scaffold(
                topBar = { CenterAlignedTopAppBar(title = { Text("ReelTracker") }) }
            ) { padding ->
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("Hesap takibi", style = MaterialTheme.typography.headlineSmall)
                    Text("Takip edilen hesap: ${accounts.size}/10")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = username,
                            onValueChange = onUsernameChange,
                            modifier = Modifier.weight(1f),
                            label = { Text("Instagram kullanıcı adı") },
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
                    if (accounts.isEmpty()) {
                        Text("Henüz hesap eklenmedi.")
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(accounts, key = { it.id }) { account ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors()
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("@${account.username}", style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                if (account.enabled) "Takip listesinde" else "Duraklatıldı",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                        Button(onClick = { onRemove(account.id) }) { Text("Sil") }
                                    }
                                }
                            }
                        }
                    }
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Yeni Reels bildirimi", style = MaterialTheme.typography.titleMedium)
                            Text("Yeni içerik bulunduğunda gönderi açıklaması da bildirim metnine eklenecek. Otomatik kontrol ve indirme, Meta'nın resmî API erişimi ve izin verilen medya bağlantısı sağlandığında etkinleştirilecek.")
                        }
                    }
                }
            }
        }
    }
}
