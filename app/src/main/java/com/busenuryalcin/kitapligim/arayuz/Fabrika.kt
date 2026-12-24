package com.busenuryalcin.kitapligim.arayuz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.busenuryalcin.kitapligim.KitapligimApplication

object EkranFabrikasi {
    val Fabrika: ViewModelProvider.Factory = viewModelFactory {
        initializer {
            val uygulama = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as KitapligimApplication
            KulupViewModel(uygulama.kapsayici.kulupDeposu)
        }
    }
}

fun CreationExtras.uygulama(): KitapligimApplication =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as KitapligimApplication