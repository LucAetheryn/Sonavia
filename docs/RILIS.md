<div align="center"><picture><source media="(max-width: 600px)" srcset="../assets/docs/rilis-mobile.svg"><img src="../assets/docs/rilis-desktop.svg" width="100%" alt="Rilis"></picture></div>

<div align="center"><img src="../assets/line.svg" width="100%" alt=""></div>

<!-- CARDS -->
<div align="center">
<img src="../assets/docs/rilis/01.svg" width="100%" alt="Rilis dengan kunci tetap (langkah untuk pemilik)">
<img src="../assets/docs/rilis/02.svg" width="100%" alt="1. Buat kunci (di HP lewat Termux)">
<img src="../assets/docs/rilis/03.svg" width="100%" alt="2. Ubah menjadi teks">
<img src="../assets/docs/rilis/04.svg" width="100%" alt="3. Simpan di GitHub Secrets">
<img src="../assets/docs/rilis/05.svg" width="100%" alt="4. Selesai">
</div>

<!-- SUMBER (teks asli; dipakai skrip scripts/docs/render_docs.py untuk membuat ulang kartu) -->
<details>
<summary>Teks biasa</summary>

# Rilis dengan kunci tetap (langkah untuk pemilik)

Selama kunci penandatangan berganti di setiap build, pengguna harus **menghapus** Sonavia lama
sebelum memasang yang baru. Dengan kunci tetap milik Anda, APK baru bisa dipasang **di atas** yang
lama tanpa kehilangan data.

Kunci ini rahasia. **Jangan kirim ke siapa pun (termasuk ke chat ini) dan jangan taruh di repo.**
Simpan cadangannya di tempat aman: jika hilang, pengguna harus hapus dan pasang ulang.

## 1. Buat kunci (di HP lewat Termux)
Pasang Termux (dari F-Droid), lalu:

    pkg install openjdk-21
    keytool -genkeypair -v -keystore sonavia.jks -alias sonavia \
      -keyalg RSA -keysize 4096 -validity 10000

Isi kata sandi dan nama saat diminta. **Catat kata sandinya.**

## 2. Ubah menjadi teks
    base64 -w0 sonavia.jks > sonavia.b64
Salin isi `sonavia.b64` (satu baris panjang).

## 3. Simpan di GitHub Secrets
Repositori → Settings → Secrets and variables → Actions → New repository secret. Buat empat:

| Nama | Isi |
|---|---|
| `SONAVIA_KEYSTORE_BASE64` | isi `sonavia.b64` |
| `SONAVIA_KEYSTORE_PASSWORD` | kata sandi keystore |
| `SONAVIA_KEY_ALIAS` | `sonavia` |
| `SONAVIA_KEY_PASSWORD` | kata sandi kunci (sama jika Anda tidak membedakan) |

## 4. Selesai
Build rilis berikutnya otomatis memakai kunci itu (lognya menulis "Memakai kunci tetap pemilik").
Hapus `sonavia.b64` dari HP setelah disimpan.

</details>
<!-- /SUMBER -->
