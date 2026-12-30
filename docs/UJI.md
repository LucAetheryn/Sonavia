<div align="center"><picture><source media="(max-width: 600px)" srcset="../assets/docs/uji-mobile.svg"><img src="../assets/docs/uji-desktop.svg" width="100%" alt="Uji"></picture></div>

<div align="center"><img src="../assets/line.svg" width="100%" alt=""></div>

<!-- CARDS -->
<div align="center">
<img src="../assets/docs/uji/01.svg" width="100%" alt="Daftar uji Sonavia (di HP)">
<img src="../assets/docs/uji/02.svg" width="100%" alt="A. Dasar">
<img src="../assets/docs/uji/03.svg" width="100%" alt="B. Pemutaran (butuh internet)">
<img src="../assets/docs/uji/04.svg" width="100%" alt="C. Fitur">
<img src="../assets/docs/uji/05.svg" width="100%" alt="D. Belum dibangun (jangan diuji, belum ada)">
<img src="../assets/docs/uji/06.svg" width="100%" alt="E. Hal yang perlu perangkat keras atau akun Anda">
</div>

<!-- SUMBER (teks asli; dipakai skrip scripts/docs/render_docs.py untuk membuat ulang kartu) -->
<details>
<summary>Teks biasa</summary>

# Daftar uji Sonavia (di HP)

Semua yang tercantum di bawah **belum pernah dijalankan di perangkat nyata**. Emulator CI tidak punya
internet, akun, atau lagu, jadi hanya tampilan dasar yang terbukti lewat foto (`screenshots/main/`).

Cara menguji: unduh APK `arm64-v8a` dari halaman rilis `rilis-uji-terbaru`, pasang, lalu centang satu per satu.
Tulis hasilnya (OK / aneh / rusak) beserta foto layar kalau aneh.

## A. Dasar
- [ ] Aplikasi terbuka tanpa tutup sendiri
- [ ] Ikon peluncur berbentuk Jalur (S dengan titik)
- [ ] Tema hitam hangat dengan aksen emas; tidak ada warna oranye atau biru yang tersisa
- [ ] Teks antarmuka berbahasa Indonesia (tidak ada kalimat Inggris yang mencolok)
- [ ] Navigasi bawah: Beranda, Pustaka, Kamu, dan lingkaran Cari; ikon Setelan di header
- [ ] Perpindahan layar hanya pudar singkat, tanpa geser
- [ ] Tidak ada dialog ajakan ulasan, blog, atau donasi

## B. Pemutaran (butuh internet)
- [ ] Cari lagu, ketuk, lagu diputar
- [ ] Jeda, lanjut, berikutnya, sebelumnya, acak, ulangi
- [ ] Pemutar penuh tampil dengan sampul asli; geser bar waktu bekerja
- [ ] Mini player tampil dan bisa dibuka ke pemutar penuh
- [ ] Pill "JALUR SINYAL" membuka dialog; isinya sesuai (kualitas, format)
- [ ] Tidak ada iklan di sela lagu
- [ ] Pemutaran lanjut saat layar mati dan ada notifikasi media

## C. Fitur
- [ ] Antrean: buka, geser urutan, hapus lagu
- [ ] Lirik: tampil, tersinkron, layar penuh
- [ ] Pewaktu tidur: aktif lalu berhenti sesuai waktu
- [ ] Equalizer: 10 band, preset, crossfade
- [ ] Unduhan: unduh lagu, putar tanpa internet
- [ ] Playlist: buat, tambah lagu, ubah urutan
- [ ] Hubungkan Spotify di Setelan, lalu Pustaka → Spotify: daftar playlist muncul (jika 429, pesan menyebut lama tunggu)
- [ ] Impor satu playlist Spotify dari daftar itu; jumlah lagu cocok
- [ ] Akun Sonavia (Setelan → Akun dan profil): Buat akun, Cadangkan, lalu Pulihkan di perangkat lain
- [ ] Setelan: daftar bagian terbuka satu per satu dan tombol kembali bekerja
- [ ] Dengarkan Bersama: buat ruang, gabung dari perangkat lain
- [ ] Profil: level, rangkaian harian, kartu minggu tampil dengan data sendiri
- [ ] Info Sonavia: versi, nama pemilik, tautan lisensi

## D. Belum dibangun (jangan diuji, belum ada)
- Sumber lossless lewat akun pengguna sendiri
- Keluaran USB DAC bit-perfect
- Pembaruan otomatis dari halaman rilis

## E. Hal yang perlu perangkat keras atau akun Anda
Tidak bisa diuji dari lingkungan pengembangan: USB DAC, akun YouTube Music, akun Spotify, Cast.

</details>
<!-- /SUMBER -->
