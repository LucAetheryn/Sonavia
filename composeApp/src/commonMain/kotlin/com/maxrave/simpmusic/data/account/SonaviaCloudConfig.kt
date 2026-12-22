package com.maxrave.simpmusic.data.account

/**
 * Pengenal proyek Firebase milik pemilik Sonavia. Keduanya nilai PUBLIK (setiap aplikasi Firebase
 * memuatnya terbuka); keamanan data dijaga aturan Firestore di firebase/firestore.rules.
 * Kosong = akun belum diaktifkan, dan layar Akun menampilkan penjelasan, bukan formulir.
 */
object SonaviaCloudConfig {
    const val API_KEY: String = "AIzaSyDn6947jtWSzPJTjbj-kDaU6ECZcXsUF_U"
    const val PROJECT_ID: String = "sonavia-d5235"

    val isConfigured: Boolean get() = API_KEY.isNotBlank() && PROJECT_ID.isNotBlank()
}
