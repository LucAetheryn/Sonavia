# Profil dan Profil Publik: spesifikasi tampilan (sisa pekerjaan)

Backend sudah ada: `data/account/SonaviaProfile.kt`, `SonaviaProfileClient.kt`, aturan di `firebase/firestore.rules`.
Dokumen ini memuat spesifikasi UI dan logika yang belum dikerjakan. Gaya: emas sampanye di atas hitam hangat
(gelap) dan gading hangat (terang), warna lewat `MaterialTheme.colorScheme`, judul serif, tanpa animasi
(fade maksimal 120 ms), tanpa foto profil (paket Spark, avatar dibuat dari kode), teks Indonesia dengan "kamu".
Teks pada tombol emas memakai `LocalContentColor.current`.

## Halaman Profil (layar penuh, tanpa bottom navigation)
- Bar atas: chevron kembali kiri, judul "Profil" serif tengah.
- Avatar generated 112-128 dp: cakram gradasi emas ke tinta hangat, cincin emas tipis, inisial dua huruf serif krem,
  garis gelombang halus di bagian bawah (teknik sinus seperti `PlaceholderArt.kt`). Enam gaya dari `avatarStyle`,
  deterministik dari `avatarSeed(username, style)`.
- Pil outline emas "Ganti avatar" membuka sheet enam pilihan (terpilih bercincin emas tebal) dan "Simpan".
- Nama tampilan (serif tebal), "@nama" (muted), email (mono kecil muted).
- Kartu 1: "Nama tampilan" dan "Nama pengguna" (ikon dalam kotak bulat-persegi emas redup, nilai muted di kanan, chevron).
  Sheet nama pengguna: kolom berawalan "@", status langsung ("Tersedia" emas, "Sudah dipakai" / "Tidak valid" merah redup,
  "Memeriksa..." muted), aturan "3 sampai 20 karakter: huruf kecil, angka, titik, garis bawah", pil emas "Simpan"
  (nonaktif bila tidak valid atau tidak berubah). Pemeriksaan ketersediaan ditunda 400 ms setelah berhenti mengetik.
- Kartu 2: saklar "Tampilkan statistik di profil publik" (mati bawaan; keterangan "Tidak ada yang terlihat orang lain
  sebelum kamu menyalakannya."), pemisah, baris "Lihat profil publik" (ikon diagram batang, chevron).
- Kartu 3 (hanya teks merah redup, tanpa isian merah): "Keluar" (dengan konfirmasi singkat) dan "Hapus akun".
- Sheet "Hapus akun Sonavia?": pegangan seret, judul serif, teks "Cadangan di awan dan akunmu dihapus permanen. Lagu dan
  playlist di perangkat ini tetap ada.", kolom kata sandi (gembok kiri, "Masukkan kata sandi", tombol mata), tombol
  "Batal" (outline emas) dan "Hapus permanen" (pil emas penuh). Nonaktif bila sandi kosong; saat proses tampil
  "Menghapus..." dan tolak ketukan ganda; sukses: hapus sesi DataStore, kembali ke tab Kamu belum masuk, pesan
  "Akun dihapus." Bila langkah akhir (hapus Auth) gagal, tampilkan galat dan izinkan mengulang. Data lokal tidak dihapus.
- Belum masuk: "Masuk untuk mengatur profil" dengan tombol emas "Masuk atau buat akun" (AccountDestination).
- Profil dibuat otomatis saat halaman pertama dibuka (nama awal dari email via `usernameFromEmail`/`displayNameFromEmail`).

## Pintu masuk (satu-satunya perubahan di layar lain)
- Hub Setelan: kartu akun di paling atas. Masuk: avatar 44 dp, nama, "@nama", chevron ke Profil; baris "Cadangkan sekarang"
  ("Terakhir dicadangkan: ..." atau "belum pernah") dan "Pulihkan dari akun" (fungsi yang sudah ada). Belum masuk:
  "Masuk atau buat akun" dengan pil emas kecil "Masuk". Jangan ubah kartu hub lain.
- Tab Kamu: bila masuk, header avatar membuka Profil. Jangan ubah hal lain.

## Halaman Profil Publik (pratinjau milik sendiri; halaman penuh gaya sheet)
- Chevron kembali, judul "Profil Publik" serif, chip bergaris emas "Pratinjau: begini orang lain melihatnya".
- Avatar 104 dp, nama serif tebal, "@nama", "Bergabung Desember 2026" (mono kecil, dari `joinedAt`).
- Kartu "RANGKAIAN HARIAN" (label mono kapital): titik emas dan "N hari", tanpa ikon api.
- Kartu dua baris: "Sebulan terakhir" "N menit", "Diputar" "N kali" (nilai mono).
- "Lagu andalan" (label "30 hari"): hingga lima baris (nomor, PlaceholderArt kecil, judul, artis).
- "Artis andalan": hingga lima avatar bulat inisial dengan nama.
- Kartu "YANG TAMPIL": saklar Rangkaian harian, Waktu dengar, Lagu andalan, Artis andalan (ubah `show` dan snapshot);
  nonaktif dengan teks "Nyalakan statistik di Profil dulu" bila saklar induk mati.
- Pil emas penuh "Bagikan profil": gambar kartu profil (pakai infrastruktur berbagi gambar Wrapped/struk, judul "SONAVIA")
  lalu lembar berbagi Android dengan teks "@nama di Sonavia". Tanpa tautan web.
- Catatan: "Hanya yang kamu nyalakan yang terlihat. Riwayat lengkapmu tetap di perangkat."
- Keadaan mati: "Profil publikmu mati" + "Nyalakan di Profil untuk membagikan statistik" + tombol "Buka pengaturan profil".
  Data kurang: "Belum cukup data".
- Snapshot statistik diambil dari analytics asli (rangkaian harian memakai perhitungan AnalyticsScreen; menit dan putar
  30 hari; lima lagu dan lima artis teratas 30 hari). Hanya bagian yang saklarnya menyala. Saklar induk mati: tulis
  `public=false` dan kosongkan semua snapshot di server. Perbarui saat halaman dibuka dan setelah saklar berubah,
  jangan di tiap putaran lagu.

## Foto CI (route pratinjau offline, dua tema, data contoh hanya untuk pratinjau)
Profil, sheet Ganti avatar, sheet Nama pengguna, sheet Hapus akun, Profil Publik menyala, Profil Publik mati,
kartu akun Setelan masuk dan belum masuk.

## Tes
Pembuat snapshot (saklar mati tidak menyertakan bagian, batas lima, induk mati menghasilkan snapshot kosong),
logika debounce/status nama pengguna bila dapat diuji, dan tes yang sudah ada tetap hijau.
