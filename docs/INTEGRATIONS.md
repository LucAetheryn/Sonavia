<div align="center"><picture><source media="(max-width: 600px)" srcset="../assets/docs/integrasi-mobile.svg"><img src="../assets/docs/integrasi-desktop.svg" width="100%" alt="Integrasi"></picture></div>

<div align="center"><img src="../assets/line.svg" width="100%" alt=""></div>

<!-- CARDS -->
<div align="center">
<img src="../assets/docs/integrasi/01.svg" width="100%" alt="Integrasi eksternal Sonavia">
<img src="../assets/docs/integrasi/02.svg" width="100%" alt="Spotify">
<img src="../assets/docs/integrasi/03.svg" width="100%" alt="Discord Rich Presence">
<img src="../assets/docs/integrasi/04.svg" width="100%" alt="Batas verifikasi">
</div>

<!-- SUMBER (teks asli; dipakai skrip scripts/docs/render_docs.py untuk membuat ulang kartu) -->
<details>
<summary>Teks biasa</summary>

# Integrasi eksternal Sonavia

Dokumen ini membedakan jalur kode yang tersedia dari layanan yang masih memerlukan konfigurasi atau verifikasi akun nyata.

## Spotify

- Login Spotify menyimpan cookie sesi pada penyimpanan aplikasi di perangkat.
- Impor membaca metadata playlist dan lagu, lalu mencocokkannya dengan katalog yang didukung Sonavia. Sonavia tidak memutar audio Spotify atau mengunduh audio Spotify.
- Akses playlist pada implementasi saat ini memakai endpoint web Spotify yang tidak didokumentasikan sebagai API publik. Spotify dapat mengubah endpoint, menolak token, atau membatasi permintaan.
- Jika Spotify mengembalikan HTTP 429, aplikasi wajib menghormati header `Retry-After`. Jangan mengulang permintaan terus-menerus atau mencoba melewati batas tersebut.
- Cookie sesi tidak boleh dimasukkan ke log, backup, repository, atau laporan bug.

## Discord Rich Presence

Discord OAuth memakai Authorization Code + PKCE sebagai public client. APK tidak memerlukan dan tidak boleh menyimpan Discord Client Secret.

1. Buat aplikasi Sonavia di Discord Developer Portal.
2. Tambahkan Redirect URI persis: `sonavia://discord-auth`.
3. Salin Application ID / Client ID (bukan Client Secret).
4. Tambahkan GitHub Actions repository secret bernama `SONAVIA_DISCORD_CLIENT_ID` dengan nilai Client ID tersebut.
5. Jalankan build Full. Workflow meneruskan nilai tersebut sebagai environment variable `DISCORD_CLIENT_ID` saat Gradle membuat BuildKonfig.

Tanpa Client ID, Discord OAuth tidak aktif dan aplikasi menggunakan jalur login FOSS yang tersedia. Persetujuan scope Discord serta pengujian presence pada akun/perangkat nyata tetap diperlukan.

## Batas verifikasi

Build sukses hanya membuktikan kode berhasil dikompilasi. Spotify perlu diuji dengan akun yang dapat mengakses playlist. Discord perlu diuji setelah Client ID dan Redirect URI didaftarkan. Jangan menandai integrasi selesai sebelum login, pembaruan sesi, pengiriman Rich Presence, logout, dan kegagalan jaringan diuji.

</details>
<!-- /SUMBER -->
