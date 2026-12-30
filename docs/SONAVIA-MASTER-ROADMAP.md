# Sonavia: peta jalan induk

Disusun dari rangkuman GPT, lalu disesuaikan dengan pemeriksaan langsung ke kode (30 Des 2026). Status mengikuti aturan dokumen itu sendiri: **DONE** hanya bila sudah diuji dan berhasil. Karena hampir semua fitur belum dicoba di HP, kebanyakan berstatus **PARTIAL** dengan keterangan "kode ada, belum diuji HP". Tabel rinci per fitur ada di `docs/STATUS.md`.

Status: DONE, PARTIAL, PLANNED, RESEARCH, BLOCKED.

## Ketentuan tetap

1. Application ID `app.sonavia`, signing key sama, `versionCode` naik tiap rilis, APK harus bisa dipasang di atas versi lama.
2. GPL-3.0, NOTICE, dan atribusi upstream dipertahankan. Branding upstream hanya di About/README/lisensi.
3. Tidak ada data statistik atau aktivitas palsu. Tidak menyatakan fitur selesai sebelum diuji.
4. Fitur Hi-Res, DSD, bit-perfect tidak ditampilkan sebagai aktif bila belum terbukti.
5. Setiap fitur baru wajib punya tombol atau menu yang bisa dijangkau.
6. Auvalys hanya referensi ide. Desain, kode, dan teks tidak disalin.

## Koreksi terhadap catatan lama

Catatan GPT menyebut beberapa hal "belum ada" yang ternyata sudah ada di kode:

- Lirik per kata: ada (`parseRichSyncWords`, `parseTtmlLyrics`, dipakai `LyricsView`).
- Music Canvas: ada (`SharedViewModel.canvas`, `MediaPlayerView`).
- Equalizer: ada `EqualizerAudioProcessor` + AutoEq. Apakah frekuensi/Q/gain bisa diatur bebas belum dipastikan.
- Last.fm dan ListenBrainz: ada di kode.
- Tile Pengaturan Cepat: ada (`TileService`). Android Auto: ada kerangka `MediaBrowserService`.
- Sleep timer, crossfade, gapless, kecepatan, pitch: ada.

## Status fitur

| Area | Fitur | Status | Catatan |
|---|---|---|---|
| Tampilan | Logo Sonavia, tema Dark/Light, Bahasa Indonesia | PARTIAL | Kode ada, perlu foto HP; ikon kecil notifikasi menyusul uji |
| Tampilan | Notifikasi, placeholder, ikon dengan logo Sonavia | PARTIAL | Siluet S+not; belum diuji di HP |
| Widget | Playback 4x1 | DONE | Dikonfirmasi pemilik |
| Widget | 8 widget lain | PARTIAL | Kode + build hijau, menunggu foto HP |
| Widget | Cache artwork lokal berbatas | PLANNED | Belum dibuat (PUSH D) |
| Wrapped | Wrapped tahun berjalan, kartu, poster | PARTIAL | Kode ada |
| Wrapped | Statistik "Semua waktu" | PARTIAL | Hanya data perangkat ini |
| Wrapped | Pengecualian lagu/playlist, ekspor | PLANNED | |
| Privasi | Sesi privat | PARTIAL | Setelan → Riwayat mendengarkan |
| Sound Lab | Graphic EQ 10-band + AutoEq | PARTIAL | |
| Sound Lab | Parametric EQ (frekuensi, gain, Q) | RESEARCH | Perlu cek kode lebih jauh |
| Sound Lab | ReplayGain | PLANNED | Normalisasi volume ada, ReplayGain belum |
| Sound Lab | Profil audio per perangkat | PLANNED | |
| Sound Lab | USB DAC, bit-perfect, DSD | BLOCKED | Butuh HP + DAC fisik untuk membuktikan |
| Sound Lab | Hi-Res / sumber lossless | PARTIAL | Model respons Tidal ada, jalur pakai belum jelas |
| Lirik | Per baris, per kata, terjemahan, romanisasi | PARTIAL | Kode ada |
| Lirik | Chord gitar, karaoke | RESEARCH | Hanya sedikit jejak di kode |
| Lirik | Bagikan lirik sebagai gambar | PARTIAL | Ada (`ShareImageSheet`) |
| Lirik | Video lirik, editor waktu lirik, lirik mengambang | PLANNED | |
| Visual | Music Canvas | PARTIAL | Belum terbukti muncul di HP |
| Visual | Poster lagu (gambar) | PARTIAL | Setelan → Poster lagu |
| Visual | Poster: potong latar otomatis, video | PLANNED | Butuh model segmentasi dan perekam video |
| Visual | Dynamic Island, visualizer | RESEARCH | Belum ada jejak jelas |
| Pemutar | Antrean, crossfade, gapless, sleep timer, kecepatan, pitch | PARTIAL | |
| Pemutar | Alarm musik, multi-antrean | PLANNED | Tidak ditemukan di kode |
| Pustaka | Playlist lokal, playlist dinamis, favorit | PARTIAL | |
| Pustaka | Ekspor playlist M3U/CSV | PARTIAL | Menu titik tiga di playlist |
| Pustaka | Impor M3U/CSV, editor aturan playlist pintar | PLANNED | |
| Pustaka | Pemutar file lokal, folder, tag editor, CUE | PLANNED | Besar; belum ada jalur MediaStore/SAF lengkap |
| Pustaka | Backup/restore, cadangan otomatis | PARTIAL | Folder Download/Sonavia |
| Pustaka | Time Machine (daftar riwayat cadangan) | PLANNED | Terkendala akses folder Download di Android |
| Personalisasi | Blokir lagu/artis | PARTIAL | |
| Personalisasi | "Kurangi yang seperti ini", reset selera | PLANNED | |
| Personalisasi | Filter radio agar tidak melompat bahasa/aksara | PARTIAL | `ScriptCoherence`; belum diuji |
| Integrasi | Discord Rich Presence | DONE | Dikonfirmasi pemilik |
| Integrasi | Last.fm, ListenBrainz | PARTIAL | Perlu validasi |
| Integrasi | Impor Spotify | PARTIAL | Kena blokir 429; berhenti otomatis, ada impor via file |
| Integrasi | Apple Music, YouTube Music sync | RESEARCH | Perlu dicek |
| Sosial | Listen Together | PARTIAL | Voting antrean belum ada |
| Sosial | Profil publik (foto lagu/artis andalan) | PARTIAL | Rules Firestore harus dipublikasikan |
| Konektivitas | Sonavia Connect, sync PC lewat QR | PARTIAL | Perlu validasi |
| Konektivitas | Android Auto, Cast | RESEARCH | Kerangka ada; Cast tidak ditemukan |
| Tambahan | Podcast, video, mode ambient | PARTIAL | Perlu validasi |
| Tambahan | Kenali lagu (song recognition) | RESEARCH | Belum jelas ada atau tidak |

## Urutan prioritas (tidak diubah)

1. Ekosistem widget: uji di HP, selesaikan polish (Lirik, Baru diputar), cache artwork lokal.
2. Fondasi Wrapped: pencatatan akurat, rekap mingguan/bulanan/tahunan dari satu sumber data.
3. Sound Lab: parametrik, ReplayGain, informasi jalur audio yang jujur.
4. Pemutar dan pustaka: file lokal, tag editor, impor M3U/CSV, Time Machine.
5. Integrasi dan pengujian menyeluruh.

Fitur tambahan yang diminta langsung oleh pemilik (Poster lagu, ekspor playlist, sesi privat) dikerjakan di sela prioritas di atas dan dicatat di `docs/STATUS.md`.

## Cara kerja

Periksa kode terbaru sebelum menentukan status. Build gagal: baca log, perbaiki. Laporkan hasil nyata (commit, build, uji), bukan rencana. Jangan memboroskan kuota CI.
