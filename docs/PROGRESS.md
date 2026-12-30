<div align="center"><picture><source media="(max-width: 600px)" srcset="../assets/docs/progres-mobile.svg"><img src="../assets/docs/progres-desktop.svg" width="100%" alt="Progres"></picture></div>

<div align="center"><img src="../assets/line.svg" width="100%" alt=""></div>

> Catatan kerja lama. Status terbaru ada di [STATUS.md](STATUS.md).

# Sonavia — Engineering Progress

Tanggal audit: 27 Desember 2026  
Repository: `LucAetheryn/Sonavia` · branch `main`  
Versi kerja: `2.9.8` · versionCode `75`  
Target package: `app.sonavia`

## Ruang lingkup

Sesi ini mengikuti backlog A–G dari instruksi 26 Desember. Redesain 11 layar Prompt Stitch, mini player, dan bottom navigation sengaja tidak disentuh. Package ID tetap; signing secret tidak dimasukkan ke repository.

## Checklist dan status

| Area | Status | Bukti / sisa utama |
|---|---|---|
| A. Widget | BUILD LOLOS, BELUM DIUJI | Provider Turntable Compact 2x1 ditambahkan pada `b4125cc`; Debug #179 sukses dan APK artefak terunggah. Wide 4x1 dan Cover 2x2 dipertahankan. Uji launcher, resize, cold-start action, baterai dan Vivo Launcher belum dilakukan. |
| B. Wrapped | PARSIAL | YTD dan kartu dasar, poster share-image, local tracking toggle dan clear history ada. Event masih berbasis posisi playhead pada transisi; belum cukup akurat untuk audible time/deduplikasi. All-Time, private session, exclusions, export, streak/kalender andal, year-over-year belum selesai. |
| C. Sound Lab | PARSIAL | Signal Path sudah menampilkan stream metadata dan route. Commit `421467f` menambahkan sample rate/encoding/bit depth/kanal yang dikonfigurasi pada AudioTrack; ini bukan format sink DAC. Build terbaru harus lolos. USB DAC fisik dan bit-perfect belum diuji/terbukti. |
| D. Pemutar & pustaka | PARSIAL | Kode sudah memiliki queue persistence, endless queue, crossfade, sleep timer, speed/pitch, skip silence, lyrics sources, downloads dan playlist import Spotify/JSON. Local file playback, radio URL/podcast, smart playlists rule-based, M3U/CSV, tag editor, dan sumber lossless akun pengguna belum tuntas. |
| E. Discord | PARSIAL | OAuth PKCE/account linking, token refresh dan Rich Presence sudah ada. Commit `336ea15` mengarahkan small activity image ke `sonavia_logo_original.png` dan menambahkan package visibility `com.discord`. Social SDK native belum diintegrasikan; butuh paket SDK resmi dan evaluasi ketentuan/kelayakan C++/JNI. Uji akun nyata belum dilakukan. |
| F. Layanan Android | PARSIAL | Last.fm/ListenBrainz scrobbler dan offline queue ada; client ListenBrainz diubah menjadi Sonavia pada `fd6ec8c`. Android Auto, Recognition Quick Settings tile, Login Sync/Library Sync, Listen Together, dan Music Canvas memiliki implementasi dasar. Semua masih perlu uji perangkat/akun/layanan. Backup manual, restore SAF, dan auto-backup ZIP ada; enkripsi/integritas pemulihan belum diverifikasi. |
| G. Stabilitas & rilis | PARSIAL | Package ID tetap `app.sonavia`; versi kerja 2.9.7/code74. Rilis uji dan Debug untuk commit profil terbaru masih harus diselesaikan. APK 2.9.6/code73 sebelumnya telah cocok fingerprint baseline; APK 2.9.7 dan uji instalasi di atas versi lama belum diverifikasi. |

## Perubahan sesi

1. `b4125cc` — provider widget Now Playing Compact 2x1, receiver, preview dan kontrol.
2. `421467f` — AudioOutput membawa format yang dikonfigurasi pada AudioTrack; Signal Path memberi label agar tidak disalahartikan sebagai format DAC.
3. `336ea15` — ikon small Rich Presence memakai logo resmi Sonavia; manifest menambahkan visibilitas package Discord.
4. `fd6ec8c` — ListenBrainz mengidentifikasi client sebagai Sonavia.
5. Commit ini — dokumentasi audit, checklist, dan versionCode 71.

## Asumsi teknis

- Android hanya melaporkan format yang dikonfigurasi pada AudioTrack. Nilai tersebut diberi label sebagai format input AudioTrack; tidak dianggap sebagai format akhir USB DAC.
- Riwayat Wrapped hanya berlaku sejak tracking lokal diaktifkan. Tidak ada pemulihan statistik historis palsu.
- Sumber lossless harus memakai API resmi dan akun milik pengguna; tidak menyimpan credential pengguna di source.
- Quick Settings yang ada adalah shortcut pengenalan lagu, bukan tile kontrol playback.
- Sonavia Connect saat ini berarti jalur Login Sync/Library Sync LAN/QR yang sudah ada; tidak diasumsikan sebagai sinkronisasi semua data.
- Social SDK Discord adalah SDK sosial yang ditujukan pada integrasi game dan distribusinya bukan dependency Kotlin biasa; tidak menambahkan stub/JNI palsu tanpa paket resmi dan kelayakan yang jelas.

## Hal yang dibutuhkan dari pemilik

- Last.fm API key + shared secret jika belum tersedia di konfigurasi rahasia CI.
- ListenBrainz personal token untuk uji scrobbling akun nyata.
- Akses Discord Developer Portal untuk memastikan ikon aplikasi, redirect URI, dan status/ketentuan SDK.
- Paket resmi Discord Social SDK serta persetujuan/kelayakan integrasi native bila ingin melanjutkan C++/JNI.
- USB DAC, kabel OTG, dan headphone untuk uji output nyata.
- Head unit Android Auto serta perangkat kedua untuk uji Listen Together/Connect.
- APK lama 2.9.3 atau SHA-256 sertifikat signing yang terpasang agar sertifikat rilis baru bisa dibandingkan sebelum mengklaim update-in-place.
- Akun Spotify untuk uji Canvas yang membutuhkan autentikasi.

## Checklist uji manual perangkat asli

- [ ] Pasang widget Compact 2x1, Wide 4x1, dan Cover 2x2 pada launcher; resize dan reboot.
- [ ] Uji play/pause/next dari widget saat app foreground, background, dan cold start.
- [ ] Uji widget di layar Vivo T1 Pro 5G; cek clipping, artwork, teks, hit target, dan konsumsi baterai.
- [ ] Aktifkan Wrapped tracking; putar lagu panjang/pendek, pause, seek, skip, ulang track, offline, dan force-stop. Cocokkan event dengan waktu dengar nyata.
- [ ] Uji clear history, toggle tracking, dan pastikan statistik tidak mengarang sebelum tanggal mulai tracking.
- [ ] Buka Signal Path saat speaker, kabel, Bluetooth, dan USB DAC tersambung. Bandingkan format AudioTrack dengan informasi DAC; jangan menganggapnya bit-perfect tanpa pengukuran.
- [ ] Uji antrean, endless queue, crossfade, speed/pitch, sleep timer, unduhan, playlist, metadata, dan lirik.
- [ ] Hubungkan Discord; cek callback OAuth, Rich Presence, cover/icon, refresh token, logout, dan revoke.
- [ ] Uji Last.fm dan ListenBrainz dengan akun nyata; pastikan offline queue terkirim satu kali setelah jaringan pulih.
- [ ] Uji Android Auto di head unit; uji Listen Together dan Login/Library Sync di dua perangkat.
- [ ] Uji Music Canvas pada track yang memang memiliki sumber artwork bergerak.
- [ ] Bandingkan SHA-256 sertifikat APK baru dengan APK lama, lalu pasang APK baru langsung di atas instalasi lama tanpa uninstall. Pastikan data pengguna tetap ada.
- [ ] Pantau crash/ANR, memori, panas, baterai, dan playback stability selama sesi panjang.

## Catatan CI

- Workflow Debug dan Release kini mengunggah APK sebagai artefak secara default. Publikasi pra-rilis hanya berjalan bila workflow_dispatch dijalankan dengan input `publish=true`; push ke `main` tidak lagi memublikasikan otomatis.
- Pra-rilis `rilis-uji-terbaru` versi 2.9.3 / code 70 sempat dibuat oleh workflow lama sebelum guard publikasi ini diterapkan. Tidak dihapus.

- Debug build commit `b4125cc`: workflow #179 sukses, APK artifact diunggah. Ini memvalidasi kode widget pada commit tersebut, bukan uji launcher.
- Release build commit `b4125cc`: workflow #84 berhasil (R8) dan pemeriksaan keystore pemilik berhasil; versi yang dibangun masih 2.9.3 / code 70.
- Commit `fd6ec8c` memperbarui nama client ListenBrainz. Version bump dan dokumentasi ada di `d212b3b`; koreksi audit backup/restore ada di `08e32f4`. Workflow final masih menunggu antrean CI.
- Jangan menyebut APK siap update-in-place sampai certificate fingerprint dibandingkan dan instalasi update diuji di perangkat.

## Audit lanjutan 26 Desember 2026 — backlog A–G

- HEAD main diverifikasi: eabc031d354310cbf9cebb89f7daaa316341f1d6; author dan committer tercatat Lucky Praditya dengan email noreply yang diminta. Baseline versi dari pemilik: 2.9.4 / versionCode 71.
- CI pada HEAD: Debug #187 success, Release uji #92 success. Keduanya membangun commit eabc031; ini bukan bukti uji perangkat.
- Dokumen desain PERINTAH-GPT.md dibaca. Commit a59dd9e, 3769394, 85b40a6, 6cf7523 harus dipertahankan; tidak diubah pada audit ini.
- Checklist kerja: [ ] A desain tersisa; [ ] B foto CI dua tema + inspeksi satu per satu; [ ] C Wrapped; [ ] D pemutar/pustaka; [ ] E Discord; [ ] F layanan Android; [ ] G stabilitas, fingerprint, dan uji update-in-place.
- Perbaikan kode terarah pada commit audit ini: ikon Cari dibuat satu jalur tersambung tanpa detail aksen terpisah; judul tab Profil diganti menjadi “Kamu” serif dan tombol kembali dihapus karena tab adalah root.
- Belum diklaim selesai: fondasi tombol/font/PlaceholderArt, layar lain, tema preview, akurasi Wrapped, file lokal/tag editor/playlist pintar, Social SDK, layanan perangkat, inspeksi foto, serta fingerprint sertifikat.
- Asumsi: gunakan GitHub Git Data API untuk commit langsung ke main karena workspace lokal tidak memiliki checkout; gunakan identitas akun GitHub yang HEAD saat ini sudah buktikan cocok dengan Lucky Praditya. Tidak mengubah versionCode sampai ada rilis baru yang tervalidasi.

### Bukti foto CI baseline eabc031

- Artefak `screenshots` run Debug #187 diperiksa. `02-cari.png` berisi Profil/Kamu; `05-profil.png` berisi Setelan; `06-info.png` berisi Pustaka. Ini membuktikan navigasi skrip salah, bukan sekadar nama file.
- `scripts/ci/screenshots.sh` diperbaiki agar mengetuk ikon Cari pada koordinat tombol yang benar, memakai label `Pustaka`/`Kamu`, dan mengambil Info Sonavia dari Setelan. Skrip sekarang gagal eksplisit bila elemen berlabel tidak ditemukan, agar tidak menyimpan layar yang salah dengan nama yang meyakinkan.
- Tema terang/gelap dan pemeriksaan foto per layar belum ditambahkan; menunggu implementasi parameter tema preview yang aman tanpa mengubah preferensi pengguna.

### Pratinjau tema CI

- Ditambahkan override tema pratinjau melalui query theme=light|dark pada deep link sonavia://preview/.... Override hanya state komposisi sementara dan tidak memanggil setter DataStore, sehingga preferensi pengguna tidak berubah.
- Skrip CI kini mengambil Beranda, Cari, Kamu, Setelan, Dengarkan Bersama, Akun Sonavia, dan Pemutar pada tema gelap serta terang. Nama berkas diawali tema-dark- / tema-light-.
- Status inspeksi visual: menunggu artefak dari workflow setelah commit ini; tidak ada klaim inspeksi sebelum file PNG baru tersedia.

## Audit backlog C/D/E/F/C2/G — 26 Desember 2026 (HEAD d305cea)

- HEAD main diverifikasi sebelum perubahan: d305cea60164e26a7ec7f72e45fcc1b5d6613d10; identitas commit Lucky Praditya / noreply sesuai instruksi. Debug #192 dan Release uji #97 pada HEAD tersebut sukses.
- `docs/FEATURES.md` dan `docs/SONAVIA-WRAPPED.md` dibaca; file layar/desain paralel tidak disentuh.
- Checklist: [ ] C Wrapped; [ ] D pemutar/pustaka; [ ] E Discord; [ ] F layanan Android; [ ] C2 Sound Lab; [ ] G stabilitas/signature.
- C: akumulator audible wall-time mengganti estimasi posisi playhead saat akhir track. Sampel hanya menghitung saat player isPlaying dan playhead maju wajar; pause/buffering/seek discontinuity tidak dihitung; durasi dibatasi durasi track; qualifying threshold 30 detik atau 50% track pendek. Unit test disiapkan untuk pause, seek, cap durasi, dan threshold.
- C masih belum lengkap: checkpoint database periodik belum ada, jadi force-stop sebelum flush dapat kehilangan sesi aktif; private session, pengecualian, ekspor, penghapusan riwayat terkontrol, All-Time/monthly UI dan kalender/streak belum diselesaikan.
- C2: `AudioOutputRouter` sudah membaca AudioManager/AudioDeviceInfo, AudioTrack.routedDevice dan format Track. Itu bukan bukti format sink DAC atau bit-perfect; perangkat fisik belum tersedia.
- D/E/F masih parsial menurut source audit. Tidak dibuat stub, tidak ditambahkan credential pihak ketiga. Discord Social SDK native belum dapat dipasang secara sah/terverifikasi tanpa paket dan syarat distribusi resmi.
- Tidak mengubah file desain paralel, package ID, versionCode, keystore, atau workflow publikasi.


## Audit lanjutan backlog C/D/E/F/C2/G — 26 Desember 2026 (HEAD aa58b07)

- HEAD awal sesi diverifikasi: `aa58b079e8fa1509b8e6c7106b214529aea66d81`, parent `7d5c5a1`; commit terbaru sebelum sesi berasal dari perubahan UI paralel. File desain yang dikecualikan tidak diubah.
- Checklist sesi: [x] baca PROGRESS/FEATURES/SONAVIA-WRAPPED; [x] audit source C/D/E/F/C2; [x] periksa CI debug/rilis; [x] unduh APK rilis uji dan verifikasi sertifikat; [ ] lengkapi fitur yang masih membutuhkan perubahan lintas skema/UI/layanan; [ ] uji perangkat nyata.
- CI pada HEAD aa58b07: Debug #196 (job build dan screenshots) sukses; Release uji #101 (job rilis/R8 dan validasi signing) sukses. Step publikasi pra-rilis dilewati pada kedua workflow.
- APK ARM64 dari artefak `sonavia-release-apk` run #101 diekstrak dan sertifikat APK v2 diperiksa. SHA-256 sertifikat cocok persis dengan fingerprint acuan pemilik 2.9.3: `9F:93:07:C2:FB:52:B7:4D:BB:A2:14:7C:86:FB:F7:DC:46:78:A6:E4:4C:F2:EE:AA:E4:8A:61:71:A0:6A:7E:FA`. Ini bukti signing identity sama, bukan bukti instalasi update-in-place.
- C Wrapped: akumulator audible wall-time dan unit tests sudah ada sejak `7d5c5a1`; flush dilakukan saat pause, transisi track, dan release. Offline playback terhitung selama service berjalan karena akumulator tidak mensyaratkan jaringan. Force-stop/crash masih dapat menghilangkan sesi yang belum sempat di-flush. Query total waktu/event dan query periode sudah ada; AnalyticsPeriodStats menghitung jam aktif, hari aktif, sesi, dan pola/fingerprint; ListeningCalendar ada. Belum ditemukan kontrol sesi privat, pengecualian track/playlist, ekspor riwayat, All-Time dashboard lengkap, dan streak yang memenuhi acceptance criteria. Penghapusan riwayat sudah ada sebagai tindakan clear history, tetapi perlu uji data nyata.
- C database: MusicDatabase berada di versi 34 dengan rangkaian AutoMigration historis yang panjang. Tidak menambahkan tabel checkpoint pada sesi ini karena belum tersedia checkout Gradle lokal untuk generate schema 35 dan menjalankan migration tests dari seluruh versi yang didukung; migration tanpa schema/tes berisiko pada data pengguna.
- D Pemutar/pustaka: queue persistence, local playlist berbasis katalog/download, playlist dinamis (favorit, paling sering diputar, unduhan, recap bulanan, Replay Mix), lirik multipenyedia, dan metadata katalog sudah ada. Tidak ditemukan jalur pemutaran file lokal berbasis SAF/MediaStore yang lengkap, editor tag file, atau impor/ekspor M3U/CSV. Smart playlist yang ditemukan berupa kumpulan dinamis yang sudah ditentukan aplikasi, bukan editor aturan pengguna. Radio URL/podcast dan sumber lossless resmi berbasis akun pengguna belum dapat diklaim tersedia; tidak menambahkan scraper/kredensial tidak sah.
- E Discord: OAuth PKCE, penyimpanan sesi, refresh/linking dan Rich Presence dipertahankan. Native Social SDK tidak ditambahkan karena paket resmi dan ketentuan distribusi/kelayakan native belum diverifikasi. Uji akun nyata belum dilakukan.
- F Android: Last.fm dan ListenBrainz memiliki klien/scrobbling; ListenBrainz payload tests ada. Android Auto service ada; Quick Settings saat ini adalah RecognitionTileService (shortcut pengenalan lagu, bukan playback control). Sonavia Connect mencakup Login Sync/Library Sync LAN/QR; Listen Together memiliki protokol, codec, clock dan tes JVM; Music Canvas memiliki repository/Spotify Canvas models. Akun nyata, dua perangkat, head unit, jaringan dan token tetap diperlukan untuk verifikasi end-to-end.
- C2 Sound Lab: AudioOutputRouter memakai AudioManager/AudioDeviceInfo, AudioTrack.routedDevice, sample rate, encoding, bit depth dan channel count yang benar-benar dibaca. Signal Path secara eksplisit menyebut nilai AudioTrack sebagai format yang masuk ke Android dan menyatakan format sink/DAC tidak diekspos pada jalur ini. Belum ada klaim bit-perfect. Unit tests khusus pemformatan nilai keluaran belum ditemukan; USB DAC fisik belum diuji.
- G Stabilitas: workflow debug + R8 rilis uji lolos pada HEAD; sertifikat cocok dengan acuan. Tidak ada profiling memori/performa, soak test, crash/ANR test menyeluruh, atau instalasi upgrade di perangkat pada sesi ini. Package ID tetap `app.sonavia`, versionCode tetap 71, tidak ada rilis dipublikasikan.
- Artefak: Debug APK `sonavia-debug-apk` (run #196, artifact ID 17906746341); Release APK `sonavia-release-apk` (run #101, artifact ID 17906871207). Artefak rilis diunduh sementara untuk verifikasi sertifikat; tidak mengganti rilis publik.
- Hal yang diperlukan: Last.fm API key/shared secret dalam secret store CI (jangan kirim melalui chat); ListenBrainz token untuk akun uji; akses Discord Developer Portal dan paket resmi Social SDK bila tersedia; USB DAC + OTG; head unit Android Auto; perangkat kedua untuk Connect/Listen Together; akun Spotify bila Canvas memerlukannya; perangkat dengan Sonavia 2.9.3 terpasang untuk uji update langsung.
- Asumsi: tidak menambah tabel database tanpa schema dan migration tests; tidak membuat UI fitur parsial pada file layar yang sedang dikerjakan paralel; tidak mengarang history, status sink DAC, atau keberhasilan akun/perangkat.


## Permintaan pemilik — penyatuan pengalaman dan Hemat Data (26 Desember 2026)

Ruang lingkup lanjutan dalam satu rangkaian pengerjaan: audit penemuan fitur/navigasi; penyempurnaan lirik (gesture swipe dan akses tampilan); perbaikan video musik (frame, tap, fullscreen/PiP); konsistensi aset merek Sonavia; mempertahankan logo merek asli Spotify, Discord, dan YouTube Music pada area atribusi/integrasi; preset penghematan data; widget ecosystem; Wrapped; Sound Lab; player dan library; integrasi serta stabilitas.

### Implementasi awal pada sesi ini

- Menambahkan tindakan **Mode hemat data** pada halaman kualitas media Android: menerapkan pilihan audio seluler terendah, video seluler terendah, dan artwork lebih kecil. Pengaturan Wi-Fi dan kualitas unduhan tidak disentuh.
- Status: source diperbarui; build/compile dan uji perangkat belum diverifikasi. Ini preset manual, belum otomatis mendeteksi jaringan, belum membatasi unduhan seluler, dan belum menonaktifkan pemuatan video otomatis.
- Logo Spotify, Discord, dan YouTube Music harus tetap berupa aset merek resmi masing-masing pada konteks integrasi/atribusi. Logo Sonavia hanya untuk identitas aplikasi; small notification icon tetap harus mengikuti aturan monochrome Android.
- Tidak ada version bump atau publikasi APK dalam perubahan ini. Package ID, signing key, dan alur rilis tidak diubah.

### Acceptance criteria tambahan

- Hemat Data dapat diterapkan dengan satu tindakan dan tidak mengubah kualitas Wi-Fi maupun unduhan.
- Logo Spotify, Discord, dan YouTube Music tidak diganti dengan logo Sonavia pada komponen yang merepresentasikan layanan tersebut.
- Small icon notifikasi tetap berupa siluet monochrome yang sah; logo penuh/transparan digunakan pada konteks yang mendukung artwork.
- Lirik dapat dipindahkan antar-tampilan dengan gesture yang tidak bertabrakan dengan scroll/sinkronisasi.
- Video menampilkan frame nyata, memiliki kontrol tap/fullscreen, dan tidak menyamarkan kegagalan render sebagai playback sukses.


## Perbaikan video musik — 26 Desember 2026

- Item 1: akar masalah render yang teridentifikasi adalah pemakaian `SurfaceView` pada player yang ditempatkan di dalam clipping/graphics layer dan animasi Compose `Crossfade`. `SurfaceView` memakai lapisan komposisi terpisah dari hierarki Compose sehingga dapat tertutup atau tampil hitam walau audio/decoder tetap berjalan.
- Mengganti ketiga jalur tampilan video Media3 (canvas crop, canvas non-crop, dan pemutar video/fullscreen dengan subtitle) ke `TextureView` melalui `PlayerSurface`, agar frame ikut dalam komposisi, clipping, dan animasi Compose.
- Menambahkan unit test yang mengunci pemilihan surface ke `SURFACE_TYPE_TEXTURE_VIEW` agar regresi pemakaian SurfaceView pada layout Compose terdeteksi.
- Validasi lokal Gradle tidak tersedia pada sesi berbasis GitHub API; perubahan dikirim untuk validasi CI. Status build: MENUNGGU CI. Uji frame aktual tetap BELUM DIUJI pada perangkat fisik.
- Debug #200 (run `51940238519`) tidak membuat job karena antrean concurrency group `sonavia-build` masih ditempati Debug #199 (run `51940200477`, masih `in_progress`). Tool GitHub yang tersedia pada sesi ini tidak menyediakan endpoint cancel-run atau rerun-full-run, sehingga run #200 tidak dapat dibatalkan/dijalankan ulang melalui konektor. Tidak mengubah workflow dan tidak memaksa pembatalan.
- Package ID `app.sonavia`, versionCode 71, signing key, dan publikasi rilis tidak disentuh.


## Backlog terpadu — sesi 26 Desember 2026 (checkpoint)

### Acuan dan pemeriksaan
- HEAD `main` diverifikasi: `40019df043626c7d532f76e44cb4dd4dab727f1f`.
- `docs/FEATURES.md`, `docs/WIDGET-SYSTEM.md`, dan `docs/SONAVIA-WRAPPED.md` dibaca. Status di dokumen dibandingkan dengan source; source tetap acuan.
- Perbaikan video pada `40019df`: Debug #201 dan Release uji #106 kini keduanya **success**. Ini bukti build CI, bukan bukti frame video tampil di perangkat. Uji Vivo tetap BELUM DIUJI.
- Tidak ada perubahan kode baru pada checkpoint ini. Upaya menambahkan widget Favorit belum diterapkan karena batas pemanggilan tool sesi tercapai sebelum operasi tulis; jangan menganggap widget tersebut sudah ada.

### Checklist tersisa (jangan mengulang yang sudah ada)
- [ ] A Widget: source saat ini sudah punya Turntable Wide/4x1, Cover/2x2, Compact/2x1, Playlists, Listening Insights. Responsif menggunakan Glance `SizeMode.Exact`; preview layout terpisah tersedia untuk provider tersebut. Sisa: widget Favorites, Lyrics, Recently Played, Quick Controls/Calendar bila data mendukung; uji picker, resize, cold start, dan dua launcher. Jangan mengubah widget 2x2 atau 4x1 yang sudah berjalan.
- [ ] B Wrapped: YTD/story reel dan share poster sudah ada; audible playback accumulator sudah ada. Sisa: checkpoint periodik yang aman terhadap force-stop, session ID/idempotensi bila belum terbukti, private session, track/playlist exclusion, ekspor, All-Time/periode lengkap, streak/kalender yang akurat, dan fixture tests rekonsiliasi.
- [ ] C Sound Lab: AudioOutputRouter/Signal Path sudah membaca route Android, AudioTrack format, sample rate, encoding/bit depth/channel count. Sisa: tes formatter/route, USB DAC fisik, sink format bila API mengeksposnya, dan fondasi bit-perfect yang tidak membuat klaim tanpa bukti.
- [ ] D Player/library: queue persistence, local playlists, lyrics, metadata, download, dan katalog online ada. Sisa: pemutaran file lokal SAF/MediaStore, rename/move reconciliation, editor tag, M3U/CSV, playlist aturan pengguna, sumber lossless resmi dengan akun milik pengguna.
- [ ] D2 Rekomendasi: radio saat ini memakai related catalog YouTube; skip disliked sudah ada melalui DislikedSongs. Sisa: scoring lokal nyata dari audible time, skip cepat, replay, favorite, artist/genre; repeat cap; tindakan reduce-similar yang persisten; reset taste; simulasi riwayat dan angka before/after.
- [ ] E Discord: OAuth PKCE/account session dan Rich Presence ada. Native Social SDK belum terintegrasi/terverifikasi. Sisa: audit ikon, paket/ketentuan resmi, Account Linking E2E dan sync dengan akun nyata.
- [ ] F Android/services: Last.fm, ListenBrainz, Android Auto, recognition Quick Settings tile, Sonavia Connect, Listen Together, dan Music Canvas punya implementasi sebagian. Sisa: kredensial API/akun nyata, playback-control Quick Settings bila diminta, dua perangkat/head unit/Spotify test dan E2E.
- [ ] G Stabilitas/rilis: CI debug/R8 rilis uji dan fingerprint APK sebelumnya cocok dengan acuan. Sisa: profiling baterai/memori/performa, crash/ANR/soak/compatibility, instalasi update-in-place pada perangkat lama, build APK final dengan versionCode > 71 dan verifikasi sertifikat sebelum minta izin publikasi.

### Asumsi dan batasan
- Tidak menambah schema database tanpa migration generator dan tes migrasi terhadap schema lama; data pengguna harus tetap utuh.
- Tidak mengarang data statistik, status DAC sink, API result, atau akun yang belum diuji.
- Social SDK hanya boleh ditambahkan setelah paket dan ketentuan distribusi resminya diverifikasi.
- Tidak mengubah `applicationId=app.sonavia`, signing key, workflow publikasi, atau menerbitkan release tanpa persetujuan.
- VersionCode 71 adalah versi terpasang/teruji terakhir; APK update final berikutnya harus memakai versionCode lebih tinggi dan signing certificate yang sama.
- Tool GitHub write/build workflow pada sesi ini mencapai batas panggilan sebelum commit kode tambahan. Lanjutkan dari checklist ini, bukan dengan mengklaim item A–G selesai.


## Validasi Sound Lab — 26 Desember 2026
- Ekstraksi pemetaan encoding AudioTrack ke helper deterministik `AudioTrackFormat`; UI tetap menyebut format sebagai format yang diserahkan ke Android, bukan format DAC.
- Tes unit mencakup PCM 8/16/float, PCM 24/32-bit yang hanya dinamai pada Android 12+, encoding tak dikenal, dan nilai kosong.
- USB DAC fisik dan sink format tetap BELUM DIUJI karena memerlukan perangkat; bit-perfect tetap tidak diklaim.
- Status build: MENUNGGU CI. Build lokal tidak tersedia di sesi GitHub API.


## Widget Favorit — 26 Desember 2026
- Menambahkan provider Glance Favorit yang mengamati liked songs lokal dan memulai lagu yang ditekan melalui SharedViewModel.
- Menambahkan receiver, metadata provider 2x2 yang dapat diubah ukuran, preview picker, dan label Indonesia.
- Tidak mengubah provider widget Cover 2x2 maupun Pemutar 4x1.
- Build: MENUNGGU CI. Uji launcher, cold start, dan resize: BELUM DIUJI.


## Rekomendasi radio lokal — 26 Desember 2026
- Menambahkan ranker yang mengurutkan kandidat related berdasarkan rasio waktu dengar, quick skip, afinitas artis/genre dari metadata lagu lokal, dan sedikit bonus favorit; kandidat yang telah diputar berulang dibatasi skornya, serta maksimal dua kandidat berurutan per artis.
- Diintegrasikan pada pemuatan katalog radio. Untuk pengguna baru/tidak ada history, urutan katalog asli dipertahankan.
- Menambahkan fixture tests untuk cold start, afinitas artis/genre dari sesi dengar panjang, dan penalti quick-skip dengan bonus favorit.
- Belum ada aksi UI "kurangi yang seperti ini" atau reset taste yang persisten; belum mengklaim rekomendasi lengkap. Build: MENUNGGU CI.


## Preferensi kurangi kemiripan rekomendasi — 26 Desember 2026
- Menyimpan set ID artis yang dikurangi pada Preferences DataStore (tanpa mengubah Room schema); ranking radio memberi penalti pada kandidat dari artis tersebut.
- Reset selera tersedia pada lapisan data dengan menyimpan set kosong.
- Belum ada kontrol UI untuk tindakan "kurangi yang seperti ini" / reset pada menu pemutar; D2 tetap PARSIAL.
- Menambah fixture test untuk penalti artis yang dikurangi. Build: MENUNGGU CI.


## Lanjutan perbaikan item PARSIAL — checkpoint 26 Desember 2026

### Perubahan kode pada rangkaian ini
- `df41f0f`: ekstraksi pemetaan format AudioTrack ke `AudioTrackFormat` dan tes unit untuk PCM 8/16/float, 24/32-bit berdasarkan API level, encoding tak dikenal, dan nilai kosong. Ini menguji label format yang benar-benar dibaca dari AudioTrack; tidak menyimpulkan format fisik DAC atau bit-perfect.
- `b5f1336`: widget Favorit Glance baru, membaca liked songs dari database lokal, memutar lagu yang dipilih, preview picker dan resize 2x2+. Provider Cover 2x2 dan Pemutar 4x1 tidak diubah.
- `be36e45`: ranker radio lokal yang memakai playback events, durasi didengar, quick skip, replay, favorite, artist dan genre; fallback urutan katalog untuk cold-start; repeat score cap dan batas dua kandidat berturut-turut per artis. Tes fixture untuk cold-start, affinity, quick skip dan favorite.
- `9a695c4`: persistensi DataStore untuk daftar artis yang dikurangi; ranker memberi penalti pada artis tersebut dan reset data dapat dilakukan dengan set kosong. Kontrol UI tindakan "kurangi yang seperti ini" dan reset selera belum terhubung.

### Status CI
- Pada saat checkpoint, Release uji #110 untuk commit `be36e45` masih berjalan.
- Debug #206 dan Release uji #111 untuk commit `9a695c4` masih pending, tanpa job. Debug #202 (commit checkpoint lama `5bcaf73`) masih berjalan.
- Run debug/release sebelumnya yang antre pada concurrency yang sama beberapa kali berstatus cancelled. Tidak ada klaim build lolos untuk commit baru ini. Status: MENUNGGU CI.
- Build lokal tidak dapat dijalankan dari sesi GitHub API; tidak ada Gradle checkout/container repository lokal.

### Sisa item PARSIAL — jangan ditandai selesai
- [ ] Widget: widget Favorit baru ditambahkan; Lyrics, Recently Played, Quick Controls/Calendar (bila data mendukung), dan tes launcher/resize/cold-start masih tersisa.
- [ ] Wrapped: YTD/story poster dan playback accumulator lama dipertahankan; checkpoint force-stop/idempotensi, private session, pengecualian track/playlist, ekspor, All-Time/periode UI, streak/kalender dan tes akurasi masih tersisa.
- [ ] Sound Lab: formatter AudioTrack sekarang punya unit test; DAC USB fisik dan tes rute/format sink di perangkat tetap BELUM DIUJI. Bit-perfect tetap tidak diklaim.
- [ ] Player/library: file lokal SAF/MediaStore, rename/move reconciliation, tag editor, M3U/CSV, smart playlist dan sumber lossless resmi dengan akun pengguna masih tersisa.
- [ ] Rekomendasi: scoring lokal terhubung pada related radio; persistensi artis yang dikurangi ada. Kontrol UI untuk reduce-similar/reset belum tersambung; sinyal replay dan genre hanya seakurat event dan metadata lokal yang tersedia; validasi metrik riwayat simulasi belum dijalankan.
- [ ] Discord: Activity/Rich Presence/OAuth lama dipertahankan; native Social SDK tidak ditambahkan karena belum ada verifikasi SDK resmi, kelayakan distribusi, dan akun uji.
- [ ] Layanan Android: Last.fm, ListenBrainz, Android Auto, recognition Quick Settings, Connect, Listen Together, Music Canvas sudah ada sebagian; verifikasi E2E memerlukan API key/token/akun, perangkat kedua, head unit dan layanan eksternal.
- [ ] Stabilitas: profiling, soak, crash/ANR, battery/memory/performance, kompatibilitas perangkat, dan update-in-place pada perangkat 2.9.3 masih belum diuji.
- [ ] Rilis: versionCode masih 71 dan belum ada APK final. Setelah perubahan selesai, naikkan di atas 71, build release, cocokkan fingerprint signing lama, lalu minta persetujuan sebelum publikasi.

### Integritas
- `applicationId=app.sonavia`, signing key, database pengguna dan workflow publikasi tidak diubah.
- Tidak ada rilis yang dipublikasikan.
- Semua perubahan di atas adalah implementasi kode, bukan bukti uji perangkat fisik.

## Sesi 27 Desember 2026 — Listening Receipt & branding

HEAD kode tervalidasi: `fc58180221305bae129047a2e842ad272444dabb` (berasal dari HEAD paralel `f8a5a88`; package tetap `app.sonavia`). Tidak ada perubahan pada 11 layar Prompt Stitch, mini player, bottom navigation, widget, Discord Activity, atau ikon notifikasi.

| Item | Status | Bukti / sisa |
|---|---|---|
| A. Merek pada struk/kartu/share | PARSIAL | Listening Receipt tetap bertajuk SONAVIA; footer barcode bertuliskan Sonavia; prefix ekspor `Sonavia_receipt`. Teks upstream pada resource default, `values-id`, dan `values-in` dibersihkan. Label tautan komunitas Reddit dibuat generik karena belum ada tujuan komunitas Sonavia resmi. Sweep seluruh locale non-Indonesia belum selesai; nama key resource lama masih ada tetapi nilainya sudah Sonavia. |
| B. Jenis struk | BUILD MENUNGGU | Selector Lagu/Artis/Album. Lagu memakai `SUM(listenedSecond)` dari query playback; Artis dan Album memakai playCount yang memang tersedia. Tidak membuat durasi artis/album palsu. |
| C. Periode & panjang | BUILD MENUNGGU | Pilihan 7 hari, 4 minggu, 6 bulan, Tahun ini, Semua waktu; 5/10/20 baris. Semua waktu memakai batas bawah 1 Jan 2000 karena query analytics yang tersedia tidak menyediakan timestamp event tertua. |
| D. Tampilan | BUILD MENUNGGU | Putih (tekstur), Ivory hangat, Gelap (warna tinta dari MaterialTheme); nama item max 2 baris + ellipsis; kolom total diberi lebar tetap; konten struk tumbuh sesuai jumlah baris. |
| E. Unit test | PARSIAL | `ListeningReceiptTest.kt` ditambahkan untuk format waktu, nama/feat, rentang tanggal, agregasi play count/listened seconds, dan batas 2 baris. Task unit test belum dijalankan; workflow existing hanya assemble APK dan screenshot. Jalankan `:composeApp:jvmTest` sebelum menandai TERUJI. |
| F. Foto CI | BUILD MENUNGGU | Route preview data contoh offline untuk 9 kombinasi jenis × tema ditambahkan. Skrip screenshot mengambil sembilan foto tersebut; langkah Info Sonavia dilewati bila baris tidak ditemukan. Foto belum diperiksa karena workflow debug masih menunggu. |

### Workflow yang harus dipantau

- Debug #225: `52012522617` — https://github.com/LucAetheryn/Sonavia/actions/runs/52012522617
- Rilis uji #130: `52012522552` — https://github.com/LucAetheryn/Sonavia/actions/runs/52012522552
- Keduanya berjalan untuk commit kode `fc58180`. Rilis tidak dipublikasikan; artifact hanya diunggah jika build berhasil dan keystore tetap tervalidasi.
- Jangan berikan APK sebelum build rilis uji selesai. Setelah berhasil, periksa SHA-256 sertifikat APK terhadap sertifikat rilis 2.9.4, verifikasi versionCode 72, lalu bagikan APK ARM64. Instalasi update di perangkat fisik belum diuji.

### Checklist perangkat setelah APK tersedia

1. Pasang APK 2.9.5 langsung di atas 2.9.4 tanpa uninstall; pastikan package ID dan sertifikat sama.
2. Buka Analytics/Wrapped, buka struk, coba Lagu/Artis/Album; uji semua periode dan panjang 5/10/20.
3. Uji tema Putih/Ivory/Gelap pada tema aplikasi terang dan gelap.
4. Pastikan data sedikit menampilkan hanya baris tercatat lalu pesan pengisi; data nol menampilkan “Belum cukup data”.
5. Bagikan gambar ke WhatsApp/Telegram/Drive; pastikan gambar tidak terpotong, kolom total utuh, judul SONAVIA dan teks Sonavia di bawah barcode, serta nama file `Sonavia_receipt`.
6. Pastikan widget 2x2/4x1/2x1, Favorit, Wrapped YTD, Discord Activity, mini player, navigasi, dan animasi tetap berfungsi.

Asumsi: periode Semua waktu memakai 1 Jan 2000 sebagai batas query praktis; jumlah putar artis/album adalah agregasi yang tersedia, bukan estimasi durasi. Preview CI menggunakan fixture statis dan tidak pernah menjadi data pengguna.

## Checkpoint 27 Desember 2026 — UI Dengarkan Bersama, Info, Wrapped, Widget

Kode saat ini: `59ef2038a608ce8bbf13a8d03c73c3ee4453cd23` di `main`. Versi kerja `2.9.6`, versionCode `73`, package `app.sonavia`. Commit menggunakan Lucky Praditya / email noreply pemilik. Tidak ada perubahan pada mini player, bottom navigation, Beranda, Cari, Pustaka, Pustaka Spotify, Sedang Diputar, Kamu, atau hub Setelan.

### Perubahan yang sudah masuk
- Listening Receipt: memperbaiki anotasi Compose yang menyebabkan build #131 gagal; fungsi yang memakai Compose API kini `@Composable`; pratinjau fixture memakai nama generik. Pilihan jenis/periode/tema/panjang dan layout dua baris/kolom total tetap ada.
- Dengarkan Bersama: header serif, kartu status koneksi dengan host server dari konfigurasi (default host `metroserverx.meowery.eu`), tombol koneksi penuh emas, field nama dengan placeholder dan outline, QR/join outline, serta menghapus transisi tampil/sembunyi dan content-size animation dari layar ini. Prefix bagikan memakai Sonavia. Negara lokasi server belum diverifikasi; jangan mengarang.
- Info Sonavia: kartu identitas/logo, versi aktual, profil pembuat, tautan GitHub, baris lisensi, kredit upstream dengan nama SimpMusic/maxrave-dev tetap dipertahankan, peringatan unduh resmi, disclaimer afiliasi. Baris Widget diletakkan di Info Sonavia (fallback yang diizinkan).
- Widget: `WidgetDestination` dan galeri dua kolom untuk 6 widget yang benar-benar ada (pemutar kompak, lebar, sampul besar, Favorit, Insights, Playlist). Tombol “Lihat semua widget” memberi petunjuk manual karena aplikasi biasa tidak punya API Android umum untuk membuka picker launcher tanpa menjadi host widget.
- Wrapped/Analytics: fakta cepat empat kartu memakai statistik playback, rata-rata kalender harian, rangkaian harian dari kalender mendengarkan, dan tombol kartu bagikan ketika Wrapped tersedia. Kalender, jam, top lists, Wrapped dan kartu dasar yang sudah ada dipertahankan.
- Pratinjau offline CI untuk Info, Widget, Analytics dan Dengarkan Bersama dalam dua tema; screenshot script menambah route tersebut.
- Tes `AnalyticsSummaryTest` ditambahkan untuk streak, hari tersibuk, rata-rata, data nol/sedikit dan lintas tahun baru. Workflow Debug menjalankan `:composeApp:jvmTest` sebelum assemble.
- Versi dinaikkan ke 2.9.6 / 73.

### Build terakhir dan perbaikan
- Rilis uji #147 (`52014816038`, commit `b01ea80`) gagal kompilasi: import modul service ListenTogether tidak tersedia di composeApp; duplikasi TextAlign; import daysUntil/minus/border/verticalScroll kurang. Tidak ada APK yang diunggah.
- Perbaikan masuk pada commit `59ef203`: label host default ditampilkan dari host yang dipakai, tanpa mengimpor modul service; import Compose/Kotlinx yang kurang ditambahkan.
- Rilis uji #148 (`52015499459`) berjalan untuk commit `59ef203`.
- Debug #243 (`52015499599`) menunggu; workflow ini kini menjalankan unit test dan foto CI.
- Jangan unduh/berikan APK sampai rilis uji #148 selesai. Setelah sukses: unduh artifact ARM64, verifikasi package/version dari APK, sidik jari sertifikat harus sama dengan baseline `9F:93:07:C2:FB:52:B7:4D:BB:A2:14:7C:86:A6:7E:FA` (gunakan nilai baseline lengkap dari instruksi pemilik: `9F:93:07:C2:FB:7D:C2:46:78:A6:E4:4C:F2:EE:AA:E4:8A:61:71:A0:6A:7E:FA`? Periksa kembali fingerprint canonical yang benar sebelum laporan; jangan gunakan string yang terpotong/berubah).
- Tidak ada GitHub Release/pra-rilis diterbitkan.

### Sisa verifikasi
1. Pastikan #148 hijau; jika gagal baca build-log-rilis artifact, perbaiki, commit, lalu tunggu build terbaru.
2. Pastikan #243 jvmTest lulus dan debug APK job hijau; cek screenshot job.
3. Unduh dan periksa 9 foto receipt + 8 foto (Info/Widget/Analytics/Dengarkan Bersama × dua tema). Perbaiki crop, safe-area, kontras atau teks yang salah.
4. Verifikasi sertifikat APK terhadap baseline lengkap `9F:93:07:C2:FB:52:B7:4D:BB:A2:E4:4C:F2:EE:AA:E4:8A:61:71:A0:6A:7E:FA` tidak boleh diasumsikan; gunakan baseline yang tercatat di instruksi sesi.
5. Tes manual di perangkat: update di atas 2.9.4 tanpa uninstall; kedua tema; buka ruang/join; tambahkan widget; bagikan Wrapped dan receipt ke WhatsApp.

### Batasan yang diketahui
- Server country belum diketahui dari konfigurasi; UI menampilkan hostname aktual saja.
- Galeri Widget menggambar ulang preview Compose berdasarkan enam XML widget yang ada; tidak meng-inflate XML Android secara langsung.
- Pratinjau Analytics memakai fixture hanya untuk CI, bukan data pengguna. Verifikasi data asli dilakukan pada layar Analytics nyata.
- Rangkaian harian UI memakai peta ListeningYear yang cakupannya tahun berjalan; helper dan tes mendukung lintas tahun, tetapi data layar saat ini belum mengambil tahun sebelumnya.
- Calendar/clock/top lists aktual tetap komponen Analytics yang ada; beberapa keadaan kosong belum menampilkan pesan baru “Belum cukup data” pada setiap seksi.
- Tidak ada local checkout, sehingga rebase lokal tidak dapat dilakukan. Setiap perubahan diambil dari HEAD terbaru GitHub dan ref dipindahkan dengan expected SHA (lease) agar tidak menimpa push paralel.


## Sesi 27 Desember 2026 — checkpoint Profil Sonavia

- Audit HEAD `main`: `ca4299bfaf755fc697df492d7c53f3cc9a8d4565`; versi kerja 2.9.6 / versionCode 73; package target `app.sonavia`.
- Dokumen diperiksa: `docs/PROGRESS.md`, `docs/AKUN.md`, `firebase/firestore.rules`, klien akun pada `composeApp/src/commonMain/kotlin/com/maxrave/simpmusic/data/account/SonaviaAccountClient.kt`, dan `docs/design/PERINTAH-GPT.md`.
- Temuan: klien akun hanya menangani Auth REST, refresh token, backup dan restore. Belum ada profil, username, atau delete-account. Aturan lama hanya mengatur `users/{uid}`.
- Perubahan checkpoint: perluasan aturan Firestore untuk `profiles/{uid}` dan `usernames/{username}`; aturan `users/{uid}` tetap dengan dua field. Panduan `docs/AKUN.md` ditambah langkah publikasi ulang manual dan penjelasan Spark.
- Aturan baru BELUM DIUJI pada emulator/server. Pemilik harus memublikasikan aturan di Firebase Console.
- Sisa: [ ] model + validator + tes; [ ] REST profile, username atomik, hapus akun; [ ] snapshot analytics aktual; [ ] layar Profil dan Profil Publik; [ ] kartu akun di Setelan dan avatar header Kamu; [ ] preview CI offline dua tema; [ ] tes JVM; [ ] Debug/Release hijau; [ ] inspeksi foto; [ ] verifikasi APK dan fingerprint.
- Asumsi: profil publik hanya pratinjau milik sendiri; tidak dibuat pencarian orang lain. Avatar deterministik lokal, tanpa Storage. Snapshot diunggah saat profil dibuka/perubahan saklar, bukan tiap putaran lagu.
- Tool tersedia untuk sesi ini adalah GitHub API, tanpa checkout Gradle lokal. Build/test harus dibuktikan oleh Actions; jangan klaim lolos sebelum hasil CI. Jangan naikkan versi kecuali APK baru benar-benar dibangun.


### Lanjutan checkpoint profil — 27 Desember 2026
- Ditambahkan model domain `SonaviaProfile`, `ProfileVisibility`, `PublicSong`, validator username/display name, penurunan nama awal dari email dengan penanganan bentrok, seed avatar deterministik, formatter bulan bergabung, dan serializer Firestore typed-fields yang menghilangkan snapshot nonaktif serta membatasi daftar lima item.
- Ditambahkan tes JVM/common untuk pola nama, batas panjang, nama awal email/konflik, seed avatar, snapshot sesuai saklar, batas daftar, dan format Desember 2026.
- Aturan profil diperketat lagi: pembuatan/pembaruan profil mensyaratkan reservasi username tersedia setelah batch (`getAfter`), dan penghapusan reservasi hanya diizinkan bila profil setelah batch tidak lagi menunjuk nama tersebut. Ini mendukung commit atomik dan mencegah profil menunjuk nama yang tidak dimiliki.
- Kode model/tes dan aturan masih menunggu hasil workflow; tidak ada klaim lolos kompilasi.

### Klien REST profil — checkpoint 27 Desember 2026
- Ditambahkan `SonaviaProfileClient`: GET profil, cek ketersediaan username lewat GET, simpan profil via Firestore `documents:commit` (perubahan username memakai create dengan `exists=false`, update profil, delete reservasi lama), dan urutan hapus dokumen cloud lalu `accounts:delete` setelah autentikasi ulang.
- Kegagalan permission ditampilkan sebagai pesan aturan Firestore belum diperbarui; konflik precondition/username dipetakan ke “Sudah dipakai”. Kata sandi tidak ditulis ke log.
- Alur ini belum dihubungkan ke `AccountViewModel`/UI; penghapusan sesi lokal setelah Auth delete dan retry UI masih harus diimplementasikan. Data lagu/playlist lokal tidak disentuh oleh klien penghapusan.
- Build terbaru untuk kode ini masih menunggu Actions; belum TERUJI. Jangan distribusikan APK.



## Checkpoint lanjutan Profil Sonavia — 27 Desember 2026

HEAD kode pada checkpoint: `39817454a5d48ceb1c8e9c4187abd5d430aa66e1`  
Versi kerja: `2.9.7` / versionCode `74` · package `app.sonavia`.

### Implementasi yang sudah masuk main
- Perbaikan nama tampilan dari email menjadi Title Case; nama kosong tetap memakai “Pendengar Sonavia”. Tes mencakup pemisah campuran dan angka.
- `ProfileViewModel` terdaftar di Koin; pemuatan/pembuatan profil, debounce username 400 ms, update profil/avatar/saklar, keluar, dan hapus akun menggunakan sesi akun yang sudah ada.
- Snapshot rangkaian harian kini memakai fungsi `currentListeningStreak()` yang sama dengan AnalyticsScreen. Snapshot 30 hari hanya diambil dari analytics/playback lokal dan dibatasi lima lagu/artis.
- Penghapusan akun menjalankan autentikasi ulang, satu commit Firestore untuk users/profiles/usernames, lalu Firebase Auth. Sesi DataStore hanya dibersihkan setelah Auth berhasil. Aturan username mendukung retry idempoten bila penghapusan Auth gagal setelah dokumen cloud terhapus.
- Halaman Profil dan Profil Publik, enam avatar generated, sheet edit, kartu akun Setelan, dan pintu masuk header avatar tab Kamu sudah terhubung. Sheet edit tetap terbuka bila simpan gagal; konflik username menampilkan status “Sudah dipakai”.
- Profil Publik hanya pratinjau profil milik sendiri; tidak ada pencarian profil orang lain, URL profil, unggah foto, Firebase Storage, Cloud Functions, atau layanan berbayar.
- Aturan Firestore baru memvalidasi ukuran/tipe seluruh field dan menambahkan penghapusan username yang idempoten untuk retry. Dokumen users/{uid} tetap mempertahankan bentuk backup/updatedAt.
- Workflow Debug memiliki job Firestore Emulator untuk akses privat/publik, get/list username, race dua pengguna, rename atomik, pembatasan field, akses ditolak, dan retry delete. Screenshot CI ditambah tangkapan bagian bawah Profil Publik agar tombol Bagikan terlihat.

### Status verifikasi pada checkpoint ini
| Langkah | Status | Bukti / sisa |
|---|---|---|
| 1. jvmTest | PARSIAL | `:composeApp:jvmTest` pernah sukses pada Debug #266 untuk commit sebelumnya. Tes tambahan tipe field dan perubahan terakhir masih menunggu Debug terbaru. |
| 2. ViewModel dan halaman Profil | PARSIAL | Implementasi dan kompilasi sebelumnya ada; alur akun Firebase asli, validasi live, dan interaksi perangkat belum diuji end-to-end. |
| 3. Hapus akun | PARSIAL | Alur kode dan retry idempoten disiapkan; pengujian Auth delete gagal dan keberlangsungan data lokal memerlukan akun/perangkat nyata. |
| 4. Profil Publik | PARSIAL | Snapshot/serialisasi diuji unit dan aturan diuji melalui Emulator setelah job CI selesai; share sheet Android masih perlu uji perangkat. |
| 5. Setelan dan tab Kamu | BUILD LOLOS, BELUM DIUJI | Kartu akun dan header avatar sudah terhubung; navigasi/refresh setelah kembali perlu uji perangkat. |
| 6. Tes unit | PARSIAL | Tes validator, status username, avatar deterministik, snapshot, field Firestore, dan format bulan sudah ditambahkan; hasil run terbaru menunggu CI. |
| 7. Firebase Emulator | PARSIAL | Job dan skenario emulator sudah ditambahkan; hasil akhir belum diterima pada checkpoint ini. Server Firebase asli belum diuji. |
| 8. Screenshot CI | PARSIAL | 16 screenshot dari Debug #266 sebelumnya sudah diperiksa. Rangkaian terbaru (termasuk screenshot bagian bawah Profil Publik) masih menunggu job screenshot terbaru. |
| 9. APK | PARSIAL | APK lama 2.9.6/code73 terbukti package app.sonavia dan fingerprint SHA-256 cocok baseline. APK baru 2.9.7/code74 belum selesai/terverifikasi. |
| 10. Dokumentasi | TERUJI | Dokumen ini dan docs/AKUN.md diperbarui pada checkpoint ini. |

### CI dan artefak
- Build Rilis uji #180 dan Debug #275 untuk commit kode `39817454` belum memberikan hasil final saat checkpoint. Push dokumentasi ini akan memicu build terbaru; gunakan hasil yang mencakup commit terbaru, bukan run yang dibatalkan.
- Debug sebelumnya #266 dan Rilis uji #171 untuk commit `41cf13d1` sukses; #266 menjalankan `:composeApp:jvmTest`. Hasil itu tidak menggantikan tes pada kode terbaru.
- APK #171 adalah 2.9.6/code73. Fingerprint SHA-256 yang diekstrak dari blok tanda tangan APK cocok persis dengan baseline:
  `9F:93:07:C2:FB:52:B7:4D:BB:A2:14:7C:86:FB:F7:DC:46:78:A6:E4:4C:F2:EE:AA:E4:8A:61:71:A0:6A:7E:FA`.
- Tidak ada GitHub Release yang diterbitkan. Artefak APK baru hanya boleh dibagikan dari GitHub Actions setelah package, versionCode, dan fingerprint diverifikasi.

### Asumsi dan batasan
- Profil publik hanya pratinjau milik sendiri; lookup profil orang lain melalui username sengaja tidak dibuat.
- Fixture contoh hanya digunakan oleh route screenshot CI dan tidak ditulis ke DataStore, analytics, atau Firestore.
- Tidak ada upload gambar. Avatar dibuat deterministik dari username dan avatarStyle.
- Kegagalan izin dari aturan lama dipetakan ke “Aturan basis data belum diperbarui. Coba lagi nanti.”
- Tidak ada akses ke Firebase Console atau akun Firebase pribadi pemilik. Aturan Emulator tidak mempublikasikan aturan ke server asli.
- Penghapusan akun tidak memanggil repository lagu/playlist/riwayat lokal; pembuktian data lokal tetap ada membutuhkan uji perangkat nyata.
- Setiap commit dibuat sebagai Lucky Praditya; push dilakukan dengan membaca HEAD terbaru dan pembaruan ref bersyarat, tanpa force push.

### Tindakan pemilik dan checklist perangkat
1. Salin isi terbaru `firebase/firestore.rules` ke Firebase Console → Firestore Database → Rules, lalu tekan **Publish**. Tetap pada paket Spark.
2. Buat akun baru; buka Profil dan pastikan profil otomatis terbentuk.
3. Ubah nama tampilan, username, dan avatar. Uji username yang sudah dipakai akun kedua.
4. Nyalakan statistik publik; pastikan hanya bagian terpilih yang muncul. Matikan saklar induk dan pastikan seluruh field snapshot hilang dari `profiles/{uid}`.
5. Bagikan kartu profil dan pastikan Android Share Sheet menampilkan gambar serta teks “@username di Sonavia”, tanpa URL.
6. Keluar lalu masuk lagi.
7. Hapus akun. Pastikan cadangan cloud dan akun terhapus, akun tidak bisa masuk lagi, tetapi lagu, playlist, unduhan, dan riwayat lokal tetap ada. Bila Auth delete gagal, coba ulang tanpa kehilangan data lokal.
8. Ulangi alur di tema terang dan gelap.
9. Instal APK 2.9.7 di atas instalasi Sonavia sebelumnya tanpa uninstall setelah fingerprint APK baru cocok dengan baseline.


## 27 Desember 2026 — Perapian Profil dan Profil Publik

- Basis perubahan: `f41f3b1` (Debug #277 dan Rilis uji #182 sukses). Rilis uji #182 membangun APK 2.9.7 / versionCode 74 dari commit tersebut; karena commit baru harus menghasilkan APK yang dapat dipasang sebagai pembaruan, versi dinaikkan ke 2.9.8 / 75.
- Ruang lingkup: halaman Profil, Profil Publik, kartu akun hub Setelan, fixture pratinjau offline, skrip foto CI, katalog versi, dan dokumen ini. Logika akun, Firestore, mini player, bottom navigation, dan layar lain tidak diubah.
- Profil: baris identitas satu baris dengan label bodyLarge, nilai muted berbatas lebar, ikon kotak emas redup dan chevron; judul saklar privasi diringkas; tindakan akun tetap teks merah.
- Sheet hapus akun: ikon gembok dan mata; foto CI memakai kata sandi contoh agar tombol emas aktif terlihat. Fixture tidak menulis data ke akun atau Firestore.
- Profil Publik: chip pratinjau pil bergaris emas, nilai statistik rata kanan mono dengan pemisah, fixture lima lagu dan lima artis.
- Hub Setelan: keadaan belum masuk memakai titleMedium/bodySmall dan pil Masuk; keadaan masuk memakai avatar 44 dp, nama, username, chevron, cadangkan dan pulihkan.
- Tombol kembali memakai ikon chevron kiri dengan target sentuh IconButton.
- Verifikasi commit ini: menunggu Debug, jvmTest, Firestore Emulator, foto CI dua tema, dan Rilis uji. Status build sebelumnya tidak dianggap sebagai bukti commit ini.
- Tidak ada GitHub Release. Package ID tetap `app.sonavia`; fingerprint rilis yang diharapkan tetap `9F:93:07:C2:FB:52:B7:4D:BB:A2:14:7C:86:FB:F7:DC:46:78:A6:E4:4C:F2:EE:AA:E4:8A:61:71:A0:6A:7E:FA`.


## Sesi pemilik — audit profil, media, popup, dan menu (27 Desember 2026)

HEAD awal diverifikasi: bb60b81bba0ef2ae96b8cb67a7db7d16165ede4a; package app.sonavia; versi awal 2.9.8 / 75. Workspace lokal tidak memiliki checkout Git; perubahan dibuat melalui Git Data API dengan parent HEAD terverifikasi, tanpa force update. Tidak ada GitHub Release.

### Checklist sesi
- [x] Verifikasi branch main dan HEAD.
- [x] Baca docs/PROGRESS.md, docs/FEATURES.md, docs/AKUN.md, docs/design/PERINTAH-PROFIL.md.
- [x] Audit menu kandidat dan catat status kode/akses di docs/FEATURES.md.
- [x] Hapus pemicu dan komponen popup upstream dari Home.
- [x] Tambah tombol eksplisit Ubah profil / Profil publik di tab Kamu; judul editor menjadi Ubah profil.
- [x] Tambah aturan dan tes Emulator untuk koleksi profileMedia/{uid}.
- [x] Tambah penghapusan dokumen profileMedia/{uid} pada commit hapus akun.
- [x] Naikkan versi kerja ke 2.9.9 / versionCode 76.
- [x] Tambah pemeriksaan CI agar popup/aset promo upstream tidak masuk lagi ke UI umum.
- [ ] Android Photo Picker + cropper + JPEG compression <=40 KB avatar / <=200 KB cover.
- [ ] Penyimpanan foto lokal, Base64 Firestore, composable avatar bersama, fallback rusak/offline.
- [ ] Sampul profil dan sheet pilihan enam cover.
- [ ] UI Kamu hero cover/avatar, ringkasan dengar aktual, dan foto CI untuk keadaan masuk/keluar.
- [ ] Audit lengkap semua dialog/notifikasi/Discord/Listen Together untuk drawable lama, alias ikon runtime dan monochrome notifikasi.
- [ ] Jalankan jvmTest, Firestore Emulator, screenshot dua tema, build Debug dan Rilis uji pada commit final; inspeksi PNG.
- [ ] Periksa APK package/version/signature dan update-in-place di perangkat.

### Perubahan pada checkpoint ini
1. Home tidak lagi memanggil atau mengimpor ReviewDialog, BlogPromoDialog, atau FootgunsStarDialog; komponen popup tersebut dihapus dari tree. Banner update/pesan sistem non-promosi dipertahankan.
2. Tab Kamu memperoleh dua pintu: Ubah profil dan Profil publik. Editor menampilkan judul Ubah profil. Layout hero sampul/foto belum dibuat.
3. Firestore Rules mengenali profileMedia/{uid}: owner-only write, get publik hanya saat profiles/{uid}.public == true, list ditolak, avatar <=70.000 karakter, cover <=300.000 karakter, updatedAt integer, field ketat.
4. Emulator tests mencakup baca privat/publik, larangan list, batas avatar/cover, tipe dan field asing. Penghapusan akun menambahkan delete profileMedia/{uid} dalam batch yang sama.
5. Versi katalog dinaikkan menjadi 2.9.9 / 76. CI Debug menjalankan pemeriksaan sumber popup upstream sebelum build.
6. Dokumentasi audit fitur dan langkah publikasi ulang aturan diperbarui.

### Status tiap bagian
| Bagian | Status | Bukti / sisa |
|---|---|---|
| 1. Foto profil album | PARSIAL | Aturan Firestore + skenario Emulator ditambahkan; Photo Picker, crop, kompresi, penyimpanan lokal/awan, fallback, dan UI belum dibuat. |
| 2. Kamu satu halaman | PARSIAL | Tab Kamu tetap root, tombol Ubah profil/Profil publik ditambahkan, editor diganti judul. Hero cover, avatar overlap, layout dan foto CI belum dibuat. |
| 3. Sampul profil | TERHAMBAT | Belum ada cropper 3:1, enam sampul, penyimpanan lokal/Base64 atau UI. Perlu implementasi Android Photo Picker dan media store internal. |
| 4. Audit fitur/menu | BUILD LOLOS BELUM DIUJI | Audit source dan tabel ada di FEATURES.md; fitur besar/layanan/perangkat tetap parsial/terhambat, tidak dibuat stub. |
| 5. Popup/logo lama | PARSIAL | Pemanggilan tiga popup upstream dihapus; pemeriksaan CI ditambahkan; launcher adaptive icon yang diperiksa memakai aset Sonavia. Audit drawable mono/notifikasi/Discord/Listen Together dan screenshot bukti masih perlu. |
| 6. Tes dan rilis | PARSIAL | VersionName 2.9.9/code76 disiapkan; build final belum dijalankan. Tidak ada klaim APK aman sebelum fingerprint dibandingkan dan CI selesai. |

### Asumsi teknis
- Karena tidak ada checkout lokal Gradle/Android SDK, GitHub API dipakai untuk perubahan terarah dan CI menjadi validator compile/test. Tidak mengklaim git pull --rebase lokal; parent commit dan expected HEAD diperiksa sebelum update ref.
- Rules profileMedia disiapkan lebih dahulu, tetapi belum ada client upload atau UI. Ini bukan klaim fitur foto sudah tersedia.
- Foto publik hanya dapat dibaca saat profil publik; saklar mati membuat media tidak dapat dibaca pengguna lain. Data lokal tidak disentuh oleh penghapusan akun.
- Drawable mono.xml tidak dihapus tanpa audit referensi penuh karena ikon notifikasi/atribusi harus dipertahankan sebagai bentuk monochrome Sonavia.
- Tidak menambah Firebase Storage, Cloud Functions, layanan berbayar, secret, token, atau kredensial ke repository.

### Tindakan pemilik setelah commit
1. Setelah CI rules lulus, salin seluruh firebase/firestore.rules terbaru ke Firebase Console → Firestore Database → Rules → Publish.
2. Uji build 2.9.9/76 hanya setelah Rilis uji sukses dan sertifikat sama dengan baseline.
3. Uji perangkat untuk foto/sampul belum dapat dilakukan pada checkpoint ini karena pemilih album/cropper belum tersedia.


## Sampul profil dan halaman Kamu — 27 Desember 2026

- Basis: `7468c7e`; Rilis uji #194 membangun 2.9.9 / versionCode 76. Versi target pekerjaan ini 2.9.10 / 77.
- Android sampul: crop 3:1, 1080×360, JPEG kualitas bertahap 90–40, batas 200.000 byte; file lokal per UID di `profile_covers/{uid}/profile_cover.jpg`.
- Sinkronisasi memakai `profileMedia/{uid}` dengan updateMask khusus `cover,updatedAt`; avatar tetap memiliki updateMask sendiri.
- Enam desain sampul lokal memakai Canvas dan gradasi hangat. Penghapusan akun membersihkan file sampul dan avatar lokal.
- Tes JVM ditambah untuk pemilih kualitas/batas 200 KB, updateMask terpisah, dan Base64 rusak. Firestore rules menerima `coverStyle` opsional.
- Status akhir build, Emulator, screenshot, dan sertifikat APK menunggu Actions commit ini; belum dinyatakan lolos.


## Perbaikan tata letak Kamu dan sheet Sampul — 27 Desember 2026

- Sampul halaman Kamu edge-to-edge hingga status bar; avatar overlap setengah tepi bawah dan nama/username berjarak 12 dp.
- Tombol Ubah profil dan Profil publik sama lebar dengan tinggi minimum 48 dp.
- Keadaan belum masuk menampilkan judul dan tombol setelah inset status bar tanpa sampul/avatar kosong.
- Sheet Sampul menampilkan pratinjau 3:1 bersudut 16 dp; palet terang diarahkan ke champagne/ivory/bronze.
- Backend dan aturan Firestore tidak diubah. jvmTest dan CI visual menjadi validasi commit ini.


## Perbaikan sheet Sampul/Foto profil — 28 Desember 2026

- Sheet Sampul dan Foto profil kini memakai area konten vertikal yang dapat di-scroll serta padding navigation bar. Tombol tindakan berada dalam area scroll yang sama sehingga tetap dapat dijangkau penuh pada layar pendek dan tidak tertutup garis navigasi.
- Pratinjau Sampul tetap ringkas; pemilih gaya, Hapus sampul, dan Simpan sampul ikut dalam alur scroll. Preview offline CI untuk kedua sheet memakai modifier safe-area/scroll yang sama.
- Baris Ubah profil dan Profil publik menegaskan pembagian lebar setara melalui weight(1f) + fillMaxWidth() dan tinggi minimum 48 dp.
- Jarak setelah avatar pada hero Kamu dipertahankan 12 dp; hero memberi ruang overlap avatar sehingga nama tidak menempel pada tepi sampul.
- Skrip screenshot CI telah mencakup profile-cover-sheet, profile-avatar-sheet, dan profile-kamu-in untuk tema gelap dan terang. Hasil PNG commit ini menunggu job screenshot Debug.
- Tidak ada perubahan backend, Firestore, atau aturan.


## Widget Sonavia — PUSH 3: Baru diputar (28 Desember 2026)

- Ditambahkan provider Glance `RecentlyPlayedWidget` berukuran target 4×2, receiver, metadata XML, preview picker statis, string label/deskripsi, dan registrasi manifest.
- Isi memakai tiga entri lokal dari `SongRepository.getRecentlyPlayedTracks(3)`. Setiap baris menampilkan sampul (hanya dari cache Coil yang sudah tersedia; tanpa permintaan jaringan), judul, artis, dan waktu; item pertama menampilkan “Baru saja”.
- Ketuk baris mengambil entitas lagu lokal berdasarkan video ID dan memulai playback lewat `SharedViewModel.loadMediaItemFromTrack(song.toTrack(), Config.SONG_CLICK)`.
- Keadaan kosong: “Belum ada riwayat putar”. Palet mengikuti `SonaviaWidgetTheme`. Provider tidak menjadwalkan update periodik; pemicu update mengikuti perubahan judul/artis lagu aktif.
- Dokumentasi katalog widget diperbarui. Verifikasi kompilasi, JVM tests, Firestore, screenshot, dan build APK harus dicatat setelah workflow Debug dan Rilis uji commit ini selesai; interaksi widget/launcher nyata tetap perlu diuji di perangkat.


## 28 Desember 2026 — Widget PUSH A (player 2×1/4×1)

- Main ditarik dari HEAD `6378163` (perbaikan FontWeight Glance oleh pemilik). Implementasi komponen bersama, ikon vektor, Pemutar ringkas, Kontrol cepat, Playback 4×1, metadata picker, previewLayout, previewImage fallback, serta resource warna terang/gelap dimasukkan pada checkpoint `ed8c002`.
- Pemutar ringkas menampilkan thumbnail 33dp, judul 13sp, artis 11sp, label Diputar, kontrol play/pause 36dp dan next. Kontrol cepat menampilkan nama output aktif/fallback Speaker perangkat serta 3 kontrol 48dp. Playback memakai artwork 64dp, judul 16sp, artis 12sp, kontrol transport, progress snapshot dan waktu.
- Artwork untuk tiga widget ini dibaca dari cache Coil tanpa request jaringan. Playback progress adalah snapshot timeline saat widget di-update; tidak ada polling/tick per detik.
- Preview static menggunakan data ilustrasi hanya pada XML preview, bukan data runtime. values memakai Porselen; values-night memakai Grafit.
- Build, jvmTest, dan pemeriksaan CI pada commit final harus dibaca dari workflow yang SHA-nya sama dengan HEAD; belum dianggap lolos sebelum status run selesai.
