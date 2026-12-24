# Veri Envanteri ve Yapay Zeka Kullanimi

## 1. Veri Envanteri

| Veri | Nerede saklaniyor | Neden | Baskalari goruyor mu? |
| :--- | :--- | :--- | :--- |
| E-posta | Firebase Authentication | Hesapla giris ve kimlik dogrulama | Hayir |
| Kullanici kimligi (uid) | Firebase Authentication / bellek (oturum) | Inceleme sahipligini ve erisim kurallarini eslestirme | Hayir (arayuzde gosterilmez) |
| Incelemeler | Cloud Firestore (`incelemeler`) | Kulup Akisi'nda paylasilan kitap yorumlari | Evet (giris yapmis uyeler) |
| Yerel kitaplar | Telefon (Room) | Cevrimdisi kitaplik, puan ve okuma durumu | Hayir |
| Secili tur | Telefon (DataStore) | Kullanicinin filtre tercihini hatirlama | Hayir |

Uygulama Play'e yuklenseydi hesap ve veri silme yolu sunmak zorunlu olurdu; bu odevde istenmiyor.

## 2. Yapay Zeka Kullanimi

- Arac: Gemini
- Adimlar: Katmanli mimari iskeleti, Firestore guvenlik kurallari, PowerShell/Git komutlari ve rapor taslagi
- Amac: Kodun katmanlara ayrilmasi, release/R8 hazirligi ve dokumantasyonun duzenlenmesi