<div align="center"><picture><source media="(max-width: 600px)" srcset="../assets/docs/akun-mobile.svg"><img src="../assets/docs/akun-desktop.svg" width="100%" alt="Akun"></picture></div>

<div align="center"><img src="../assets/line.svg" width="100%" alt=""></div>

<!-- CARDS -->
<div align="center">
<img src="../assets/docs/akun/01.svg" width="100%" alt="Akun Sonavia (Firebase) — langkah untuk pemilik">
<img src="../assets/docs/akun/02.svg" width="100%" alt="1. Buat proyek">
<img src="../assets/docs/akun/03.svg" width="100%" alt="2. Aktifkan login email">
<img src="../assets/docs/akun/04.svg" width="100%" alt="3. Buat database">
<img src="../assets/docs/akun/05.svg" width="100%" alt="4. Ambil dua nilai publik">
<img src="../assets/docs/akun/06.svg" width="100%" alt="5. Publikasikan ulang aturan profil">
<img src="../assets/docs/akun/07.svg" width="100%" alt="Batas gratis (Spark)">
<img src="../assets/docs/akun/08.svg" width="100%" alt="Yang disimpan dan tidak">
<img src="../assets/docs/akun/09.svg" width="100%" alt="Profil Sonavia, privasi, dan penghapusan akun">
<img src="../assets/docs/akun/10.svg" width="100%" alt="Model data profil dan uji aturan">
</div>

<!-- SUMBER (teks asli; dipakai skrip scripts/docs/render_docs.py untuk membuat ulang kartu) -->
<details>
<summary>Teks biasa</summary>

# Akun Sonavia (Firebase) — langkah untuk pemilik

Akun Sonavia memakai **email + kata sandi** lewat Firebase Authentication, dan cadangan pustaka
disimpan di Cloud Firestore (satu dokumen per pengguna). Tanpa SDK tertutup Google, tanpa
`google-services.json`, tanpa Google Sign-In (jadi tidak perlu sidik jari kunci tetap).

Semua langkah bisa dari HP. **Jangan kirim kata sandi akun Google atau Firebase kepada siapa pun.**
Yang diperlukan aplikasi hanya dua nilai publik: **Web API Key** dan **Project ID**.

## 1. Buat proyek
1. Buka https://console.firebase.google.com dan masuk dengan akun Google kamu.
2. **Tambahkan project** → nama `sonavia` → matikan Google Analytics → **Buat project**.
3. Tetap di paket gratis (Spark). Jangan menambahkan kartu atau menaikkan ke Blaze.

## 2. Aktifkan login email
1. Menu **Build → Authentication → Mulai**.
2. Tab **Sign-in method** → **Email/Password** → aktifkan → Simpan.

## 3. Buat database
1. Menu **Build → Firestore Database → Buat database**.
2. Pilih lokasi terdekat (mis. `asia-southeast2` Jakarta), mode **produksi**.
3. Tab **Rules** → tempel seluruh isi terbaru `firebase/firestore.rules` dari repository (menggantikan aturan lama) → **Publikasikan**. Aturan ini mempertahankan users/{uid} dan mencakup profiles/{uid}, usernames/{username}, serta profileMedia/{uid}.

## 4. Ambil dua nilai publik
1. Ikon roda gigi → **Project settings → General**.
2. Salin **Project ID** (mis. `sonavia-ab12c`).
3. Salin **Web API Key** (di bagian yang sama, bernama "Web API Key").
4. Kirim kedua nilai itu ke chat. Keduanya bukan rahasia (dipakai terbuka di setiap aplikasi
   Firebase); keamanan data dijaga oleh aturan Firestore di langkah 3, bukan oleh menyembunyikan kunci.

## 5. Publikasikan ulang aturan profil

Setiap kali aturan `firebase/firestore.rules` berubah, kamu perlu menempelkannya ulang secara manual:
1. Buka **Firebase Console → Firestore Database → Rules**.
2. Salin seluruh isi `firebase/firestore.rules` dari branch `main` repository Sonavia.
3. Ganti seluruh isi editor Rules dengan aturan tersebut, lalu tekan **Publikasikan**.
4. Tunggu sampai publikasi selesai. Jika aplikasi masih memakai aturan lama, aplikasi akan menampilkan pesan: **“Aturan basis data belum diperbarui. Coba lagi nanti.”**

`users/{uid}` tetap khusus cadangan dengan field `backup` dan `updatedAt`. Profil berada di `profiles/{uid}`; keunikan nama pengguna dijaga `usernames/{username}`. Snapshot hanya disimpan saat profil publik aktif dan saklar terkait menyala. Dokumen profil tidak menyimpan URL gambar.

## Batas gratis (Spark)
Cukup untuk pemakaian pribadi dan teman. Jika batas harian terlampaui, layanan berhenti sementara
sampai hari berikutnya; Firebase tidak menagih tanpa kartu.

## Yang disimpan dan tidak
Disimpan: email, daftar suka, playlist lokal, pengaturan ringan. Tidak disimpan: kata sandi
(ditangani Firebase), token YouTube/Spotify, cookie.


## Profil Sonavia, privasi, dan penghapusan akun

Data profil disimpan terpisah dari dokumen cadangan:
- profiles/{uid}: nama tampilan, username, gaya avatar generated, waktu bergabung, status publik, saklar visibilitas, dan snapshot statistik terbatas.
- usernames/{username}: reservasi satu field uid untuk memastikan nama pengguna unik.
- users/{uid} tetap khusus cadangan dengan field backup dan updatedAt; jangan mengubah bentuk dokumen ini.

Profil publik mati secara bawaan. Saat saklar induk mati, aplikasi mengirim public=false dan menghapus semua field snapshot statistik dari dokumen profil. Saat aktif, hanya bagian yang saklarnya dinyalakan yang disimpan. Snapshot diperbarui ketika halaman Profil/Profil Publik dibuka dan ketika saklar berubah, bukan pada setiap putaran lagu. Judul lagu dan nama artis pada snapshot adalah teks dari riwayat lokal 30 hari terakhir; URL gambar/sampul tidak disimpan.

Avatar bawaan tetap dibuat lokal dari username dan salah satu dari enam gaya. Aturan profileMedia/{uid} disiapkan untuk foto avatar dan sampul Base64 (avatar maksimal 70.000 karakter, sampul maksimal 300.000 karakter); pemilik dapat membaca/menulis dan pengguna lain membaca hanya saat profil publik. Pemilih album, cropper, penyimpanan berkas lokal, sinkronisasi Base64, dan composable foto bersama BELUM terhubung pada checkpoint ini. Tidak menggunakan Firebase Storage, Cloud Functions, atau layanan berbayar; tetap pada paket Spark.

### Menghapus akun
1. Aplikasi meminta kata sandi dan melakukan autentikasi ulang ke Firebase Authentication.
2. Aplikasi menghapus dokumen users/{uid}, profiles/{uid}, profileMedia/{uid}, dan usernames/{username} dalam satu commit Firestore.
3. Aplikasi meminta Firebase Authentication menghapus akun.
4. Setelah berhasil, sesi akun di perangkat dihapus.

Lagu, playlist, unduhan, dan riwayat yang tersimpan lokal tidak dihapus oleh alur penghapusan akun. Jika langkah terakhir (penghapusan Auth) gagal setelah dokumen Firestore terhapus, aplikasi harus mempertahankan sesi lokal sampai pengguna dapat mencoba lagi; jangan menghapus data lokal sebagai bagian dari retry.

### Pemeriksaan aturan
Aturan terbaru harus dipublikasikan ulang secara manual dari firebase/firestore.rules di Firebase Console → Firestore Database → Rules → Publikasikan. Sampai aturan baru dipublikasikan, aplikasi menampilkan pesan ramah: “Aturan basis data belum diperbarui. Coba lagi nanti.” Aturan baru belum dianggap teruji terhadap server asli sebelum pemilik melakukan publikasi dan uji manual.


## Model data profil dan uji aturan

Bentuk data profil baru (terpisah dari cadangan):
- `profiles/{uid}`: `displayName` string 1–40 karakter; `username` string 3–20 karakter (huruf kecil, angka, titik, garis bawah; tidak boleh titik di awal/akhir atau titik berurutan); `avatarStyle` integer 0–5; `joinedAt` integer epoch-milliseconds; `public` boolean (default false); `show` map empat boolean: `streak`, `minutes`, `topSongs`, `topArtists`.
- Snapshot opsional: `streakDays`, `minutes30d`, `plays30d`, `topSongs` (maksimal lima map teks `title` dan `artist`), dan `topArtists` (maksimal lima string). Field snapshot hanya ditulis saat `public=true` dan saklar bagian terkait aktif. Tidak ada URL gambar/sampul.
- `usernames/{username}`: hanya satu field `uid` string. Reservasi dan perubahan nama pengguna memakai precondition dan commit atomik.
- `users/{uid}` tetap hanya untuk `backup` dan `updatedAt`; jangan menambahkan profil ke dokumen cadangan.

### Publikasikan ulang aturan Firestore
Setelah perubahan kode masuk ke main:
1. Buka Firebase Console dan pilih project Sonavia.
2. Buka **Firestore Database → Rules**.
3. Salin seluruh isi file `firebase/firestore.rules` dari branch `main`, tempel menggantikan aturan lama, lalu tekan **Publish**.
4. Tunggu aturan aktif, kemudian jalankan checklist akun di perangkat. Jangan mengirim kata sandi atau token kepada siapa pun.

Jika aturan belum dipublikasikan, aplikasi menampilkan “Aturan basis data belum diperbarui. Coba lagi nanti.” Dokumen cadangan tidak berubah.

### Uji Firebase Emulator di CI
Workflow Debug menjalankan job **Uji aturan Firestore (Emulator)** memakai Firebase CLI dan `@firebase/rules-unit-testing`. Skenario mencakup pemilik vs pengguna lain, profil privat/publik, larangan list username, dua pengguna berebut nama yang sama, rename atomik, batas field/snapshot, akses ditolak, serta retry penghapusan tiga dokumen. Uji Emulator tidak mempublikasikan aturan ke project Firebase asli dan tidak menggantikan uji manual setelah Publish.

### Batas paket dan privasi
Tetap pada Firebase Spark. Tidak menggunakan Firebase Storage, Cloud Functions, layanan berbayar, atau upload foto profil. Avatar dihasilkan lokal dari username dan pilihan gaya. Kata sandi hanya dikirim untuk autentikasi ulang ke Firebase Authentication dan tidak dicatat ke log. Penghapusan akun menghapus dokumen cloud dan akun Auth; data lagu, playlist, unduhan, dan riwayat di perangkat tidak dihapus.


### Media profil — perubahan aturan 27 Desember 2026

- profileMedia/{uid} hanya mengizinkan field avatar, cover, updatedAt; avatar string maksimal 70.000 karakter, cover string maksimal 300.000 karakter, updatedAt integer.
- Pemilik dapat get/create/update/delete. Pengguna lain hanya dapat get ketika profiles/{uid}.public == true; list selalu ditolak.
- Setelah aturan ini masuk ke main, publikasikan ulang seluruh firebase/firestore.rules melalui Firestore Database → Rules → Publish. Emulator CI bukan publikasi server asli.
- UI Android Photo Picker/crop, berkas lokal, sinkronisasi Base64, dan fallback gambar belum terimplementasi pada checkpoint ini.

</details>
<!-- /SUMBER -->
