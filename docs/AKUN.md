# Akun Sonavia (Firebase) — langkah untuk pemilik

Akun Sonavia memakai **email + kata sandi** lewat Firebase Authentication, dan cadangan pustaka
disimpan di Cloud Firestore (satu dokumen per pengguna). Tanpa SDK tertutup Google, tanpa
`google-services.json`, tanpa Google Sign-In (jadi tidak perlu sidik jari kunci tetap).

Semua langkah bisa dari HP. **Jangan kirim kata sandi akun Google atau Firebase kepada siapa pun.**
Yang diperlukan aplikasi hanya dua nilai publik: **Web API Key** dan **Project ID**.

## 1. Buat proyek
1. Buka https://console.firebase.google.com dan masuk dengan akun Google Anda.
2. **Tambahkan project** → nama `sonavia` → matikan Google Analytics → **Buat project**.
3. Tetap di paket gratis (Spark). Jangan menambahkan kartu atau menaikkan ke Blaze.

## 2. Aktifkan login email
1. Menu **Build → Authentication → Mulai**.
2. Tab **Sign-in method** → **Email/Password** → aktifkan → Simpan.

## 3. Buat database
1. Menu **Build → Firestore Database → Buat database**.
2. Pilih lokasi terdekat (mis. `asia-southeast2` Jakarta), mode **produksi**.
3. Tab **Rules** → hapus isinya → tempel isi file `firebase/firestore.rules` di repo ini → **Publikasikan**.

## 4. Ambil dua nilai publik
1. Ikon roda gigi → **Project settings → General**.
2. Salin **Project ID** (mis. `sonavia-ab12c`).
3. Salin **Web API Key** (di bagian yang sama, bernama "Web API Key").
4. Kirim kedua nilai itu ke chat. Keduanya bukan rahasia (dipakai terbuka di setiap aplikasi
   Firebase); keamanan data dijaga oleh aturan Firestore di langkah 3, bukan oleh menyembunyikan kunci.

## Batas gratis (Spark)
Cukup untuk pemakaian pribadi dan teman. Jika batas harian terlampaui, layanan berhenti sementara
sampai hari berikutnya; Firebase tidak menagih tanpa kartu.

## Yang disimpan dan tidak
Disimpan: email, daftar suka, playlist lokal, pengaturan ringan. Tidak disimpan: kata sandi
(ditangani Firebase), token YouTube/Spotify, cookie.
