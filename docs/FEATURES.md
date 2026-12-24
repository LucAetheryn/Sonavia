# Peta fitur Sonavia

Tujuan: semua fitur penting yang ada di pemutar musik lain tersedia di Sonavia, ditambah pembeda yang belum ada. Ini daftar kebutuhan, bukan klaim bahwa semuanya sudah jadi.

Status: **Basis** = diwarisi dari SimpMusic · **Ada (kode)** = implementasi ditemukan langsung di source Sonavia · **Bangun** = implementasi fitur belum ditemukan. Status kode bukan bukti build atau uji perangkat berhasil.
Prinsip: kita meniru *fungsi* yang umum, bukan tampilan atau kode aplikasi lain. Kode yang diadaptasi harus berlisensi kompatibel dan dikreditkan.

## Referensi (hanya dibaca dari halaman publik, bukan disalin)
Auralis, Metrolist, Namida, Gramophone, PixelPlayer, Poweramp, Symfonium. Tidak ada sumber publik untuk Auvalys; fitur Auvalys hanya dari daftar yang Anda tulis sendiri.

## 1. Pemutaran
| Fitur | Status |
|---|---|
| Putar dari YouTube Music, latar belakang, kontrol layar kunci | Basis |
| Gapless (precache dan transisi antarpemutar; perlu uji perangkat) | Ada (kode) |
| Crossfade | Basis |
| Skip silence | Ada (kode) |
| Sleep timer (menit, jumlah lagu, atau akhir antrean) | Ada (kode) |
| Antrean tersimpan, urut ulang, putar berikutnya | Ada (kode) |
| Endless listening (antrean terus bertambah) | Bangun |
| Kecepatan dan pitch | Bangun |
| Auto-pause saat telepon atau volume nol | Bangun |
| Kualitas audio: Low/Medium/High (Opus/AAC), Wi-Fi/data seluler/unduhan | Ada (kode) |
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
| Beberapa penyedia lirik (LRCLIB, LRC Red, KuGou, NetEase, Better Lyrics, Spotify) | Ada (kode) |
| Terjemahan dan romanisasi | Bangun |
| Lirik offline, editor lirik | Bangun |
| Kartu lirik untuk dibagikan sebagai gambar | Bangun |

## 4. Pustaka dan penemuan
| Fitur | Status |
|---|---|
| Pencarian, halaman artis dan album | Basis |
| Impor playlist Spotify | Ada (kode; perlu uji akun nyata) |
| Impor langsung playlist YouTube Music dan berkas M3U | Bangun |
| Playlist pintar berbasis aturan | Bangun |
| Statistik dan ringkasan tahunan | Bangun |
| Riwayat dengar, Most Played | Ada (kode) |
| Pengenal lagu | Bangun |
| Editor tag | Bangun |
| Pustaka waktu (Library Time Machine) | Pembeda |

## 5. Sosial dan integrasi
| Fitur | Status |
|---|---|
| Listen Together | Basis |
| Jam Bersama (antrean bersama, suara, voting) | Pembeda |
| Scrobble Last.fm dan ListenBrainz | Bangun |
| Discord Rich Presence | Ada (kode; Full Build + Client ID; perlu uji akun nyata) |
| Chromecast dan Cast (full build + Google Play services) | Ada (kode) |

## 6. Offline
| Fitur | Status |
|---|---|
| Unduh lagu dan playlist | Ada (kode) |
| Cache lagu dengan batas ukuran | Ada (kode) |
| Cadangan dan pulihkan data | Bangun |

## 7. Perangkat dan sistem
| Fitur | Status |
|---|---|
| Widget layar utama | Ada (kode; 3 widget Android) |
| Android Auto | Bangun |
| Quick settings tile | Bangun |
| Wear OS | Opsional |

## 8. Tampilan
| Fitur | Status |
|---|---|
| Tema gelap/terang, warna dinamis sistem/wallpaper dan aksen sampul pemutar | Ada (kode) |
| Wajah Sonavia (UI baru sesuai Sonavia Kit) | Bangun (Fase 0.5) |
| Beberapa desain pemutar | Bangun |
| Sampul album bergerak | Bangun |

## Catatan pemeriksaan source (20 Desember 2026)

Pemeriksaan dilakukan pada kode di branch `main`, bukan hanya berdasarkan README atau klaim upstream:

- **Pemutaran:** `CrossfadeExoPlayerAdapter.kt` menyiapkan track berikutnya melalui precache dan memakai `SilenceSkippingAudioProcessor`/properti `skipSilenceEnabled`. Ini menunjukkan jalur implementasi transisi dan skip silence; hasil gapless tetap perlu diuji di perangkat.
- **Sleep timer:** `core/data/.../SleepTimer.kt` mendukung durasi menit, hitungan lagu, dan akhir antrean, dengan fade sebelum pause. `MediaServiceHandlerImpl.kt` menghubungkannya ke player.
- **Antrean:** `QueueEntity.kt`, `DataStoreManagerImpl.kt`, dan `MediaServiceHandlerImpl.kt` memuat penyimpanan/pemulihan antrean; `ExoPlayerAdapter.kt` menyediakan insert dan pemindahan item.
- **Kualitas audio:** `Config.kt` menyediakan Low, Medium, High Opus, dan High AAC; `MediaQualityViewModel.kt` menyimpan pilihan streaming Wi-Fi, data seluler, dan unduhan.
- **Lirik:** `LyricsSourceSearch.kt` memiliki pencarian LRCLIB, LRC Red, KuGou, dan NetEase; UI sumber juga memuat Better Lyrics dan Spotify.
- **Impor:** `ImportRepositoryImpl.kt` membaca ekspor JSON dan link-file JSON, lalu mencocokkan track ke YouTube Music. Tidak ditemukan parser M3U atau impor langsung playlist YouTube Music dari URL, sehingga keduanya tetap **Bangun**.
- **Riwayat/Most Played:** `AnalyticsViewModel.kt` mengambil event pemutaran dan daftar top tracks/artists/albums dari repository analytics.
- **Cast:** `cast/Cast.kt` dan `CastHandoffManager.kt` mengimplementasikan Cast; ketersediaannya bergantung pada full build dan Google Play services.
- **Widget Android:** `TurntableWidget`, `PlaylistsWidget`, dan `ListeningInsightsWidget` sudah terdaftar sebagai tiga widget layar utama. Label dan deskripsinya mengikuti bahasa Indonesia; hasil aktual tetap perlu diperiksa pada launcher perangkat.
- **Discord Rich Presence:** `RichPresenceClient` memilih jalur OAuth PKCE untuk Full build dan jalur token untuk FOSS. Full build memerlukan `SONAVIA_DISCORD_CLIENT_ID` serta Redirect URI `sonavia://discord-auth`; kode yang ada bukan bukti bahwa akun Discord sudah berhasil tersambung.
- **Unduhan/cache:** `DownloadUtils.kt`, `MusicDownloadService.kt`, dan `PlaylistScreen.kt` memuat alur unduhan; `SettingScreen.kt` menyediakan batas cache melalui `LIMIT_CACHE_SIZE` (100 MB sampai 32 GB atau tanpa batas).
- **Tema:** `Theme.kt` menyediakan mode gelap/terang/sistem dan sumber warna wallpaper; `NowPlayingScreen.kt` menghasilkan palet dari artwork untuk warna latar pemutar.

**Batas audit:** status Ada (kode) hanya berarti jalur implementasi terlihat di source. Build Android, perilaku runtime, kualitas transisi gapless, Cast pada perangkat nyata, dan semua skenario unduhan belum diverifikasi dalam audit ini.

## 9. Pembeda Sonavia
Signal Path Inspector · Quality Ladder · Device Profiles · Jam Bersama · Harmonic Mix · Time Notes · Library Time Machine · Privacy Ledger (rincian di README).

## Urutan kerja
0 basis dan merek → 0.5 Wajah Sonavia → 1 Signal Path Inspector + USB DAC → 2 lossless → 3 lirik per kata, EQ parametrik, ReplayGain, kecepatan/pitch → 4 file lokal, playlist pintar, statistik, scrobble → 5 Jam Bersama, Harmonic Mix, Time Notes, Time Machine, Privacy Ledger → 6 Android Auto, widget, cadangan.

Setiap fase dianggap selesai hanya jika build lolos dan fiturnya diuji di perangkat.
