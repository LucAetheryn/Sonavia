# Sonavia — Identitas visual

Tagline: **Jalur suara milikmu sendiri.** (nama dari *sonus* + *via*)

Sumber lengkap: `sonavia-kit.html` (buka di browser; tab Ikon & logo, Dropdown, Kontrol, Prompt Stitch).
SVG siap pakai: `icons/` (25 ikon, grid 24px) dan `logo/` (5 konsep, viewBox 64).

## Warna

| Token | Gelap | Terang |
|---|---|---|
| Latar | `#0B1216` | `#EDF0F2` |
| Permukaan | `#121C22` / `#182830` | `#FFFFFF` |
| Garis | `#223038` | `#D3DADF` |
| Teks | `#E8EEF1` | `#0F1A20` |
| Teks sekunder | `#8FA0AA` | `#55646E` |
| Aksen (satu-satunya) | `#FF6A45` | `#E4502A` |

## Tipografi
- Tampilan: Bricolage Grotesque
- Isi: Inter
- Teknis (bitrate, sample rate, jalur sinyal): JetBrains Mono

## Ikon
Garis 24px, stroke 1.75, ujung bulat. Setiap ikon punya satu detail kecil berwarna aksen (grup `<g stroke="#FF6A45">`). Pada Android, ubah ke vector drawable dengan `currentColor`/tema Material.

## Logo
**Logo terpilih: Jalur** (huruf S sebagai satu garis jalan dengan titik aksen oranye). File: `logo/jalur.svg`. Papan identitas lengkap (varian gelap dan terang, lockup horizontal dan vertikal, ikon aplikasi, favicon): `brand-board.png`.

Ikon launcher harus memakai **Jalur**, bukan Tombol putar. Ikon Tombol putar yang dibuat sebelumnya bersifat sementara dan perlu diganti.
Lockup: "Sonavia" huruf Bricolage Grotesque 800 dengan titik oranye di akhir.

## Aturan
- Sampul album: gradien hasil generate, tanpa foto, tanpa emoji.
- Hanya satu warna aksen per layar.
- Jangan memakai nama, logo, atau ikon upstream (SimpMusic).
