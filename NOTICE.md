<div align="center"><picture><source media="(max-width: 600px)" srcset="assets/docs/lisensi-mobile.svg"><img src="assets/docs/lisensi-desktop.svg" width="100%" alt="Lisensi"></picture></div>

<div align="center"><img src="assets/line.svg" width="100%" alt=""></div>

<!-- CARDS -->
<div align="center">
<img src="assets/docs/lisensi/01.svg" width="100%" alt="NOTICE">
<img src="assets/docs/lisensi/02.svg" width="100%" alt="Basis kode">
<img src="assets/docs/lisensi/03.svg" width="100%" alt="Struktur pemasukan">
<img src="assets/docs/lisensi/04.svg" width="100%" alt="Perubahan identitas Fase 0">
<img src="assets/docs/lisensi/05.svg" width="100%" alt="Catatan modul">
<img src="assets/docs/lisensi/06.svg" width="100%" alt="Lisensi">
<img src="assets/docs/lisensi/07.svg" width="100%" alt="Pemilik Sonavia">
<img src="assets/docs/lisensi/08.svg" width="100%" alt="Kredit dan afiliasi">
<img src="assets/docs/lisensi/09.svg" width="100%" alt="Status">
</div>

<!-- SUMBER (teks asli; dipakai skrip scripts/docs/render_docs.py untuk membuat ulang kartu) -->
<details>
<summary>Teks biasa</summary>

# NOTICE

Sonavia dibangun di atas karya open-source. Dokumen ini mencatat asal kode, lisensi, struktur pemasukan, serta perubahan identitas proyek.

## Basis kode

| Komponen | Sumber | Commit asal | Lisensi |
|---|---|---|---|
| SimpMusic | https://github.com/maxrave-dev/SimpMusic (branch `dev`) | `a48c68812aa1e4a998a88031e46382da52bf417a` | GPL-3.0 |
| core | https://github.com/maxrave-dev/core | `1670c8cc14910f9d168d28f6d5551eed84868e62` | GPL-3.0 (`core/LICENSE`) |

Hak cipta kode upstream tetap milik penulis dan kontributor masing-masing. Header hak cipta pada file sumber harus dipertahankan.

## Struktur pemasukan

- Basis kode dimasukkan ke repositori Sonavia tanpa riwayat commit upstream; riwayat asal dapat ditelusuri melalui SHA di atas.
- Direktori `core/` disimpan sebagai berkas biasa di repositori Sonavia, bukan git submodule. Isinya berasal dari commit yang tercatat di atas.
- Berkas dokumentasi upstream yang dipertahankan berada di `docs/upstream/`.
- `.github/` dan konfigurasi alat internal maintainer upstream tidak disalin.

## Perubahan identitas Fase 0

- Nama proyek Gradle diubah menjadi `Sonavia`.
- Nama aplikasi Android dan nama aplikasi Compose diubah menjadi `Sonavia`; build debug menggunakan `Sonavia Dev`.
- Android `applicationId` utama ditetapkan ke `app.sonavia`.
- `vivoAndroidApp` kini memakai `applicationId = app.sonavia`, selaras dengan aplikasi Android utama. Konsekuensinya, build ini tidak lagi menyamar sebagai `com.spotify.music`; integrasi Vivo Origin Island yang bergantung pada allowlist paket Vivo tidak dijanjikan dan belum diverifikasi.
- Namespace dan package internal sumber Kotlin masih menggunakan namespace upstream pada tahap ini agar perubahan package massal tidak merusak referensi lintas modul sebelum verifikasi build.
- Ikon launcher memakai logo **Jalur** dari `docs/design/logo/jalur.svg`, mengikuti varian ikon aplikasi pada `docs/design/brand-board.png`; implementasi Android ada di `androidApp/src/main/res/drawable/ic_launcher_sonavia.xml` dan `ic_launcher_sonavia_round.xml`.
- Semua berkas `strings.xml` yang terdaftar pada tree proyek telah diperiksa; teks merek aplikasi `SimpMusic` diganti menjadi `Sonavia`. URL upstream yang masih dipakai sebagai alat konversi atau deep link tidak otomatis diganti ke domain yang belum dimiliki proyek.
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

## Pemilik Sonavia

Sonavia dibuat dan dimiliki oleh Lucky Praditya (GitHub: LucAetheryn). Hak cipta © 2026 Lucky Praditya atas modifikasi, fitur baru, identitas visual (nama, logo, ikon, palet), dan dokumentasi Sonavia. Hak cipta atas kode asal tetap pada penulis asalnya dan tidak diklaim ulang. Seluruh karya turunan didistribusikan di bawah GPL-3.0.

## Kredit dan afiliasi

Kredit basis kode maxrave-dev/SimpMusic ditampilkan pada layar **Tentang**. Layar tersebut menyediakan daftar pustaka dan lisensi pihak ketiga secara langsung melalui AboutLibraries. `docs/THIRD_PARTY_LICENSES.md` dibuat dari metadata AboutLibraries yang dibundel: 380 entri, 15 identifier lisensi, dan 5 entri tanpa metadata lisensi. Entri yang belum terklasifikasi serta lisensi inti `core` tetap harus diverifikasi sebelum distribusi.

Sonavia tidak berafiliasi dengan, tidak didukung oleh, dan tidak diresmikan oleh YouTube, Google, Spotify, Tidal, atau Qobuz. Sonavia juga bukan produk resmi SimpMusic. Merek dagang pihak ketiga tetap milik pemiliknya masing-masing.

## Status

Fase 0 masih berlangsung. Nama aplikasi, applicationId Android utama, ikon launcher, string resource, kredit Tentang, README, dan inventaris metadata lisensi telah diperbarui. `vivoAndroidApp` memakai `app.sonavia`; kompatibilitas Origin Island tidak dijanjikan. Build Android dan uji jalan aplikasi belum dijalankan; lima entri lisensi belum memiliki metadata. Lisensi `core` sudah diverifikasi GPL-3.0 melalui `core/LICENSE`. Tidak ada klaim bahwa proyek sudah berhasil dibangun.

</details>
<!-- /SUMBER -->
