package com.busenuryalcin.kitapligim.arayuz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun GirisEkrani(
    kulupViewModel: KulupViewModel,
    girisBasarili: () -> Unit
) {
    val durum by kulupViewModel.durum.collectAsState()
    var eposta by rememberSaveable { mutableStateOf("") }
    var sifre by rememberSaveable { mutableStateOf("") }
    var yerelHata by rememberSaveable { mutableStateOf<String?>(null) }

    val epostaHatali = eposta.isNotBlank() && ("@" !in eposta || "." !in eposta.substringAfter("@", ""))
    val sifreHatali = sifre.isNotEmpty() && sifre.length < 6

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Kitap Kulübü Hesabı", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = eposta,
            onValueChange = {
                eposta = it
                yerelHata = null
                kulupViewModel.mesajTemizle()
            },
            label = { Text("E-posta") },
            singleLine = true,
            isError = epostaHatali,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = sifre,
            onValueChange = {
                sifre = it
                yerelHata = null
                kulupViewModel.mesajTemizle()
            },
            label = { Text("Şifre") },
            singleLine = true,
            isError = sifreHatali,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )

        val gosterilecekHata = yerelHata ?: durum.hataMesaji
        if (gosterilecekHata != null) {
            Text(
                text = gosterilecekHata,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    if (eposta.isBlank() || epostaHatali || sifre.length < 6) {
                        yerelHata = "Geçerli bir e-posta ve en az 6 karakter şifre girin."
                        return@Button
                    }
                    kulupViewModel.girisYap(eposta, sifre, girisBasarili)
                },
                enabled = !durum.islemSuruyor,
                modifier = Modifier.weight(1f)
            ) {
                Text("Giriş yap")
            }

            OutlinedButton(
                onClick = {
                    if (eposta.isBlank() || epostaHatali || sifre.length < 6) {
                        yerelHata = "Geçerli bir e-posta ve en az 6 karakter şifre girin."
                        return@OutlinedButton
                    }
                    kulupViewModel.hesapOlustur(eposta, sifre, girisBasarili)
                },
                enabled = !durum.islemSuruyor,
                modifier = Modifier.weight(1f)
            ) {
                Text("Hesap oluştur")
            }
        }
    }
}