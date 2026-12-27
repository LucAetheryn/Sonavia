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
3. Tab **Rules** → tempel seluruh isi terbaru `firebase/firestore.rules` dari repository (menggantikan aturan lama) → **Publikasikan**. Aturan ini mempertahankan `users/{uid}` dan menambahkan `profiles/{uid}` serta `usernames/{username}`.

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

Avatar dibuat lokal dari username dan salah satu dari enam gaya. Tidak ada foto profil yang diunggah. Fitur ini tidak menggunakan Firebase Storage, Cloud Functions, atau layanan berbayar; tetap pada paket Spark.

### Menghapus akun
1. Aplikasi meminta kata sandi dan melakukan autentikasi ulang ke Firebase Authentication.
2. Aplikasi menghapus dokumen users/{uid}, profiles/{uid}, dan usernames/{username} dalam satu commit Firestore.
3. Aplikasi meminta Firebase Authentication menghapus akun.
4. Setelah berhasil, sesi akun di perangkat dihapus.

Lagu, playlist, unduhan, dan riwayat yang tersimpan lokal tidak dihapus oleh alur penghapusan akun. Jika langkah terakhir (penghapusan Auth) gagal setelah dokumen Firestore terhapus, aplikasi harus mempertahankan sesi lokal sampai pengguna dapat mencoba lagi; jangan menghapus data lokal sebagai bagian dari retry.

### Pemeriksaan aturan
Aturan terbaru harus dipublikasikan ulang secara manual dari firebase/firestore.rules di Firebase Console → Firestore Database → Rules → Publikasikan. Sampai aturan baru dipublikasikan, aplikasi menampilkan pesan ramah: “Aturan basis data belum diperbarui. Coba lagi nanti.” Aturan baru belum dianggap teruji terhadap server asli sebelum pemilik melakukan publikasi dan uji manual.
