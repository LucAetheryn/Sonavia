# Peta fitur Sonavia

Tujuan: semua fitur penting yang ada di pemutar musik lain tersedia di Sonavia, ditambah pembeda yang belum ada. Ini daftar kebutuhan, bukan klaim bahwa semuanya sudah jadi.

Status: **Basis** = diklaim ada di SimpMusic (belum diuji di build Sonavia) · **Bangun** = harus dibuat · **Pembeda** = fitur khas Sonavia.
Prinsip: kita meniru *fungsi* yang umum, bukan tampilan atau kode aplikasi lain. Kode yang diadaptasi harus berlisensi kompatibel dan dikreditkan.

## Referensi (hanya dibaca dari halaman publik, bukan disalin)
Auralis, Metrolist, Namida, Gramophone, PixelPlayer, Poweramp, Symfonium. Tidak ada sumber publik untuk Auvalys; fitur Auvalys hanya dari daftar yang Anda tulis sendiri.

## 1. Pemutaran
| Fitur | Status |
|---|---|
| Putar dari YouTube Music, latar belakang, kontrol layar kunci | Basis |
| Gapless | Verifikasi |
| Crossfade | Basis |
| Skip silence | Verifikasi |
| Sleep timer (menit atau jumlah lagu) | Verifikasi |
| Antrean permanen, urut ulang, putar berikutnya | Verifikasi |
| Endless listening (antrean terus bertambah) | Bangun |
| Kecepatan dan pitch | Bangun |
| Auto-pause saat telepon atau volume nol | Bangun |
| Kualitas audio: Auto, Tinggi, Standar, Hemat data | Verifikasi |
| Pemutar file lokal (MP3, FLAC, dll.) | Bangun |
| Radio internet | Bangun |

## 2. Kualitas suara dan keluaran
| Fitur | Status |
|---|---|
| Equalizer 10 band + AutoEq | Basis |
| Equalizer parametrik penuh, preset per perangkat keluaran | Bangun |
| ReplayGain dan normalisasi | Bangun |
| USB DAC bit-perfect hingga 24-bit/192 kHz | Bangun (Fase 1) |
| Sumber lossless (akun milik pengguna) | Bangun (Fase 2) |
| Crossfeed, bass, virtual surround | Bangun |
| Penampil jalur sinyal (dari file sampai perangkat) | Pembeda |

## 3. Lirik
| Fitur | Status |
|---|---|
| Lirik tersinkron per baris | Basis |
| Lirik per kata (word-by-word) | Bangun |
| Beberapa penyedia lirik (LRCLIB dan lainnya) | Verifikasi |
| Terjemahan dan romanisasi | Bangun |
| Lirik offline, editor lirik | Bangun |
| Kartu lirik untuk dibagikan sebagai gambar | Bangun |

## 4. Pustaka dan penemuan
| Fitur | Status |
|---|---|
| Pencarian, halaman artis dan album | Basis |
| Impor playlist Spotify | Basis |
| Impor dari YouTube Music dan M3U | Verifikasi |
| Playlist pintar berbasis aturan | Bangun |
| Statistik dan ringkasan tahunan | Bangun |
| Riwayat dengar, Most Played | Verifikasi |
| Pengenal lagu | Bangun |
| Editor tag | Bangun |
| Pustaka waktu (Library Time Machine) | Pembeda |

## 5. Sosial dan integrasi
| Fitur | Status |
|---|---|
| Listen Together | Basis |
| Jam Bersama (antrean bersama, suara, voting) | Pembeda |
| Scrobble Last.fm dan ListenBrainz | Bangun |
| Discord Rich Presence | Bangun |
| Chromecast dan Cast | Verifikasi |

## 6. Offline
| Fitur | Status |
|---|---|
| Unduh lagu dan playlist | Verifikasi |
| Cache lagu dengan batas ukuran | Verifikasi |
| Cadangan dan pulihkan data | Bangun |

## 7. Perangkat dan sistem
| Fitur | Status |
|---|---|
| Widget layar utama | Bangun |
| Android Auto | Bangun |
| Quick settings tile | Bangun |
| Wear OS | Opsional |

## 8. Tampilan
| Fitur | Status |
|---|---|
| Tema gelap/terang, warna dinamis dari sampul | Verifikasi |
| Wajah Sonavia (UI baru sesuai Sonavia Kit) | Bangun (Fase 0.5) |
| Beberapa desain pemutar | Bangun |
| Sampul album bergerak | Bangun |

## 9. Pembeda Sonavia
Signal Path Inspector · Quality Ladder · Device Profiles · Jam Bersama · Harmonic Mix · Time Notes · Library Time Machine · Privacy Ledger (rincian di README).

## Urutan kerja
0 basis dan merek → 0.5 Wajah Sonavia → 1 Signal Path Inspector + USB DAC → 2 lossless → 3 lirik per kata, EQ parametrik, ReplayGain, kecepatan/pitch → 4 file lokal, playlist pintar, statistik, scrobble → 5 Jam Bersama, Harmonic Mix, Time Notes, Time Machine, Privacy Ledger → 6 Android Auto, widget, cadangan.

Setiap fase dianggap selesai hanya jika build lolos dan fiturnya diuji di perangkat.
