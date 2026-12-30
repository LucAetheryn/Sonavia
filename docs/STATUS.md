# Status fitur Sonavia

Diperbarui: 30 Des 2026 (sore). Disusun dari pemeriksaan langsung ke source (bukan dari `FEATURES.md`/`PROGRESS.md`, yang sebagian sudah usang).

Legenda: **HP** = sudah dicoba pemilik di HP. **Kode** = ada di source dan build hijau, belum dicoba di HP. **Sebagian** = ada tetapi kurang. **Belum** = tidak ditemukan di source.

| Fitur | Status | Catatan |
|---|---|---|
| Discord (login, Rich Presence) | HP | Dicoba dan sesuai (konfirmasi pemilik, 30 Des) |
| Widget Playback 4x1 | HP | Dikonfirmasi benar |
| Widget lain (8 buah) | Kode | Wawasan, Koleksi playlist, Sampul album, Favorit, Pemutar ringkas, Kontrol cepat, Lirik, Baru diputar; menunggu foto dari HP |
| Lirik per baris | Kode | |
| Lirik per kata (rich sync, TTML) | Kode | Parser `parseRichSyncWords` dan `parseTtmlLyrics` ada, dipakai `LyricsView`. Sebelumnya tertulis "Belum" di docs: keliru |
| Music Canvas | Kode | `SharedViewModel.canvas`, `MediaPlayerView` dipakai di layout pemutar. Dokumen lama menulis renderer belum ada: keliru. Perlu dicoba di HP |
| Equalizer 10-band + AutoEq | Kode | `EqualizerAudioProcessor` |
| Equalizer parametrik bebas (frekuensi/Q/gain) | Sebagian | Perlu diperiksa apakah tipe filter bisa dipilih |
| Crossfade, gapless | Kode | |
| Sleep timer, kecepatan, pitch | Kode | |
| Sumber lossless | Sebagian | Ada model respons Tidal (`TidalStreamResponse`); jalur pakai oleh pengguna belum dipastikan |
| USB DAC bit-perfect | Sebagian | Deteksi jalur USB dan format AudioTrack ada; bit-perfect belum terbukti, butuh HP + DAC fisik |
| Impor playlist Spotify | Sebagian | Terkena blokir 429 dari Spotify; sekarang berhenti otomatis saat diblokir |
| Listen Together | Kode | Antrean bersama + voting belum ada |
| Wrapped (tahun berjalan, kartu, poster) | Kode | |
| Sesi privat | Kode | Setelan → Riwayat mendengarkan → Sesi privat; saat aktif, pemutaran tidak dicatat |
| Statistik "Semua waktu" | Kode | Statistik → pilihan rentang → Semua waktu (hanya data perangkat ini) |
| Wrapped pengecualian, ekspor | Belum | |
| Cadangan otomatis ke Download/Sonavia (sonavia_backup_*.zip) | Kode | |
| Profil publik + foto lagu/artis andalan | Kode | Perlu rules Firestore terbaru dipublikasikan |
| Pemutar file lokal | Belum | Tidak ada jalur MediaStore/SAF lengkap |
| Editor tag | Belum | |
| Library Time Machine | Belum | Backup ZIP otomatis ada |
| Kurangi yang seperti ini + reset selera | Belum | Blokir lagu/artis ada |
| ReplayGain | Belum | Normalisasi volume ada |
| Poster lagu (gambar, sampai 5 lagu di atas foto) | Kode | Setelan → Poster lagu. Potong latar otomatis dan ekspor video: belum |
| Ekspor playlist M3U dan CSV | Kode | Buka playlist → titik tiga → Ekspor playlist (M3U) / (CSV) |
| Impor M3U/CSV, playlist pintar (editor aturan) | Belum | Playlist dinamis bawaan ada |
| Radio URL | Belum | |
| Logo Sonavia di notifikasi, placeholder, ikon | Kode | Siluet S+not di ikon kecil notifikasi |

Belum diperiksa tuntas karena batas pemakaian: kolom lossless, parametrik, Android Auto, Cast, backup terenkripsi.


## Ketentuan tetap

- Application ID `app.sonavia`, signing key sama, `versionCode` naik tiap rilis, APK pembaruan bisa dipasang di atas versi lama.
- GPL-3.0 dan atribusi upstream dipertahankan; branding upstream hanya di About/README/lisensi.
- Tanpa data statistik palsu. Hi-Res/DSD/bit-perfect tidak ditampilkan aktif sebelum terbukti.
- Setiap fitur baru wajib punya tombol atau menu. Auvalys hanya referensi ide, bukan salinan.

## Urutan prioritas

1. Widget (uji di HP, polish Lirik dan Baru diputar, cache artwork lokal)
2. Fondasi Wrapped
3. Sound Lab (parametrik, ReplayGain, info jalur audio yang jujur)
4. Pemutar dan pustaka (file lokal, tag editor, impor M3U/CSV, Time Machine)
5. Integrasi dan pengujian menyeluruh

Belum ada jejaknya di kode: alarm musik, multi-antrean, CUE, Chromecast, visualizer. Belum jelas: chord, karaoke, Dynamic Island, Kenali lagu. Ada tapi perlu validasi: Last.fm, ListenBrainz, tile Pengaturan Cepat, Android Auto, podcast, video, mode ambient.
