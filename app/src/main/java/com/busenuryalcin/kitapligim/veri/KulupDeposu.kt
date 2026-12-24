package com.busenuryalcin.kitapligim.veri

import androidx.annotation.Keep
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

@Keep
data class Inceleme(
    @DocumentId val id: String = "",
    val sahipId: String = "",
    val kitapAdi: String = "",
    val puan: Int = 1,
    val yorum: String = "",
    @ServerTimestamp val olusturmaZamani: Timestamp? = null
)

class KulupDeposu(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    fun mevcutKullaniciId(): String? = auth.currentUser?.uid

    fun incelemelerAkisi(): Flow<List<Inceleme>> =
        firestore.collection("incelemeler")
            .orderBy("olusturmaZamani", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot -> snapshot.toObjects(Inceleme::class.java) }

    suspend fun girisYap(eposta: String, sifre: String): Result<Unit> = runCatching {
        auth.signInWithEmailAndPassword(eposta.trim(), sifre).await()
    }.recoverCatching { e ->
        throw IllegalStateException(hatayiTurkceyeCevir(e))
    }

    suspend fun hesapOlustur(eposta: String, sifre: String): Result<Unit> = runCatching {
        auth.createUserWithEmailAndPassword(eposta.trim(), sifre).await()
    }.recoverCatching { e ->
        throw IllegalStateException(hatayiTurkceyeCevir(e))
    }

    fun cikisYap() {
        auth.signOut()
    }

    suspend fun incelemeEkle(kitapAdi: String, puan: Int, yorum: String): Result<Unit> = runCatching {
        val uid = auth.currentUser?.uid ?: error("Oturum bulunamadi.")
        val belge = hashMapOf(
            "sahipId" to uid,
            "kitapAdi" to kitapAdi.trim(),
            "puan" to puan.coerceIn(1, 5),
            "yorum" to yorum.trim(),
            "olusturmaZamani" to com.google.firebase.firestore.FieldValue.serverTimestamp()
        )
        firestore.collection("incelemeler").add(belge).await()
    }

    suspend fun incelemeSil(incelemeId: String): Result<Unit> = runCatching {
        firestore.collection("incelemeler").document(incelemeId).delete().await()
    }

    private fun hatayiTurkceyeCevir(e: Throwable): String = when (e) {
        is FirebaseNetworkException -> "İnternet bağlantısı yok"
        is FirebaseAuthUserCollisionException -> "Bu e-postayla zaten bir hesap var"
        is FirebaseAuthInvalidCredentialsException -> "E-posta ya da şifre hatalı"
        is FirebaseAuthException -> "E-posta ya da şifre hatalı"
        else -> e.message ?: "İşlem tamamlanamadı"
    }
}