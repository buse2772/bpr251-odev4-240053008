package com.busenuryalcin.kitapligim.arayuz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.busenuryalcin.kitapligim.veri.Inceleme
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun KulupAkisiEkrani(
    kulupViewModel: KulupViewModel,
    cikisSonrasi: () -> Unit
) {
    val incelemeler by kulupViewModel.incelemeler.collectAsState()
    val durum by kulupViewModel.durum.collectAsState()
    val aktifUid = kulupViewModel.mevcutKullaniciId()
    var silinecek by remember { mutableStateOf<Inceleme?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Kulüp Akışı", style = MaterialTheme.typography.headlineSmall)
            OutlinedButton(
                onClick = { kulupViewModel.cikisYap(cikisSonrasi) },
                enabled = !durum.islemSuruyor
            ) {
                Text("Çıkış yap")
            }
        }

        if (durum.hataMesaji != null) {
            Text(durum.hataMesaji.orEmpty(), color = MaterialTheme.colorScheme.error)
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(incelemeler, key = { it.id }) { inceleme ->
                val kendiIncelemesi = aktifUid != null && inceleme.sahipId == aktifUid
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(inceleme.kitapAdi, style = MaterialTheme.typography.titleMedium)
                        Text("★".repeat(inceleme.puan.coerceIn(1, 5)))
                        Text(inceleme.yorum, style = MaterialTheme.typography.bodyMedium)
                        val tarihMetni = inceleme.olusturmaZamani?.toDate()?.let {
                            SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(it)
                        } ?: "Az önce"
                        Text(tarihMetni, style = MaterialTheme.typography.labelSmall)

                        if (kendiIncelemesi) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Senin incelemen", style = MaterialTheme.typography.labelMedium)
                                TextButton(
                                    onClick = { silinecek = inceleme },
                                    enabled = !durum.islemSuruyor
                                ) {
                                    Text("Sil")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    silinecek?.let { hedef ->
        AlertDialog(
            onDismissRequest = { silinecek = null },
            title = { Text("İncelemeyi sil") },
            text = { Text("${hedef.kitapAdi} için yazdığınız inceleme kalıcı olarak silinsin mi?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        kulupViewModel.incelemeSil(hedef.id)
                        silinecek = null
                    }
                ) {
                    Text("Sil")
                }
            },
            dismissButton = {
                TextButton(onClick = { silinecek = null }) {
                    Text("Vazgeç")
                }
            }
        )
    }
}