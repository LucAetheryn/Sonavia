# NOTICE

Sonavia dibangun di atas karya open-source. Dokumen ini mencatat asal kode, lisensi, struktur pemasukan, serta perubahan identitas proyek.

## Basis kode

| Komponen | Sumber | Commit asal | Lisensi |
|---|---|---|---|
| SimpMusic | https://github.com/maxrave-dev/SimpMusic (branch `dev`) | `a48c68812aa1e4a998a88031e46382da52bf417a` | GPL-3.0 |
| core | https://github.com/maxrave-dev/core | `1670c8cc14910f9d168d28f6d5551eed84868e62` | Periksa lisensi repositori asal |

Hak cipta kode upstream tetap milik penulis dan kontributor masing-masing. Header hak cipta pada file sumber harus dipertahankan.

## Struktur pemasukan

- Basis kode dimasukkan ke repositori Sonavia tanpa riwayat commit upstream; riwayat asal dapat ditelusuri melalui SHA di atas.
- Direktori `core/` disimpan sebagai berkas biasa di repositori Sonavia, bukan git submodule. Isinya berasal dari commit yang tercatat di atas.
- Berkas dokumentasi upstream yang dipertahankan berada di `docs/upstream/`.
- `.github/` dan konfigurasi alat internal maintainer upstream tidak disalin.

## Perubahan identitas Fase 0

- Nama proyek Gradle diubah menjadi `Sonavia`.
- Nama aplikasi Android dan nama aplikasi Compose diubah menjadi `Sonavia`; build debug menggunakan `Sonavia Dev`.
- Android `applicationId` ditetapkan ke `app.sonavia`.
- Namespace dan package internal sumber Kotlin masih menggunakan namespace upstream pada tahap ini agar perubahan package massal tidak merusak referensi lintas modul sebelum verifikasi build.
- Ikon launcher dan sebagian identitas visual internal masih menunggu penyelesaian rebrand; jangan menganggap seluruh merek upstream telah dibersihkan.
- Modul Cast dan Crash reporting belum dihapus. Lihat catatan keputusan di bawah.

## Catatan modul

| Modul | Dependensi utama | Penggunaan dan keputusan |
|---|---|---|
| `:cast` | Media3 Cast, Media3 Common, Google Play Services Cast Framework, AndroidX MediaRouter, Compose, Common | Implementasi Cast nyata untuk build penuh; dipakai oleh `:composeApp`. Dipertahankan. |
| `:cast-empty` | Media3 Common, Compose, AndroidX Core/AppCompat, Common | Stub no-op tanpa Google Cast untuk build non-full/FOSS. Dipakai sebagai pasangan pengganti `:cast`. Dipertahankan. |
| `:crashlytics` | Sentry Android, Domain, AndroidX Core/AppCompat/Material | Pelaporan crash dan telemetry melalui Sentry pada build penuh. Dipertahankan. |
| `:crashlytics-empty` | Domain, Common, AndroidX Core/AppCompat/Material | Implementasi no-op/non-Sentry untuk build non-full/FOSS. Dipertahankan. |

Pemilihan modul dilakukan secara kondisional melalui flag `isFullBuild` pada `androidApp/build.gradle.kts` dan `composeApp/build.gradle.kts`. Menghapus salah satu pasangan tanpa mengganti seluruh pemanggil dan konfigurasi build dapat menyebabkan kegagalan kompilasi atau mengubah perilaku build FOSS.

## Lisensi

Sonavia menggunakan GNU General Public License v3.0. Teks lengkap lisensi asli dipertahankan di `LICENSE`. Jika Sonavia atau turunannya didistribusikan, kewajiban penyediaan Corresponding Source dan ketentuan GPL-3.0 harus dipenuhi.

## Kredit dan afiliasi

Kredit untuk maxrave-dev/SimpMusic dan seluruh pustaka pihak ketiga harus tersedia di README serta layar **Tentang** aplikasi. Inventaris lisensi dependensi lengkap perlu dihasilkan dan diverifikasi dari metadata dependensi proyek sebelum Fase 0 dinyatakan selesai.

Sonavia tidak berafiliasi dengan, tidak didukung oleh, dan tidak diresmikan oleh YouTube, Google, Spotify, Tidal, atau Qobuz. Sonavia juga bukan produk resmi SimpMusic. Merek dagang pihak ketiga tetap milik pemiliknya masing-masing.

## Status

Fase 0 masih berlangsung. Nama aplikasi, applicationId Android, nama proyek Gradle, dan README telah diperbarui. Ikon launcher, pembersihan seluruh referensi merek internal, inventaris kredit pustaka, build Android, dan uji jalan aplikasi belum diverifikasi. Tidak ada klaim bahwa proyek sudah berhasil dibangun.
