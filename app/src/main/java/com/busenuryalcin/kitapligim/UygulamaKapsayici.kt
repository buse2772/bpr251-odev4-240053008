package com.busenuryalcin.kitapligim

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.busenuryalcin.kitapligim.veri.KulupDeposu

class UygulamaKapsayici(context: Context) {
    private val appContext = context.applicationContext
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    val kulupDeposu: KulupDeposu by lazy {
        KulupDeposu(auth = auth, firestore = firestore)
    }
}