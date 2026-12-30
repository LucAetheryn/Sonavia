<div align="center"><picture><source media="(max-width: 600px)" srcset="../../assets/docs/desain-mobile.svg"><img src="../../assets/docs/desain-desktop.svg" width="100%" alt="Desain"></picture></div>

<div align="center"><img src="../../assets/line.svg" width="100%" alt=""></div>

<!-- CARDS -->
<div align="center">
<img src="../../assets/docs/desain/01.svg" width="100%" alt="Sonavia — Identitas visual">
<img src="../../assets/docs/desain/02.svg" width="100%" alt="Warna resmi Sonavia Kit">
<img src="../../assets/docs/desain/03.svg" width="100%" alt="Tipografi">
<img src="../../assets/docs/desain/04.svg" width="100%" alt="Ikon">
<img src="../../assets/docs/desain/05.svg" width="100%" alt="Logo">
<img src="../../assets/docs/desain/06.svg" width="100%" alt="Aturan">
</div>

<!-- SUMBER (teks asli; dipakai skrip scripts/docs/render_docs.py untuk membuat ulang kartu) -->
<details>
<summary>Teks biasa</summary>

# Sonavia — Identitas visual

Tagline: **Jalur suara milikmu sendiri.** (nama dari *sonus* + *via*)

Sumber desain: `sonavia-kit.html`. Gunakan token di sini sebagai sumber dokumentasi warna; jangan membuat palet alternatif di layar aplikasi.

## Warna resmi Sonavia Kit

| Token | Gelap | Terang |
|---|---|---|
| Latar | `#0A0907` | `#EDF0F2` |
| Permukaan | `#100E0B` | `#FFFFFF` |
| Permukaan naik | `#14110D` / `#1B1812` / `#221E16` | `#F5F7F8` |
| Garis | `#2C261C` | `#D3DADF` |
| Teks utama | `#EFE8DA` | `#0F1A20` |
| Teks sekunder | `#A59C8A` | `#55646E` |
| Aksen tunggal (emas champagne) | `#C9A96A` | `#9A7330` |

Warna dinamis wallpaper dan aksen kustom tetap tersedia sebagai pilihan pengguna. Tanpa pilihan tersebut, tema default harus memakai token Sonavia Kit di atas. Palet emas champagne adalah identitas resmi global Sonavia; jangan mengembalikan aksen Signal Orange.

## Tipografi
- Tampilan: Bricolage Grotesque
- Isi: Inter
- Teknis (bitrate, sample rate, jalur sinyal): JetBrains Mono

## Ikon
Set ikon resmi berada di `icons/` (25 ikon, grid 24px, garis 1,75 px, ujung membulat). Ikon antarmuka harus mengikuti warna teks/tema dan memakai emas champagne sebagai aksen kecil. Jangan memakai ikon upstream jika padanannya tersedia dalam set Sonavia.

## Logo
Logo aplikasi resmi yang disetujui pada 24 Desember 2026 adalah ikon gelap rounded-square dengan simbol pita huruf S menyatu dengan not musik, gradasi Signal Orange dan silver-white, gelombang audio di sisi kiri-kanan, cincin orbit halus, dan aksen lengkung cahaya di bagian bawah.

Varian yang disetujui: **Sonavia Liquid Glass**, **Sonavia Minimalist Light Glass**, **Sonavia Minimalist Dark Glass**, dan versi pixel. Logo tersebut adalah identitas launcher/app; jangan menggantinya dengan konsep lain tanpa instruksi pemilik.

File `logo/jalur.svg` tetap merupakan glyph konsep/mark internal yang terpisah. Ia bukan pengganti logo aplikasi original yang telah disetujui. Sampai file gambar original beserta variannya tersedia di repository, jangan menimpa aset launcher dengan rekonstruksi yang tidak identik.

## Aturan
- Sampul album memakai artwork sumber; jangan menggantinya dengan foto dekoratif atau emoji.
- Satu aksen utama per layar: emas champagne, kecuali pengguna memilih aksen kustom.
- Gunakan warna semantik dari `MaterialTheme.colorScheme`; hindari warna gelap/terang hard-coded pada halaman biasa.
- Pertahankan kredit, NOTICE, dan lisensi GPL-3.0 dari basis kode.

</details>
<!-- /SUMBER -->
