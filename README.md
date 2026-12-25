<div align="center"><picture><source media="(max-width: 600px)" srcset="assets/brand/banner-mobile.svg"><img src="assets/brand/banner-desktop.svg" width="100%" alt="Sonavia — Jalur suara milikmu sendiri."></picture></div>

<div align="center">

![Android](https://img.shields.io/badge/Android-0A0907?logo=android&logoColor=C9A96A)
![Kotlin](https://img.shields.io/badge/Kotlin-0A0907?logo=kotlin&logoColor=C9A96A)
![GPL--3.0](https://img.shields.io/badge/License-GPL--3.0-0A0907?logo=gnu&logoColor=C9A96A)
![Status](https://img.shields.io/badge/Status-Dalam%20pengembangan-0A0907?logo=git&logoColor=C9A96A)

</div>

<div align="center"><img src="assets/line.svg" width="100%" alt=""></div>

## Tentang

Sonavia adalah pemutar musik pribadi yang sedang dikembangkan untuk Android, dengan arah pengembangan lintas desktop. Namanya menggabungkan *sonus* (suara) dan *via* (jalur): audio bergerak sejernih mungkin dari sumber menuju telinga. Fokus Sonavia adalah kendali pengguna atas sumber, kualitas, dan jalur audio. Tagline Sonavia adalah **“Jalur suara milikmu sendiri.”**

<div align="center"><img src="assets/line.svg" width="100%" alt=""></div>

<div align="center"><picture><source media="(max-width: 600px)" srcset="assets/header/jalur-mobile.svg"><img src="assets/header/jalur-desktop.svg" width="100%" alt="Jalur sinyal audio Sonavia"></picture></div>

<div align="center"><picture><source media="(max-width: 600px)" srcset="assets/signal/jalur-mobile.svg"><img src="assets/signal/jalur-desktop.svg" width="100%" alt="Diagram jalur sinyal audio dari sumber hingga perangkat keluaran"></picture></div>

<div align="center"><img src="assets/line.svg" width="100%" alt=""></div>

<div align="center"><picture><source media="(max-width: 600px)" srcset="assets/header/fitur-mobile.svg"><img src="assets/header/fitur-desktop.svg" width="100%" alt="Fitur Sonavia"></picture></div>

### Yang sudah ada di build uji

Dibangun dan dicek lewat emulator CI; **belum diuji menyeluruh di banyak perangkat nyata**.

| Bagian | Keadaan |
|---|---|
| Tema emas champagne di hitam pekat, judul bergaya serif, transisi layar pudar singkat | Terlihat di emulator |
| Bar navigasi melayang: Beranda, Pustaka, Kamu, dan Cari terpisah | Terlihat di emulator |
| Setelan sebagai daftar bagian (Akun, Pemutaran, Lirik, Tampilan, Umum, Data, Layanan terhubung) | Terlihat di emulator |
| Pemutar Sedang Diputar dan **Jalur Sinyal** (format, codec, bitrate, sample rate sungguhan) | Terlihat di emulator |
| Akun Sonavia (email + kata sandi, cadangan dan pulihkan pustaka) | Kode selesai; **belum diuji dengan server** |
| Pustaka Spotify (daftar playlist dan impor ke pustaka) | **Eksperimen**: Spotify bisa menolak atau membatasi permintaan |

### Dari basis (SimpMusic)

Fitur berikut merupakan kemampuan yang tercantum pada proyek basis. **Belum semuanya diverifikasi pada build Sonavia.**

| Kemampuan | Status di Sonavia |
|---|---|
| Streaming YouTube Music dan pemutaran latar | Diwarisi dari basis; belum diverifikasi |
| Impor playlist Spotify | Diwarisi dari basis; belum diverifikasi |
| Lirik tersinkron kata per kata dan romanisasi | Diwarisi dari basis; belum diverifikasi |
| SponsorBlock | Diwarisi dari basis; belum diverifikasi |
| Equalizer 10 band dan AutoEq | Diwarisi dari basis; belum diverifikasi |
| Crossfade | Diwarisi dari basis; belum diverifikasi |
| Listen Together | Diwarisi dari basis; belum diverifikasi |
| Sinkronisasi pustaka dan playlist | Diwarisi dari basis; belum diverifikasi |
| Unduhan dan pemutaran offline | Diwarisi dari basis; belum diverifikasi |
| Aplikasi desktop | Ada dalam basis; belum diverifikasi |

### Akan dibangun

| Kemampuan | Status |
|---|---|
| USB DAC bit-perfect hingga target 24-bit / 192 kHz | Belum dibangun |
| Penyedia sumber lossless Tidal dan Qobuz dengan akun pengguna | Belum dibangun |

<div align="center"><img src="assets/line.svg" width="100%" alt=""></div>

<div align="center"><picture><source media="(max-width: 600px)" srcset="assets/header/pratinjau-mobile.svg"><img src="assets/header/pratinjau-desktop.svg" width="100%" alt="Pratinjau tampilan Sonavia"></picture></div>

<div align="center"><img src="assets/readme/galeri.svg" width="100%" alt="Galeri desain target layar Sonavia: Beranda, Cari, Pustaka, Sedang Diputar, Lirik, Antrean, Detail Playlist, Impor Spotify, Dengarkan Bersama, Suara dan Keluaran, Setelan. Bergeser ke samping otomatis."></div>

<details>
<summary>Lihat semua layar tanpa animasi</summary>

<div align="center">

<img src="docs/design/screens/01-beranda.jpg" width="23%" alt="Desain layar Beranda"> <img src="docs/design/screens/02-cari.jpg" width="23%" alt="Desain layar Cari"> <img src="docs/design/screens/03-pustaka.jpg" width="23%" alt="Desain layar Pustaka"> <img src="docs/design/screens/04-sedang-diputar.jpg" width="23%" alt="Desain layar Sedang Diputar">

<sub><b>Beranda</b> · <b>Cari</b> · <b>Pustaka</b> · <b>Sedang Diputar</b></sub>


<img src="docs/design/screens/05-lirik.jpg" width="23%" alt="Desain layar Lirik"> <img src="docs/design/screens/06-antrean.jpg" width="23%" alt="Desain layar Antrean"> <img src="docs/design/screens/07-detail-playlist.jpg" width="23%" alt="Desain layar Detail Playlist"> <img src="docs/design/screens/08-impor-spotify.jpg" width="23%" alt="Desain layar Impor Spotify">

<sub><b>Lirik</b> · <b>Antrean</b> · <b>Detail Playlist</b> · <b>Impor Spotify</b></sub>


<img src="docs/design/screens/09-dengarkan-bersama.jpg" width="23%" alt="Desain layar Dengarkan Bersama"> <img src="docs/design/screens/10-suara-keluaran.jpg" width="23%" alt="Desain layar Suara & Keluaran"> <img src="docs/design/screens/11-setelan.jpg" width="23%" alt="Desain layar Setelan">

<sub><b>Dengarkan Bersama</b> · <b>Suara &amp; Keluaran</b> · <b>Setelan</b></sub>

</div>

</details>

> Gambar di atas adalah **desain target** (mockup rancangan), bukan tangkapan layar aplikasi, dan masih memakai palet jingga awal; aplikasi kini memakai emas champagne. Galeri bergeser sendiri (di GitHub berjalan terus; jika SVG dibuka langsung, berhenti saat kursor di atasnya). Isinya data contoh, dan sebagian elemen (misalnya label FLAC atau Bit-perfect) menunjukkan fitur yang masih direncanakan. Tampilan asli terus disesuaikan dengan desain ini. Detail per layar: [`docs/design/SCREENS.md`](docs/design/SCREENS.md).

<div align="center"><img src="assets/line.svg" width="100%" alt=""></div>

<div align="center"><picture><source media="(max-width: 600px)" srcset="assets/header/pembeda-mobile.svg"><img src="assets/header/pembeda-desktop.svg" width="100%" alt="Pembeda Sonavia"></picture></div>

<div align="center">
<img src="assets/cards/inspector.svg" width="48%" alt="Signal Path Inspector">
<img src="assets/cards/tangga.svg" width="48%" alt="Quality Ladder">
<img src="assets/cards/profil.svg" width="48%" alt="Device Profiles">
<img src="assets/cards/jam.svg" width="48%" alt="Jam Bersama">
<img src="assets/cards/mixer.svg" width="48%" alt="Harmonic Mix">
<img src="assets/cards/catatan.svg" width="48%" alt="Time Notes">
<img src="assets/cards/mesin.svg" width="48%" alt="Library Time Machine">
<img src="assets/cards/privasi.svg" width="48%" alt="Privacy Ledger">
</div>

Delapan kemampuan di atas merupakan arah desain dan pembeda yang ingin dikembangkan, bukan klaim bahwa belum ada aplikasi lain yang menawarkan kemampuan serupa. Seluruhnya masih berstatus target desain.

<div align="center"><img src="assets/line.svg" width="100%" alt=""></div>

<div align="center"><picture><source media="(max-width: 600px)" srcset="assets/header/peta-mobile.svg"><img src="assets/header/peta-desktop.svg" width="100%" alt="Peta jalan pengembangan Sonavia"></picture></div>

- [ ] **Fase 0 — Basis dan rebrand:** basis kode, identitas Sonavia, dokumentasi, serta verifikasi build.
- [ ] **Fase 1 — USB DAC bit-perfect:** jalur audio USB langsung dan bypass pemrosesan yang mengubah sinyal.
- [ ] **Fase 2 — Sumber lossless:** integrasi penyedia Tidal dan Qobuz melalui akun pengguna.
- [ ] **Fase 3 — Kendali kualitas:** Signal Path Inspector, Quality Ladder, dan Device Profiles.
- [ ] **Fase 4 — Fitur pembeda:** Jam Bersama, Harmonic Mix, Time Notes, Library Time Machine, dan Privacy Ledger.

<div align="center"><img src="assets/line.svg" width="100%" alt=""></div>

<div align="center"><picture><source media="(max-width: 600px)" srcset="assets/header/unduh-mobile.svg"><img src="assets/header/unduh-desktop.svg" width="100%" alt="Unduh dan coba Sonavia"></picture></div>

Build uji tersedia di halaman **[Rilis](https://github.com/LucAetheryn/Sonavia/releases)**. Pasang **[rilis uji (lebih ringan dan mulus, R8)](https://github.com/LucAetheryn/Sonavia/releases/tag/rilis-uji-terbaru)** untuk pemakaian sehari-hari; **[APK debug](https://github.com/LucAetheryn/Sonavia/releases/tag/debug-terbaru)** hanya untuk pengembang karena lebih berat.

| Berkas | Untuk |
|---|---|
| `arm64-v8a` | Hampir semua HP Android modern (disarankan) |
| `armeabi-v7a` | HP 32-bit lama |
| `x86_64` | Emulator dan perangkat Intel |
| `universal` | Semua jenis prosesor, ukuran lebih besar |

> Privasi: lihat [docs/PRIVASI.md](docs/PRIVASI.md) untuk daftar layanan pihak lain yang dihubungi aplikasi ini, termasuk server Dengarkan Bersama milik pihak ketiga. Daftar uji untuk penguji ada di [docs/UJI.md](docs/UJI.md).

> Ini build pra-rilis uji (ditandatangani kunci sementara), bukan versi stabil. Sonavia gratis: jangan membayar siapa pun untuk aplikasi ini, dan unduh hanya dari repositori resmi ini. Bug dapat dilaporkan di [Issues](https://github.com/LucAetheryn/Sonavia/issues).

<div align="center"><img src="assets/line.svg" width="100%" alt=""></div>

<div align="center"><picture><source media="(max-width: 600px)" srcset="assets/header/kredit-mobile.svg"><img src="assets/header/kredit-desktop.svg" width="100%" alt="Kredit dan lisensi"></picture></div>

### Basis kode

Sonavia menggunakan [maxrave-dev/SimpMusic](https://github.com/maxrave-dev/SimpMusic) sebagai basis kode, termasuk kode dari repositori [maxrave-dev/core](https://github.com/maxrave-dev/core). Rincian sumber, commit asal, dan cara pemasukan kode dicatat dalam [NOTICE.md](NOTICE.md).

### Pemilik proyek

Sonavia dibuat dan dimiliki oleh **Lucky Praditya** ([@LucAetheryn](https://github.com/LucAetheryn)). Hak cipta © 2026 Lucky Praditya berlaku untuk modifikasi, fitur baru, identitas visual, dan dokumentasi Sonavia. Kode asal dari SimpMusic dan core tetap berhak cipta penulis aslinya (maxrave-dev dan kontributor), dan pemberitahuan hak ciptanya dipertahankan sesuai GPL-3.0.

### Lisensi

Sonavia menggunakan **GNU General Public License v3.0**. Teks lisensi asli dipertahankan di [LICENSE](LICENSE). Jika aplikasi atau turunannya didistribusikan, sumber lengkap yang sesuai dengan GPL-3.0 harus disediakan kepada penerima sesuai ketentuan lisensi.

### Kredit pustaka

Sonavia menggunakan pustaka pihak ketiga dari ekosistem Android, Kotlin, Compose Multiplatform, dan dependensi lain. Kredit tersedia melalui bagian **Pustaka pihak ketiga** pada layar Tentang. Inventaris metadata lisensi saat ini mencakup 380 entri dan dapat dibaca di [docs/THIRD_PARTY_LICENSES.md](docs/THIRD_PARTY_LICENSES.md); lima entri masih belum memiliki metadata lisensi dan harus diverifikasi sebelum distribusi.

### Pernyataan afiliasi

Sonavia adalah proyek independen dan tidak berafiliasi dengan, tidak didukung oleh, serta tidak diresmikan oleh YouTube, Google, Spotify, Tidal, atau Qobuz. Nama dan merek dagang pihak ketiga tetap menjadi milik pemiliknya masing-masing. Penggunaan layanan tersebut harus mematuhi ketentuan layanan yang berlaku.

<div align="center"><img src="assets/footer.svg" width="100%" alt="Sonavia"></div>
