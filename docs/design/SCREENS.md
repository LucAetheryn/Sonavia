<div align="center"><picture><source media="(max-width: 600px)" srcset="../../assets/docs/layar-mobile.svg"><img src="../../assets/docs/layar-desktop.svg" width="100%" alt="Layar"></picture></div>

<div align="center"><img src="../../assets/line.svg" width="100%" alt=""></div>

<!-- CARDS -->
<div align="center">
<img src="../../assets/docs/layar/01.svg" width="100%" alt="Desain target layar Sonavia">
<img src="../../assets/docs/layar/02.svg" width="100%" alt="Aturan penerapan">
<img src="../../assets/docs/layar/03.svg" width="100%" alt="Keputusan pemilik: navigasi bawah (21 Des 2026)">
<img src="../../assets/docs/layar/04.svg" width="100%" alt="Aturan wajib: ikon Sonavia (21 Des 2026)">
</div>

<!-- SUMBER (teks asli; dipakai skrip scripts/docs/render_docs.py untuk membuat ulang kartu) -->
<details>
<summary>Teks biasa</summary>

# Desain target layar Sonavia

Sebelas mockup di `docs/design/screens/` adalah **desain target** (gambar rancangan, isi berupa data contoh seperti "Judul Lagu"). Ini bukan tangkapan layar aplikasi. Implementasi harus mengikuti tata letak, hierarki, dan token di `DESIGN.md`, tetapi data harus asli dan fitur yang belum ada tidak boleh ditampilkan seolah-olah ada.

Navigasi bawah: lihat bagian "Keputusan pemilik: navigasi bawah" di akhir berkas ini (bukan empat tab). Profil dan Info Sonavia dibuka dari Setelan.

| # | Layar | Berkas | Unsur utama |
|---|---|---|---|
| 1 | Beranda | `01-beranda.jpg` | Logo S + nama, tombol setelan; sapaan menurut jam (Selamat pagi/siang/sore/malam); "Lanjutkan mendengarkan" (baris kartu sampul + judul + artis); "Playlist kamu" (ubin gradien dengan ikon dan jumlah lagu); "Diputar baru-baru ini" (daftar + durasi + menu); kartu kosong dengan tombol "Impor dari Spotify" dan "Cari lagu"; mini player; navigasi bawah |
| 2 | Cari | `02-cari.jpg` | Kolom cari dengan tombol hapus; chip Semua/Lagu/Album/Artis/Playlist; "Pencarian terakhir" + hapus semua; hasil dengan label sumber (YT Music / Lokal); keadaan kosong + tombol "Impor playlist" |
| 3 | Pustaka | `03-pustaka.jpg` | Judul + tombol tambah; tab Playlist/Album/Artis/Unduhan; urutan (dropdown) dan pilihan kisi/daftar; kartu 2 kolom; keadaan kosong dengan "Buat playlist" dan "Impor dari Spotify" |
| 4 | Sedang Diputar | `04-sedang-diputar.jpg` | Sampul besar membulat; judul, artis, suka, menu; bilah progres + waktu (mono); kontrol acak/sebelumnya/putar/berikutnya/ulang; empat ubin Lirik, Antrean, Keluaran, Pewaktu; chip sumber dan kualitas |
| 5 | Lirik | `05-lirik.jpg` | Kepala kecil (sampul, judul, artis), saklar Tersinkron; baris aktif tebal dengan penanda oranye, baris lain redup; kontrol bawah |
| 6 | Antrean | `06-antrean.jpg` | Lembar bawah: Acak antrean, Hapus semua; kartu "Sedang diputar" bergaris oranye; daftar "Berikutnya" dengan pegangan seret dan tombol hapus; saklar "Putar lagu serupa setelah antrean habis" |
| 7 | Detail Playlist | `07-detail-playlist.jpg` | Sampul, lencana PLAYLIST, judul, jumlah dan durasi, chip sumber; tombol Putar, Acak, Unduh, Suka, menu; daftar bernomor dengan status unduhan |
| 8 | Impor Spotify | `08-impor-spotify.jpg` | Tiga langkah (Tempel tautan, Cocokkan lagu, Simpan); kolom tautan + tombol Tempel; catatan playlist harus publik; hasil Cocok / Perlu dicek (Ganti) / Tidak ditemukan; pesan galat; tombol "Simpan sebagai playlist" |
| 9 | Dengarkan Bersama | `09-dengarkan-bersama.jpg` | Kartu ruang: status Tersinkron, kode ruang + salin, avatar peserta dengan tanda Host; "Antrean Bersama" dengan penambah per lagu; "Keluar dari ruang" |
| 10 | Suara & Keluaran | `10-suara-keluaran.jpg` | Daftar keluaran (speaker, Bluetooth, USB DAC) dengan status; saklar Bit-perfect; equalizer (preset, preamp, slider pita); ReplayGain, Gapless, slider Crossfade |
| 11 | Setelan | `11-setelan.jpg` | Kelompok Akun & sinkron, Pemutaran, Unduhan, Tampilan (tema Otomatis/Terang/Gelap, warna aksen), Tentang |

## Aturan penerapan
1. **Data asli.** Jangan memasang teks contoh. Kartu kosong tampil hanya saat memang kosong.
2. **Jangan menampilkan klaim yang tidak benar.** Chip "FLAC 24-bit / 96 kHz", label "Lokal", saklar Bit-perfect, dan "Kualitas unduhan FLAC" hanya boleh muncul atau aktif jika fiturnya sudah ada dan datanya terbaca (lihat `STATUS.md`). Sampai itu, sembunyikan atau tandai "segera".
3. **Equalizer.** Mockup menampilkan 11 slider dengan label "4k" dua kali. Itu salah gambar. Pakai jumlah pita yang sebenarnya dari mesin audio (10 pita: 31, 62, 125, 250, 500, 1k, 2k, 4k, 8k, 16k).
4. **Warna aksen.** Aksen bawaan dan identitas merek adalah oranye `#C9A96A`. Pilihan warna lain di Setelan boleh ada sebagai kustomisasi, tetapi layar, ikon, dan gambar promosi tetap memakai oranye.
5. **Logo pihak ketiga.** Ikon YouTube dan Spotify di mockup hanya penanda sumber. Pakai glyph netral atau teks, jangan tampilkan seolah Sonavia produk mereka, dan pertahankan pernyataan non-afiliasi.
6. **Teks Indonesia.** Semua teks antarmuka berbahasa Indonesia seperti di mockup.
7. **Profil dan Info Sonavia** sudah ada (`ProfileScreen`, `InfoSonaviaScreen`). Letakkan pintu masuknya di kartu "Akun & sinkron" pada Setelan.

## Keputusan pemilik: navigasi bawah (21 Des 2026)

Navigasi bawah TETAP seperti semula (bar melayang gaya liquid-glass dengan Beranda / Pustaka / Cari), bukan bar empat tab. `AppBottomNavigationBar` empat tab dan perubahan `useFoldingBar` di `App.kt` harus dikembalikan. Yang boleh diubah hanya warna (Emas Champagne), label berbahasa Indonesia, dan ikon dari set Sonavia. Setelan tetap dibuka dari ikon di header Beranda dan dari Pustaka, seperti upstream.

## Aturan wajib: ikon Sonavia (21 Des 2026)

Semua ikon antarmuka memakai set di `docs/design/icons/` (25 ikon: home, search, library, play, pause, next, prev, shuffle, repeat, queue, lyrics, heart, download, together, eq, output, speaker, settings, import, more, close, chevron, check, timer, note). Jangan pakai `Icons.Rounded/Filled/Default` Material maupun `ui/icon/*` upstream untuk ikon yang ada di set ini.

- Grid 24x24, garis 1,75 px, ujung dan sambungan bulat, tanpa isi (kecuali titik).
- Warna garis utama mengikuti warna teks/tema (`LocalContentColor`). Bagian aksen kecil memakai warna aksen (#C9A96A gelap, #9A7330 terang); di atas tombol berlatar aksen, aksen memakai warna teks tombol.
- Implementasi: satu berkas `SonaviaIcons.kt` berisi `ImageVector` (path stroke) per ikon, dua lapis warna (utama dan aksen). Pakai lewat `Icon(imageVector = SonaviaIcons.Home, ...)`. Ukuran: 24 dp navigasi bawah, 28 dp kontrol pemutar, 20 dp daftar, terbaca di 16 dp.
- Ikon di luar set (misalnya Spotify, YouTube) hanya sebagai penanda sumber, lihat aturan 5.
- Urutan penggantian: navigasi bawah, header Beranda/Pustaka/Cari, kontrol pemutar mini dan penuh, Setelan, Playlist, Antrean, Lirik.

</details>
<!-- /SUMBER -->
