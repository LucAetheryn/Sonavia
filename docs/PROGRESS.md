# Sonavia — Engineering Progress

Tanggal audit: 26 Desember 2026  
Repository: `LucAetheryn/Sonavia` · branch `main`  
Baseline rilis: `2.9.3` · versionCode `70`  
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
| G. Stabilitas & rilis | BUILD MENUNGGU | Package ID tetap `app.sonavia`. Version dibump ke `2.9.4` / code `71` pada commit dokumentasi ini. Workflow release memvalidasi keystore pemilik, tetapi sertifikat belum dibandingkan dengan APK lama/instalasi perangkat. Uji update tanpa uninstall belum dilakukan. Profil baterai/memori dan uji crash/ANR menyeluruh belum dilakukan. |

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
