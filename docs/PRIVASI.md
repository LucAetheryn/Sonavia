<div align="center"><picture><source media="(max-width: 600px)" srcset="../assets/docs/privasi-mobile.svg"><img src="../assets/docs/privasi-desktop.svg" width="100%" alt="Privasi"></picture></div>

<div align="center"><img src="../assets/line.svg" width="100%" alt=""></div>

<!-- CARDS -->
<div align="center">
<img src="../assets/docs/privasi/01.svg" width="100%" alt="Privasi Sonavia">
<img src="../assets/docs/privasi/02.svg" width="100%" alt="Yang tidak dilakukan">
<img src="../assets/docs/privasi/03.svg" width="100%" alt="Catatan jujur">
</div>

<!-- SUMBER (teks asli; dipakai skrip scripts/docs/render_docs.py untuk membuat ulang kartu) -->
<details>
<summary>Teks biasa</summary>

# Privasi Sonavia

Sonavia tidak punya server sendiri untuk memutar musik, dan tidak menjual atau membagikan data
Anda. Tetapi aplikasi ini bicara dengan layanan pihak lain. Berikut daftar lengkapnya, supaya Anda
tahu ke mana data pergi. Layanan bertanda **opsional** hanya aktif jika Anda menyalakannya.

| Layanan | Apa yang dikirim | Kapan |
|---|---|---|
| **YouTube Music (Google)** | Pencarian, ID lagu, dan (jika Anda masuk) cookie login Google untuk pustaka Anda | Setiap kali memutar atau mencari |
| **API lirik SimpMusic** (`api-lyrics.simpmusic.org`, dikelola pembuat SimpMusic) | Judul, artis, durasi, ID video lagu yang diminta liriknya | Saat membuka lirik |
| **Grafik SimpMusic** (`chart.simpmusic.org`) | Permintaan daftar grafik, tanpa data akun | Saat membuka grafik |
| **GitHub** (`raw.githubusercontent.com`) | Permintaan berkas konfigurasi sumber lossless dari repo pembuat SimpMusic | Tiap aplikasi dibuka |
| **Akun Sonavia / Firebase (Google)** — opsional | Email, token sesi, dan satu dokumen cadangan (suka dan playlist lokal) | Saat Anda masuk, mencadangkan, atau memulihkan |
| **Spotify** — opsional | Cookie `sp_dc` Anda ditukar token; daftar playlist dan lagu dibaca | Saat Anda menghubungkan Spotify dan membuka Pustaka Spotify |
| **Dengarkan Bersama** — opsional | Nama tampilan, kode ruang, dan status putar dikirim lewat server pihak ketiga (`metroserverx.meowery.eu`) yang **bukan milik Sonavia** | Saat Anda membuat atau bergabung ke ruang |
| **Discord Rich Presence** — opsional | Judul dan artis lagu yang sedang diputar | Saat fitur dinyalakan |
| **Last.fm / ListenBrainz** — opsional | Riwayat dengar (scrobble) | Saat fitur dinyalakan |

## Yang tidak dilakukan
- Tidak ada pelaporan kerusakan (Sentry) atau analitik di build Sonavia ini.
- Pengecekan pembaruan otomatis ke repositori SimpMusic dimatikan.
- Spanduk promo dan ajakan ulasan dari pembuat SimpMusic dimatikan.
- Kata sandi akun Sonavia tidak disimpan di perangkat maupun repositori (ditangani Firebase).
- Token YouTube dan Spotify tidak ikut ke cadangan akun.

## Catatan jujur
- Cookie login (YouTube, Spotify) disimpan di penyimpanan aplikasi pada perangkat Anda. Siapa pun
  yang punya akses ke perangkat yang di-root dapat membacanya.
- Server Dengarkan Bersama dikelola orang lain. Jangan membagikan informasi sensitif di nama
  tampilan.
- Aplikasi ini memakai layanan tidak resmi YouTube Music dan Spotify. Layanan itu bisa berubah atau
  membatasi akses kapan saja, dan memakainya bisa bertentangan dengan ketentuan layanan masing-masing.

</details>
<!-- /SUMBER -->
