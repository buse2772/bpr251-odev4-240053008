package com.busenuryalcin.kitapligim.arayuz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.busenuryalcin.kitapligim.veri.Inceleme
import com.busenuryalcin.kitapligim.veri.KulupDeposu
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class KulupDurumu(
    val islemSuruyor: Boolean = false,
    val hataMesaji: String? = null,
    val durumMesaji: String? = null
)

class KulupViewModel(
    private val kulupDeposu: KulupDeposu
) : ViewModel() {

    private val _durum = MutableStateFlow(KulupDurumu())
    val durum: StateFlow<KulupDurumu> = _durum.asStateFlow()

    val incelemeler: StateFlow<List<Inceleme>> = kulupDeposu.incelemelerAkisi()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun mevcutKullaniciId(): String? = kulupDeposu.mevcutKullaniciId()

    fun girisYap(eposta: String, sifre: String, basarili: () -> Unit) {
        viewModelScope.launch {
            _durum.value = KulupDurumu(islemSuruyor = true)
            kulupDeposu.girisYap(eposta, sifre)
                .onSuccess {
                    _durum.value = KulupDurumu()
                    basarili()
                }
                .onFailure { e ->
                    _durum.value = KulupDurumu(hataMesaji = e.message)
                }
        }
    }

    fun hesapOlustur(eposta: String, sifre: String, basarili: () -> Unit) {
        viewModelScope.launch {
            _durum.value = KulupDurumu(islemSuruyor = true)
            kulupDeposu.hesapOlustur(eposta, sifre)
                .onSuccess {
                    _durum.value = KulupDurumu()
                    basarili()
                }
                .onFailure { e ->
                    _durum.value = KulupDurumu(hataMesaji = e.message)
                }
        }
    }

    fun cikisYap(cikisSonrasi: () -> Unit) {
        kulupDeposu.cikisYap()
        _durum.value = KulupDurumu()
        cikisSonrasi()
    }

    fun incelemePaylas(kitapAdi: String, puan: Int, yorum: String, basarili: () -> Unit) {
        val temizYorum = yorum.trim()
        if (temizYorum.length !in 10..300) {
            _durum.value = KulupDurumu(hataMesaji = "Yorum 10 ile 300 karakter arasında olmalı.")
            return
        }
        viewModelScope.launch {
            _durum.value = KulupDurumu(islemSuruyor = true)
            kulupDeposu.incelemeEkle(kitapAdi, puan, temizYorum)
                .onSuccess {
                    _durum.value = KulupDurumu(durumMesaji = "İnceleme paylaşıldı.")
                    basarili()
                }
                .onFailure { e ->
                    _durum.value = KulupDurumu(hataMesaji = e.message ?: "İnceleme gönderilemedi.")
                }
        }
    }

    fun incelemeSil(incelemeId: String) {
        viewModelScope.launch {
            _durum.value = KulupDurumu(islemSuruyor = true)
            kulupDeposu.incelemeSil(incelemeId)
                .onSuccess {
                    _durum.value = KulupDurumu(durumMesaji = "İnceleme silindi.")
                }
                .onFailure { e ->
                    _durum.value = KulupDurumu(hataMesaji = e.message ?: "Silme işlemi reddedildi.")
                }
        }
    }

    fun mesajTemizle() {
        _durum.value = _durum.value.copy(hataMesaji = null, durumMesaji = null)
    }
}