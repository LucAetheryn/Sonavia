# Peta fitur Sonavia

Tujuan: semua fitur penting yang ada di pemutar musik lain tersedia di Sonavia, ditambah pembeda yang belum ada. Ini daftar kebutuhan, bukan klaim bahwa semuanya sudah jadi.

Status: **Basis** = diwarisi dari SimpMusic · **Ada (kode)** = implementasi ditemukan langsung di source Sonavia · **Bangun** = implementasi fitur belum ditemukan. Status kode bukan bukti build atau uji perangkat berhasil.
Prinsip: kita meniru *fungsi* yang umum, bukan tampilan atau kode aplikasi lain. Kode yang diadaptasi harus berlisensi kompatibel dan dikreditkan.

## Referensi (hanya dibaca dari halaman publik, bukan disalin)
Auvalys, Auralis, Metrolist, Namida, Gramophone, PixelPlayer, Poweramp, Symfonium, Musicolet, Oto Music, BlackPlayer, AIMP, USB Audio Player PRO, Spotify, Apple Music, YouTube Music, foobar2000, VLC, dan ListenBrainz. Daftar ini adalah peta riset awal; setiap fitur harus diverifikasi ke dokumentasi/sumber publik sebelum implementasi. Kita mengambil pola fungsi, bukan menyalin UI, kode, merek, atau aset.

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
| Statistik harian/mingguan/bulanan dan ringkasan tahunan Sonavia Wrapped | Bangun |
| Wrapped: top tracks/artists/albums, genre, listening calendar, discovery, personality cards | Bangun |
| Wrapped: shareable story cards, year playlist, all-time recap, year-over-year | Bangun |
| Streak mendengarkan dan milestone | Bangun |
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
| Widget Now Playing: horizontal 4:1 dengan progress yang bergerak dan kontrol | Ada (kode; perlu koreksi/validasi) |
| Widget Now Playing: square 2:2 dengan artwork besar dan frame | Ada (layout adaptif di kode; perlu provider/preview tersendiri dan uji launcher) |
| Widget Playlists dan Listening Insights | Ada (kode; perlu preview aktual dan uji launcher) |
| Widget tambahan: Lyrics, Favorites, Recently Played, Quick Controls, Listening Stats | Bangun |
| Preview khusus untuk setiap widget dan ukuran (legacy preview + Android 12+ preview layout + Android 15 generated preview bila relevan) | Bangun |
| Android Auto | Bangun |
| Quick settings tile | Bangun |
| Wear OS | Opsional |

## 8. Tampilan
| Fitur | Status |
|---|---|
| Tema gelap/terang, warna dinamis sistem/wallpaper dan aksen sampul pemutar | Ada (kode) |
| Wajah Sonavia (UI baru sesuai Sonavia Kit) | Bangun (Fase 0.5) |
| Beberapa desain pemutar | Bangun |
| Sampul album bergerak / Music Canvas | Bangun |
| Tema widget, frame tipis, sudut membulat, dan opsi transparansi | Bangun |

## Catatan pemeriksaan source (20 Desember 2026; baseline sebelum gelombang pekerjaan baru)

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

## 9. Ekosistem fitur tambahan (hasil riset kompetitor)
| Fitur | Status |
|---|---|
| Lirik per kata, terjemahan, romanisasi, chord, dan lyric cards | Bangun |
| Music Canvas: artwork motion ringan dan visualizer opsional | Bangun |
| Song recognition dari mikrofon dengan persetujuan eksplisit | Ada (kode; perlu uji layanan/privasi) |
| Dynamic Island / floating now-playing (Android: overlay hanya jika diaktifkan dan izin sesuai) | Bangun |
| Tempo, pitch, playback speed, sleep alarm | Bangun |
| Radio/stream URL dan podcast sebagai sumber opsional | Bangun |
| Smart playlists berbasis aturan dan mood | Bangun |
| Playlist import M3U/CSV/JSON dan layanan lain sesuai API/ToS | Bangun |
| Sonavia Connect: sinkronisasi LAN/QR dan desktop companion | Ada (kode sebagian; perlu audit keamanan dan uji) |
| Backup/restore terenkripsi, export/import library | Bangun |
| Android Auto, Quick Settings Tile, lock-screen surfaces | Bangun |
| Listen Together, voting queue, scrobbling | Sebagian ada; perlu audit per integrasi |

## Dokumen spesifikasi pendukung
- [Sonavia Wrapped](SONAVIA-WRAPPED.md): event model lokal, aturan hitung, privasi, story cards, dan acceptance criteria.
- [Widget System](WIDGET-SYSTEM.md): katalog widget, ukuran target, preview, performa, dan acceptance criteria.

## 10. Pembeda Sonavia
Signal Path Inspector · Quality Ladder · Device Profiles · Jam Bersama · Harmonic Mix · Time Notes · Library Time Machine · Privacy Ledger (rincian di README).

## Urutan kerja (diperbarui)
A. Stabilitas dan identitas: ikon notifikasi/monochrome, ikon Discord/art assets, widget 4:1 + 2:2, seluruh preview, progress akurat, dan uji launcher.
B. Widget ecosystem: Lyrics, Favorites, Recently Played, Quick Controls; optimasi update, bitmap, dan ukuran.
C. Sonavia Wrapped foundation: event schema, deduplikasi, durasi nyata, agregasi lokal, retention/privasi, year playlist, share cards, all-time recap. Data hanya sejak tracking aktif; tidak mengarang sejarah.
D. Core player: local files, queue, smart playlists, speed/pitch, lyrics enhancements, tag editor.
E. Sound Lab: Signal Path Inspector, output route/device profiles, parametric EQ, ReplayGain, USB DAC; klaim bit-perfect hanya setelah verifikasi perangkat.
F. Integrations: Discord Social SDK/RPC sesuai dukungan resmi, scrobbling, Android Auto, backup, Sonavia Connect.
G. Quality: performa, startup, battery, memory, accessibility, localization, crash/ANR, compatibility matrix.

Setiap fitur diberi status Direncanakan / Dikerjakan / Ada (kode) / Build lolos / Terverifikasi perangkat / Terhambat. Jangan menaikkan status hanya karena UI atau kode sudah ada.

Setiap fase dianggap selesai hanya jika build lolos dan fiturnya diuji di perangkat.
