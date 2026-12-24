# Sonavia — Identitas visual

Tagline: **Jalur suara milikmu sendiri.** (nama dari *sonus* + *via*)

Sumber desain: `sonavia-kit.html`. Gunakan token di sini sebagai sumber dokumentasi warna; jangan membuat palet alternatif di layar aplikasi.

## Warna resmi Sonavia Kit

| Token | Gelap | Terang |
|---|---|---|
| Latar | `#0B1216` | `#EDF0F2` |
| Permukaan | `#121C22` | `#FFFFFF` |
| Permukaan naik | `#182830` | `#F5F7F8` |
| Garis | `#223038` | `#D3DADF` |
| Teks utama | `#E8EEF1` | `#0F1A20` |
| Teks sekunder | `#8FA0AA` | `#55646E` |
| Aksen tunggal (Signal Orange) | `#FF6A45` | `#E4502A` |

Warna dinamis wallpaper dan aksen kustom tetap tersedia sebagai pilihan pengguna. Tanpa pilihan tersebut, tema default harus memakai token Sonavia Kit di atas. Jangan mencampur palet lama hitam-cokelat/emas dengan identitas Signal Orange.

## Tipografi
- Tampilan: Bricolage Grotesque
- Isi: Inter
- Teknis (bitrate, sample rate, jalur sinyal): JetBrains Mono

## Ikon
Set ikon resmi berada di `icons/` (25 ikon, grid 24px, garis 1,75 px, ujung membulat). Ikon antarmuka harus mengikuti warna teks/tema dan memakai Signal Orange sebagai aksen kecil. Jangan memakai ikon upstream jika padanannya tersedia dalam set Sonavia.

## Logo
Logo aplikasi resmi yang disetujui pada 24 Desember 2026 adalah ikon gelap rounded-square dengan simbol pita huruf S menyatu dengan not musik, gradasi Signal Orange dan silver-white, gelombang audio di sisi kiri-kanan, cincin orbit halus, dan aksen lengkung cahaya di bagian bawah.

Varian yang disetujui: **Sonavia Liquid Glass**, **Sonavia Minimalist Light Glass**, **Sonavia Minimalist Dark Glass**, dan versi pixel. Logo tersebut adalah identitas launcher/app; jangan menggantinya dengan konsep lain tanpa instruksi pemilik.

File `logo/jalur.svg` tetap merupakan glyph konsep/mark internal yang terpisah. Ia bukan pengganti logo aplikasi original yang telah disetujui. Sampai file gambar original beserta variannya tersedia di repository, jangan menimpa aset launcher dengan rekonstruksi yang tidak identik.

## Aturan
- Sampul album memakai artwork sumber; jangan menggantinya dengan foto dekoratif atau emoji.
- Satu aksen utama per layar: Signal Orange, kecuali pengguna memilih aksen kustom.
- Gunakan warna semantik dari `MaterialTheme.colorScheme`; hindari warna gelap/terang hard-coded pada halaman biasa.
- Pertahankan kredit, NOTICE, dan lisensi GPL-3.0 dari basis kode.
