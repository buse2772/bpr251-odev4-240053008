package com.busenuryalcin.kitapligim

import android.app.Application
import android.util.Log

class KitapligimApplication : Application() {
    lateinit var kapsayici: UygulamaKapsayici
        private set

    override fun onCreate() {
        super.onCreate()
        kapsayici = UygulamaKapsayici(this)
        Log.i("ODEV", "BPR251 Ödev 4 | Busenur Yalçın | 240053008")
    }
}