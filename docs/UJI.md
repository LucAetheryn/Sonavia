# Daftar uji Sonavia (di HP)

Semua yang tercantum di bawah **belum pernah dijalankan di perangkat nyata**. Emulator CI tidak punya
internet, akun, atau lagu, jadi hanya tampilan dasar yang terbukti lewat foto (`screenshots/main/`).

Cara menguji: unduh APK `arm64-v8a` dari halaman rilis `debug-terbaru`, pasang, lalu centang satu per satu.
Tulis hasilnya (OK / aneh / rusak) beserta foto layar kalau aneh.

## A. Dasar
- [ ] Aplikasi terbuka tanpa tutup sendiri
- [ ] Ikon peluncur berbentuk Jalur (S dengan titik oranye)
- [ ] Teks antarmuka berbahasa Indonesia (tidak ada kalimat Inggris yang mencolok)
- [ ] Navigasi bawah: Beranda, Pustaka, Cari; ikon Setelan di header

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
- [ ] Impor Spotify: login lalu impor satu playlist; jumlah lagu cocok
- [ ] Dengarkan Bersama: buat ruang, gabung dari perangkat lain
- [ ] Profil: level, rangkaian harian, kartu minggu tampil dengan data sendiri
- [ ] Info Sonavia: versi, nama pemilik, tautan lisensi

## D. Belum dibangun (jangan diuji, belum ada)
- Sumber lossless lewat akun pengguna sendiri
- Keluaran USB DAC bit-perfect
- Inspektur Jalur Sinyal penuh (baru dialog dasar)
- Pembaruan otomatis dari halaman rilis

## E. Hal yang perlu perangkat keras atau akun Anda
Tidak bisa diuji dari lingkungan pengembangan: USB DAC, akun YouTube Music, akun Spotify, Cast.
