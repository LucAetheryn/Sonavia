<div align="center"><picture><source media="(max-width: 600px)" srcset="../assets/docs/fitur-lama-mobile.svg"><img src="../assets/docs/fitur-lama-desktop.svg" width="100%" alt="Fitur"></picture></div>

<div align="center"><img src="../assets/line.svg" width="100%" alt=""></div>

> Sebagian isi dokumen ini sudah usang. Status terbaru ada di [STATUS.md](STATUS.md).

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
| Endless listening (antrean terus bertambah) | Ada (kode; perlu uji antrean panjang) |
| Kecepatan dan pitch | Ada (kode; perlu uji rentang dan persistensi) |
| Auto-pause saat telepon atau volume nol | Ada sebagian (mute/volume nol; interupsi telepon belum diverifikasi) |
| Kualitas audio: Low/Medium/High (Opus/AAC), Wi-Fi/data seluler/unduhan | Ada (kode) |
| Preset Hemat Data sekali sentuh: kualitas audio/video seluler terendah + artwork lebih kecil, tanpa mengubah Wi-Fi/unduhan | Implementasi awal (perlu build dan uji perangkat) |
| Pemutar file lokal (MP3, FLAC, dll.) | Bangun |
| Radio internet | Bangun |

## 2. Kualitas suara dan keluaran
| Fitur | Status |
|---|---|
| Equalizer 10 band + AutoEq | Basis |
| Equalizer parametrik penuh, preset per perangkat keluaran | Bangun |
| ReplayGain dan normalisasi | Ada sebagian (normalisasi; ReplayGain terukur belum ditemukan) |
| USB DAC bit-perfect hingga 24-bit/192 kHz | Ada sebagian (deteksi/routing USB dan format AudioTrack; bit-perfect dan format sink belum terbukti) |
| Sumber lossless (akun milik pengguna) | Bangun (Fase 2) |
| Crossfeed, bass, virtual surround | Bangun |
| Penampil jalur sinyal (dari file sampai perangkat) | Ada (kode; metadata stream, route, dan format input AudioTrack; sink DAC tetap unknown) |

## 3. Lirik
| Fitur | Status |
|---|---|
| Lirik tersinkron per baris | Basis |
| Lirik per kata (word-by-word) | Bangun |
| Beberapa penyedia lirik (LRCLIB, LRC Red, KuGou, NetEase, Better Lyrics, Spotify) | Ada (kode) |
| Terjemahan dan romanisasi | Ada (kode; perlu uji penyedia/locale dan layanan AI) |
| Lirik offline, editor lirik | Bangun |
| Kartu lirik untuk dibagikan sebagai gambar | Bangun |

## 4. Pustaka dan penemuan
| Fitur | Status |
|---|---|
| Pencarian, halaman artis dan album | Basis |
| Impor playlist Spotify | Ada (kode; perlu uji akun nyata) |
| Impor langsung playlist YouTube Music dan berkas M3U | Bangun |
| Playlist pintar berbasis aturan | Bangun |
| Statistik harian/mingguan/bulanan dan ringkasan tahunan Sonavia Wrapped | Ada sebagian (YTD dan kartu dasar; All-Time/periode lengkap belum) |
| Wrapped: top tracks/artists/albums, genre, dan personality cards | Ada sebagian (kartu dasar); kalender/discovery perlu implementasi atau verifikasi |
| Wrapped: shareable story cards, year playlist, all-time recap, year-over-year | Ada sebagian (poster gambar dapat disimpan/dibagikan); playlist, All-Time, YoY belum |
| Streak mendengarkan dan milestone | Bangun (tracking audible time belum akurat) |
| Riwayat dengar, Most Played | Ada (kode) |
| Pengenal lagu | Ada (kode; perlu uji izin mikrofon dan layanan) |
| Editor tag | Bangun |
| Pustaka waktu (Library Time Machine) | Pembeda |

## 5. Sosial dan integrasi
| Fitur | Status |
|---|---|
| Listen Together | Basis |
| Jam Bersama (antrean bersama, suara, voting) | Pembeda |
| Scrobble Last.fm dan ListenBrainz | Ada (kode; perlu API credentials/akun nyata) |
| Discord Rich Presence dan OAuth Account Linking | Ada (kode OAuth PKCE + RPC; perlu uji akun nyata) |
| Chromecast dan Cast (full build + Google Play services) | Ada (kode) |

## 6. Offline
| Fitur | Status |
|---|---|
| Unduh lagu dan playlist | Ada (kode) |
| Cache lagu dengan batas ukuran | Ada (kode) |
| Cadangan dan pulihkan data | Ada (kode backup/restore manual + auto-backup ZIP; enkripsi dan pemulihan perlu diuji) |

## 7. Perangkat dan sistem
| Fitur | Status |
|---|---|
| Widget Now Playing: horizontal 4:1 dengan progress yang bergerak dan kontrol | Ada (kode; perlu uji launcher/performa) |
| Widget Now Playing: square 2:2 dengan artwork besar dan frame | Ada (provider dan preview tersendiri; perlu uji launcher) |
| Widget Playlists dan Listening Insights | Ada (kode; perlu preview aktual dan uji launcher) |
| Widget tambahan: Lyrics, Favorites, Recently Played, Quick Controls, Listening Stats | Bangun (provider tambahan belum dibuat) |
| Preview khusus untuk setiap widget dan ukuran (legacy preview + Android 12+ preview layout + Android 15 generated preview bila relevan) | Ada sebagian (Turntable Wide, Cover, Compact, Playlists, Insights) |
| Android Auto | Ada (kode; perlu head unit nyata) |
| Quick settings tile | Ada (kode; tile pengenalan lagu, bukan kontrol pemutar) |
| Wear OS | Opsional |

## 8. Tampilan
| Fitur | Status |
|---|---|
| Tema gelap/terang, warna dinamis sistem/wallpaper dan aksen sampul pemutar | Ada (kode) |
| Wajah Sonavia (UI baru sesuai Sonavia Kit) | Bangun (Fase 0.5) |
| Beberapa desain pemutar | Bangun |
| Sampul album bergerak / Music Canvas | Ada (kode Spotify Canvas dan artwork bergerak AM; perlu uji ketersediaan sumber) |
| Tema widget, frame tipis, sudut membulat, dan opsi transparansi | Bangun |

## Catatan pemeriksaan source (26 Desember 2026; audit backlog terbaru)

Pemeriksaan dilakukan pada kode di branch `main`, bukan hanya berdasarkan README atau klaim upstream:

- **Pemutaran:** `CrossfadeExoPlayerAdapter.kt` menyiapkan track berikutnya melalui precache dan memakai `SilenceSkippingAudioProcessor`; `MediaServiceHandlerImpl.kt` juga mengisi antrean tanpa akhir, mengatur `playbackSpeed` dan `pitch`, serta menghubungkan `PauseWhenMuted`. Gapless, mute dan panggilan telepon tetap perlu diuji di perangkat.
- **Sleep timer:** `core/data/.../SleepTimer.kt` mendukung durasi menit, hitungan lagu, dan akhir antrean, dengan fade sebelum pause. `MediaServiceHandlerImpl.kt` menghubungkannya ke player.
- **Antrean:** `QueueEntity.kt`, `DataStoreManagerImpl.kt`, dan `MediaServiceHandlerImpl.kt` memuat penyimpanan/pemulihan antrean; `ExoPlayerAdapter.kt` menyediakan insert dan pemindahan item.
- **Kualitas audio:** `Config.kt` menyediakan Low, Medium, High Opus, dan High AAC; `MediaQualityViewModel.kt` menyimpan pilihan streaming Wi-Fi, data seluler, dan unduhan. Preset Hemat Data menerapkan kualitas seluler terendah dan artwork lebih kecil tanpa mengubah Wi-Fi/unduhan.
- **Lirik:** `LyricsSourceSearch.kt` memiliki pencarian LRCLIB, LRC Red, KuGou, dan NetEase; UI sumber juga memuat Better Lyrics dan Spotify.
- **Impor:** `ImportRepositoryImpl.kt` membaca ekspor JSON dan link-file JSON, lalu mencocokkan track ke YouTube Music. Tidak ditemukan parser M3U atau impor langsung playlist YouTube Music dari URL, sehingga keduanya tetap **Bangun**.
- **Riwayat/Most Played:** `AnalyticsViewModel.kt` mengambil event pemutaran dan daftar top tracks/artists/albums dari repository analytics.
- **Cast:** `cast/Cast.kt` dan `CastHandoffManager.kt` mengimplementasikan Cast; ketersediaannya bergantung pada full build dan Google Play services.
- **Widget Android:** `TurntableWidget`, `TurntableCompactWidgetReceiver`, `TurntableCoverWidgetReceiver`, `PlaylistsWidgetReceiver`, dan `ListeningInsightsWidgetReceiver` terdaftar. Provider compact 2x1 ditambahkan pada commit `b4125cc`; build Debug #179 berhasil. Launcher Vivo dan interaksi cold-start belum diuji.
- **Discord:** OAuth PKCE, refresh token, callback `discord-1585970539988779040:/authorize/callback`, dan RPC sudah ada. Ikon activity diarahkan ke logo resmi Sonavia. Discord Social SDK native belum terintegrasi; perlu SDK resmi dan evaluasi kelayakan/ketentuan integrasi aplikasi native.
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
| Tempo, pitch, playback speed, sleep alarm | Ada sebagian (pitch, speed, sleep timer; tempo terpisah belum) |
| Radio/stream URL dan podcast sebagai sumber opsional | Bangun |
| Smart playlists berbasis aturan dan mood | Bangun |
| Playlist import M3U/CSV/JSON dan layanan lain sesuai API/ToS | Bangun |
| Sonavia Connect: sinkronisasi LAN/QR dan desktop companion | Ada sebagian (Login Sync + Library Sync; perlu uji antarperangkat dan audit keamanan) |
| Backup/restore terenkripsi, export/import library | Ada sebagian (auto-backup ZIP; restore terenkripsi dan export library belum) |
| Android Auto, Quick Settings Tile, lock-screen surfaces | Ada sebagian (Android Auto + Recognition Tile + MediaSession; perlu uji perangkat) |
| Listen Together, voting queue, scrobbling | Ada sebagian (kode Listen Together dan scrobbler; perlu uji sesi/akun nyata) |

## Dokumen spesifikasi pendukung
- [Sonavia Wrapped](SONAVIA-WRAPPED.md): event model lokal, aturan hitung, privasi, story cards, dan acceptance criteria.
- [Widget System](WIDGET-SYSTEM.md): katalog widget, ukuran target, preview, performa, dan acceptance criteria.

## 10. Pembeda Sonavia
Signal Path Inspector · Quality Ladder · Device Profiles · Jam Bersama · Harmonic Mix · Time Notes · Library Time Machine · Privacy Ledger (rincian di README).

## Urutan kerja (diperbarui)
A. Widget ecosystem: variasi, ukuran, preview, dan interaksi launcher.
B. Sonavia Wrapped: tracking akurat, statistik All-Time/periode, streak/kalender, privasi, story cards.
C. Sound Lab: Signal Path Inspector, route USB DAC, format yang benar-benar terbaca; bit-perfect hanya setelah bukti.
D. Pemutar dan pustaka: koleksi, antrean, playlist, metadata, lirik, sumber lossless resmi.
E. Discord: ikon, Account Linking, dan Social SDK hanya jika paket/ketentuan resmi memungkinkan.
F. Layanan Android: Last.fm, ListenBrainz, Android Auto, Quick Settings, Sonavia Connect, Listen Together, Music Canvas.
G. Stabilitas: integrasi, performa, baterai, memori, crash/ANR, kompatibilitas, dan rilis.

Wajah Sonavia 11 layar Prompt Stitch, mini player, dan bottom navigation tidak termasuk lingkup sesi ini sesuai instruksi terbaru.

Setiap fitur diberi status Direncanakan / Dikerjakan / Ada (kode) / Build lolos / Terverifikasi perangkat / Terhambat. Jangan menaikkan status hanya karena UI atau kode sudah ada.

Setiap fase dianggap selesai hanya jika build lolos dan fiturnya diuji di perangkat.


## Audit menu dan fitur yang dibahas — 27 Desember 2026

Status berikut adalah hasil pemeriksaan source pada HEAD bb60b81, bukan klaim uji perangkat. Terjangkau berarti ada pintu navigasi/permukaan sistem yang ditemukan, bukan berarti fitur lengkap.

| Fitur | Status di kode | Terjangkau dari menu/permukaan | Tindakan |
|---|---|---|---|
| Pemutar file lokal (SAF/MediaStore) | BELUM ADA jalur pemutaran lokal lengkap | Tidak | Bangun; perlu picker dokumen, URI persist, katalog dan integrasi player. |
| Editor tag file | BELUM ADA | Tidak | Bangun; perlu izin tulis URI dan dukungan format aman. |
| Playlist pintar | ADA SEBAGIAN: playlist dinamis bawaan, belum editor aturan | Ya, sebagian lewat Pustaka | Tambah rule builder setelah model aturan dan tes tersedia. |
| Kurangi yang seperti ini dan reset selera | BELUM DITEMUKAN kontrol preferensi persisten | Tidak | Bangun model preferensi, dampak ranking, dan reset. |
| Quick Settings pengenal lagu | ADA RecognitionTileService, bukan tile kontrol pemutar | Quick Settings Android | Uji tile, izin mikrofon, dan layanan nyata. |
| Android Auto | ADA Car App/MediaSession service | Permukaan Android Auto | Uji head unit dan task templates. |
| Jam Bersama | BELUM ADA antrean bersama/voting terpisah; Listen Together tersedia | Dengarkan Bersama tersedia dari Kamu | Rancang fitur terpisah; jangan samakan dengan sinkronisasi sesi. |
| Lirik per kata | BELUM ADA sinkronisasi word-by-word | Pemutar/lirik per baris | Bangun parser timestamp kata dan fallback LRC baris. |
| Equalizer parametrik | BELUM ADA; equalizer 10-band/AutoEq dasar tersedia | Setelan suara/equalizer | Bangun DSP parametrik dan preset per perangkat. |
| Music Canvas | ADA SEBAGIAN: repository/model tersedia, renderer belum terverifikasi | Tidak ditemukan pintu khusus | Sambungkan setelah sumber/API dan renderer nyata tervalidasi. |
| Library Time Machine | BELUM ADA | Tidak | Butuh snapshot/versioning library lokal dan retensi. |
| Wrapped All-Time | ADA SEBAGIAN: YTD/kartu dasar; All-Time belum | Pintu Wrapped/insight untuk fitur dasar | Implementasi agregasi All-Time, periode, dan UI. |
| Wrapped privasi/sesi privat | ADA SEBAGIAN: toggle tracking dan clear history; sesi privat/pengecualian belum | Pintu Wrapped/insight | Tambah exclusion/private session dan tes persistensi. |
| Wrapped ekspor/hapus riwayat | ADA SEBAGIAN: poster share dan clear history; ekspor data terstruktur belum | Pintu Wrapped/insight | Tambah ekspor JSON/CSV dan konfirmasi hapus. |
| Last.fm | ADA kode scrobble/offline queue | Setelan layanan | Uji API key dan akun nyata; jangan masukkan secret ke repo. |
| ListenBrainz | ADA kode scrobble/offline queue | Setelan layanan | Uji token akun nyata dan deduplikasi. |
| Sonavia Connect | ADA SEBAGIAN: Login Sync + Library Sync LAN/QR | Setelan/sinkronisasi | Audit keamanan dan uji dua perangkat; bukan sinkron semua data. |

### Audit popup dan ikon

- Tiga popup upstream ReviewDialog, BlogPromoDialog, dan FootgunsStarDialog dihapus dari pemanggilan Home dan file komponennya.
- Pemeriksaan otomatis CI ditambahkan untuk mencegah pemanggilan ulang string/painter promo upstream dan Res.drawable.mono pada UI umum.
- Ikon launcher bawaan dan lima alias yang diperiksa memakai adaptive icon/foreground Sonavia. Variasi liquid glass, old school, minimalism light/dark, dan pixel dipertahankan karena foreground-nya aset Sonavia. Audit runtime setelah update tetap perlu perangkat.
- Drawable lama mono.xml sengaja belum dihapus sampai pemakaian lintas modul/notifikasi dan atribusi dipastikan tidak memerlukan aset tersebut. Small notification icon harus tetap monochrome Sonavia.
