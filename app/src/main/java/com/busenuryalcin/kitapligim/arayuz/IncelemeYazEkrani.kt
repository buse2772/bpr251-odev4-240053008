package com.busenuryalcin.kitapligim.arayuz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun IncelemeYazEkrani(
    kitapAdi: String,
    puan: Int,
    kulupViewModel: KulupViewModel,
    paylasimSonrasi: () -> Unit
) {
    val durum by kulupViewModel.durum.collectAsState()
    var yorum by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("İnceleme Yaz", style = MaterialTheme.typography.headlineSmall)
        Text("Kitap: $kitapAdi", style = MaterialTheme.typography.titleMedium)
        Text("Puanın: ${"★".repeat(puan.coerceIn(1, 5))}")

        OutlinedTextField(
            value = yorum,
            onValueChange = {
                if (it.length <= 300) {
                    yorum = it
                    kulupViewModel.mesajTemizle()
                }
            },
            label = { Text("Yorumun (10–300 karakter)") },
            supportingText = { Text("${yorum.length} / 300") },
            minLines = 4,
            modifier = Modifier.fillMaxWidth()
        )

        if (durum.hataMesaji != null) {
            Text(durum.hataMesaji.orEmpty(), color = MaterialTheme.colorScheme.error)
        }

        Button(
            onClick = {
                kulupViewModel.incelemePaylas(
                    kitapAdi = kitapAdi,
                    puan = puan,
                    yorum = yorum,
                    basarili = paylasimSonrasi
                )
            },
            enabled = !durum.islemSuruyor,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Kulüpte paylaş")
        }
    }
}