# Perintah kerja desain Sonavia (untuk GPT)

Dokumen ini adalah satu-satunya acuan pekerjaan desain. Semua temuan di sini sudah diperiksa langsung di kode (`main` pada commit `77098fa`) dan di foto CI. Kerjakan SEMUANYA sampai selesai, berurutan, tanpa meminta konfirmasi di tengah jalan. Berhenti hanya jika ada keputusan pemilik yang tercantum di bagian "Keputusan pemilik" dan belum dijawab; dalam kasus itu kerjakan yang lain dulu dan catat di laporan.

Spesifikasi rinci Beranda, Cari, dan Connection Kit sudah pernah dikirim pemilik di percakapan. Isinya tetap berlaku penuh. Dokumen ini menambah dan MENGOREKSI, dan bila ada pertentangan, dokumen ini yang menang.

## 0. Aturan tetap

- Repo `LucAetheryn/Sonavia`, branch `main`. Selalu `git pull --rebase origin main` sebelum mulai dan sebelum push.
- Identitas git: `user.name "Lucky Praditya"`, `user.email "145468267+LucAetheryn@users.noreply.github.com"`. JANGAN menambahkan `Co-Authored-By`, `Claude-Session`, atau "Generated with ..." pada commit. Pesan commit Bahasa Indonesia, singkat.
- Jangan menaruh kredensial, API key rahasia, token, cookie, keystore, atau file akun layanan di repo. Jangan meminta rahasia dari pengguna. Jangan mencatat token/cookie di log.
- Jangan mengubah paket Firebase (tetap Spark). Jangan mengaktifkan layanan berbayar.
- Jangan mengubah logika login, OAuth, cookie, ViewModel, pemutaran, lirik, atau data. Ini pekerjaan tampilan.
- Logo: semua logo SUDAH ADA di repo (`assets/branding/`, `Res.drawable.sonavia_logo_transparent`, `sonavia_icon.svg`). Jangan menggambar logo baru, jangan menambah atau mengubah berkas logo, jangan memakai logo gambar-ulang dengan warna ditulis langsung (mis. `SonaviaJalurMark`).
- Warna selalu lewat `MaterialTheme.colorScheme`. Tidak ada hex baru di layar. Tema: emas champagne `#C9A96A` di hitam hangat `#0A0907` (gelap), ivory champagne hangat (terang, sudah diperbaiki di `77098fa`; jangan dikembalikan ke palet dingin). Teks di atas emas selalu gelap `#1A1407`.
- Judul halaman serif (`FontFamily.Serif`). Isi `typo()` (Poppins). Ikon dari `SonaviaIcons`. Tanpa emoji. Teks Bahasa Indonesia, string baru ke `composeResources/values`.
- Pemilik memakai MODE TERANG di HP-nya. Semua layar harus bagus di terang DAN gelap. Jangan mengubah tema bawaan.
- Pustaka (`LibraryScreen`) DITUNDA oleh pemilik. Jangan mendesain ulang Pustaka. Perbaikan komponen bersama (font, tombol, logo resmi, chevron) tetap boleh mengenainya.

## 1. Kebijakan animasi (pemilik tidak suka animasi)

Temuan terverifikasi:
- `AppNavigationGraph.kt`: transisi sudah `fadeIn(150)` / `fadeOut(100)`. Biarkan, tetapi hapus import `slideInHorizontally`/`slideOutHorizontally` yang tak terpakai.
- `App.kt` ~baris 623-636 dan ~703-708: bilah navigasi dan mini player muncul dengan `enter = fadeIn() + slideInHorizontally()`. Inilah animasi yang terlihat saat keluar dari halaman penuh (bilah "menggeser masuk" dari samping). Ganti menjadi `fadeIn(tween(100))`, `exit = fadeOut(tween(80))`, tanpa geser.
- `AppBottomNavigationBar.kt` ~baris 156: indikator tab memakai `spring(...)`. Ganti `tween(120)` tanpa pantulan.
- `AndroidManifest.xml`: `android:enableOnBackInvokedCallback="true"` di `<application>` dan `<activity>` menyalakan animasi gestur kembali prediktif (layar mengecil). Set `false` pada keduanya. Cek bahwa `BackHandler` dan tombol kembali tetap berfungsi.
- Ganti semua `slideIn*`, `slideOut*`, `expand*`, `shrink*`, `scaleIn`, `scaleOut`, dan `spring(` di UI dengan pudar singkat (`tween` <= 120 ms) atau tanpa animasi. Contoh yang sudah ditemukan: `CollapsingToolbar.kt:188`, `ShareSavedLyricsDialog.kt:118`, `SearchBarTransition.kt:24-29` (260 ms slide vertikal), `LocalPlaylistScreen.kt:1438,1732`, `AlbumScreen.kt:945,987`, `MiniPlayer.kt:447-461` (angka/teks bergeser), serta sisa di `ui/screen`. Jalankan `grep -rn "slideIn\|slideOut\|expandVertically\|shrinkVertically\|expandHorizontally\|shrinkHorizontally\|scaleIn\|scaleOut\|spring(" composeApp/src --include=*.kt` sebelum dan sesudah; hasil akhir harus kosong kecuali pengecualian yang dibenarkan di laporan.
- Pengecualian yang boleh tetap: animasi yang mengikuti jari (geser/ekspansi lembar pemutar penuh, seek bar), bilah progres, dan perubahan ikon putar/jeda. Tanpa pantulan dan tanpa durasi > 200 ms.
- Aplikasi harus terasa ringan. Jangan menambah blur kaca. Hapus efek haze/backdrop yang masih ada di header Pustaka, Cari, dan Setelan kecuali sudah diganti permukaan solid.

Kriteria selesai: tidak ada geser/zoom/pantulan saat berpindah halaman, saat keluar dari halaman penuh, atau saat bilah muncul; dibuktikan lewat grep kosong dan penjelasan jujur bahwa animasi tidak bisa difoto (butuh uji di HP).

## 2. Perbaikan fondasi (satu commit per butir)

1. Teks tombol emas: beri `color = LocalContentColor.current` pada `Text` di dalam setiap `Button`/`FilledTonalButton`/`OutlinedButton` berlatar emas. `ButtonDefaults.contentColor` saja tidak cukup (terbukti di foto). Telusuri penyebab akarnya dan perbaiki di satu tempat bila bisa. Audit SELURUH aplikasi. Perbaikan di `SpotifyLibraryScreen.kt` (commit `077641a`) wajib dipertahankan.
2. Font label: `labelLarge`, `labelMedium`, `labelSmall` (chip, tombol) harus memakai `fontFamily()` aplikasi. Saat ini tombol dan chip jatuh ke Roboto (foto CI) atau font tulisan-tangan di HP pemilik.
3. Ikon `SonaviaIcons`:
   - Chevron: detail aksen membuat ikon tampak seperti `>|` saat diputar. Buat chevron tanpa detail aksen (kanan, kiri, bawah, atas).
   - Cari (magnifier): tampil terputus (lingkaran dengan busur di dalam, gagang terlepas). Perbaiki hingga gagang menyambung ke lingkaran di ukuran 24 dp dan 20 dp.
   - Jeda: titik aksen di tengah membuat ikon tampak seperti `[]·[]`. Hapus titik itu.
   - "Tampilan" di hub Setelan memakai ikon rumah. Tambah ikon tema/palet di `SonaviaIcons` dan pakai di sana.
4. Setelan: hilangkan gradien cokelat di atas layar (latar polos `colorScheme.background`), hapus garis horizontal tipis yang tampak di foto pada y ~945 px (cari sumbernya; juga ada di Dengarkan Bersama), judul baris hub memakai warna teks utama (`onBackground`), bukan teks sekunder.
5. Logo: ganti semua `SonaviaJalurMark` dengan logo resmi `sonavia_logo_transparent`, pastikan terbaca di terang dan gelap (pakai varian resmi lain di `assets/branding` lewat resource per tema bila perlu), lalu hapus `SonaviaJalurMark.kt` bila tak terpakai. Pustaka dan Cari memakainya sekarang.
6. `PlaceholderArt`: satu komposable pengganti sampul (gradien hangat emas/perunggu/tinta + satu bentuk geometri sederhana dipilih dari hash judul; tanpa foto). Dipakai saat sampul belum ada/gagal: Beranda, Cari, pemutar penuh, mini player, daftar. Foto CI pemutar saat ini menampilkan kotak sampul KOSONG.
7. Alat pengembang upstream tampil di build pengguna: ikon "DEV" di kanan atas layar login (YouTube Music dan Spotify) dan tombol melayang hijau cookie di login Spotify (`DevCookieLogInBottomSheet`, warna `0xFF40D96A`) yang menimpa teks halaman. Sembunyikan keduanya di build rilis (tampil hanya di debug). Jangan mengubah pengambilan cookie otomatis.
8. Sisa upstream: hapus `SimpMusicChartButton` dan tautan `https://chart.simpmusic.org` (`SearchScreen.kt:~699`, `GridLibraryPlaylist.kt:~319`); hapus kode mati `BlogPromoDialog.kt` beserta string `blog_promo_message`; `App.kt:~1012` membuka `simpmusic.org/download`: hapus atau ganti dengan halaman rilis `https://github.com/LucAetheryn/Sonavia/releases`; `import_data_intro` dan `import_invalid_file` menyebut `simpmusic.org/tools`: buat netral tanpa tautan situs upstream, dan sesuaikan `SettingScreen.kt:3070-3081` yang memotong string itu. Jangan menghapus penanganan deep link `simpmusic.org` (itu perilaku, bukan promosi).

## 3. Layar (satu commit per layar)

Urutan: Beranda, Cari, Kamu, Setelan, Dengarkan Bersama, Akun Sonavia, Pemutar, lalu Connection Kit. Untuk Beranda dan Cari ikuti prompt pemilik dengan koreksi di bawah.

**Beranda** (`HomeScreen.kt`, struktur rak YouTube Music dan `HomeViewModel` TIDAK diubah). Header: sapaan besar serif, tombol setelan bulat 44 dp bergaris tipis emas (aksi menu tetap). Logo di header sudah logo resmi; biarkan. Keadaan offline: tombol "Coba lagi" sekarang berwarna krem berfont Roboto; jadikan EMAS penuh teks gelap, ikon awan beraksen emas, judul serif. Rak: judul semibold, tautan "Lihat semua" emas, tile 14-16 dp, mono untuk angka. Redam cahaya gradien warna-sampul di rak pertama agar tetap matte dan terbaca. Mini player dan bilah navigasi: gaya pil melayang (bentuk sudah ada; poles saja).

**Cari** (`SearchScreen.kt`). Tepat LIMA chip: Semua, Lagu, Album, Artis, Playlist (filter sejak `1da52cd`; jangan ubah logika; `VIDEOS`, `FEATURED_PLAYLISTS`, `PODCASTS` tetap tersembunyi). Empat keadaan (kosong/mood, riwayat, saran, hasil) plus tanpa-hasil dan galat. Hapus efek blur/haze kolom cari. Tanpa tag "Lokal/YT Music" palsu. Tanpa baris merek, atau logo resmi bila foto menunjukkan header terlalu kosong.

**Kamu** (`ProfileScreen.kt`): judul "Profil" saat ini sans ExtraBold 30 sp berwarna tetap `Ink`, dan ada tanda kembali kecil `‹` padahal ini tab root. Ubah: judul serif "Kamu", hapus tanda kembali (tab root), semua warna lewat `colorScheme`. Teks "Belum masuk. Masuk lewat Pengaturan": ganti menjadi tombol emas "Masuk atau buat akun" yang membuka `AccountDestination`; bila sudah masuk tampilkan email. Tambah baris jalan pintas berikon: "Pustaka Spotify" (`SpotifyLibraryDestination`), "Dengarkan Bersama" (`ListenTogetherDestination`), "Setelan" (`SettingsDestination`), "Info Sonavia" (`InfoSonaviaDestination`). Kartu level/rangkaian dipertahankan; data tetap dari `ProfileViewModel`, tanpa angka karangan.

**Setelan:** selesai di butir 2.4; tambahkan foto bagian "Layanan terhubung" memakai status (lihat Connection Kit).

**Dengarkan Bersama** (`ListenTogetherScreen.kt`): judul sans besar jadi serif seperti halaman lain; hapus gradien cokelat atas; tombol "Pindai kode QR" dan "Gabung ke ruang" outline EMAS tipis, teks terbaca; kolom kode 8 kotak tetap; ruang bawah cukup agar teks tidak tertutup bilah navigasi. Pertahankan keterangan server pihak ketiga (itu pengungkapan privasi).

**Akun Sonavia** (`AccountScreen.kt`): tombol "Buat akun" hampir tak terlihat (garis nyaris sama dengan latar); beri outline emas tipis. Tombol "Masuk" nonaktif berfont Roboto abu-abu; ikuti font aplikasi dan buat keadaan nonaktif terbaca. Tambah tombol mata tampil/sembunyi pada kolom kata sandi. Logika Firebase tidak diubah.

**Pemutar** (`player/content/*`): `PlaceholderArt` untuk sampul kosong; ikon jeda diperbaiki (2.3); "Jalur sinyal" tetap; pratinjau CI pemutar memperlihatkan bilah navigasi menimpa baris tombol bawah, periksa apakah itu hanya artefak pratinjau (pemutar penuh tidak boleh menampilkan bilah navigasi) dan perbaiki bila nyata.

**Connection Kit** (YouTube Music, Spotify, Discord, Last.fm, ListenBrainz, Impor): ikuti prompt Connection Kit pemilik, dengan koreksi: tanpa logo/warna merek pihak ketiga; tanpa kolom "tempel tautan" dan tanpa daftar hasil per lagu (datanya tidak ada; `ImportResult` hanya berisi hitungan); Impor memakai dua sumber nyata (akun Spotify, file). Pesan galat Spotify 429 sudah dibuat jelas (jam), jangan ditimpa.

## 4. Foto CI (wajib, dikerjakan bersamaan)

Temuan: nama berkas foto TIDAK sesuai isi. `02-cari.png` sebenarnya layar Profil/Kamu, `05-profil.png` sebenarnya Setelan, `06-info.png` sebenarnya Pustaka. Hasilnya, layar Cari belum pernah difoto sama sekali. Perbaiki `scripts/ci/screenshots.sh` agar nama = isi, dan tambahkan pratinjau (data contoh, tanpa jaringan/token; pola `kind` di `App.kt`) untuk: Beranda berisi data, Beranda offline, Cari (riwayat, saran, hasil, tanpa hasil), Kamu, Setelan hub + satu bagian, Dengarkan Bersama, Akun Sonavia, Pemutar dengan dan tanpa sampul, Jalur sinyal, Spotify belum/sudah terhubung, tiap layar Connection Kit, Impor (awal, berjalan, hasil, galat). Tambahkan parameter pratinjau untuk memaksa tema TERANG (jangan mengubah pengaturan pengguna) dan foto semua layar utama di KEDUA tema.

## 5. Kriteria selesai dan laporan

Selesai bila SEMUA benar:
1. `Build APK debug` dan `Build APK rilis uji` hijau pada commit terakhir.
2. Setiap foto CI diperiksa satu per satu (gelap dan terang) dan dicatat: teks tombol terbaca, font Poppins, ikon benar, kartu tampak jelas di terang, tidak ada gradien cokelat/garis aneh, logo resmi, tidak ada alat DEV.
3. Grep animasi kosong (bagian 1). Grep `Color(0x` baru di layar kosong. Grep `simpmusic.org` hanya tersisa pada deep link yang disengaja.
4. Tidak ada commit dengan trailer terlarang; riwayat hanya satu penulis.

Laporan akhir (jujur, ringkas): daftar commit; apa yang TERBUKTI (build + foto, sebutkan nama foto); apa yang BELUM terbukti dan tidak bisa dibuktikan dari CI (HP asli, animasi nyata, login nyata ke layanan, impor nyata, font sistem HP pemilik, mode terang di perangkat); keputusan yang menunggu pemilik. Jangan menyatakan selesai sebelum butir 1-4 terpenuhi, dan jangan menulis "sempurna" tanpa bukti foto.

## Keputusan pemilik (jangan ditebak)

- Gestur kembali prediktif dimatikan (bagian 1). Bila pemilik ingin animasi kembali bawaan Android, nyalakan lagi.
- Fitur "tempel tautan playlist Spotify": butuh layanan server, TIDAK dibuat.
- Sumber lossless (Tidal) bergantung pada kredensial dari repo pembuat asli: jangan disentuh.
- Daftar playlist Spotify bergantung pada akses tidak resmi dan bisa diblokir Spotify; jangan menjanjikannya selalu berfungsi.
