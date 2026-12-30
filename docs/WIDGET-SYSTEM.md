<div align="center"><picture><source media="(max-width: 600px)" srcset="../assets/docs/widget-mobile.svg"><img src="../assets/docs/widget-desktop.svg" width="100%" alt="Widget"></picture></div>

<div align="center"><img src="../assets/line.svg" width="100%" alt=""></div>

<!-- CARDS -->
<div align="center">
<img src="../assets/docs/widget/01.svg" width="100%" alt="Sonavia Android Widget System">
<img src="../assets/docs/widget/02.svg" width="100%" alt="Existing widget providers">
<img src="../assets/docs/widget/03.svg" width="100%" alt="Target catalog">
<img src="../assets/docs/widget/04.svg" width="100%" alt="Design rules">
<img src="../assets/docs/widget/05.svg" width="100%" alt="Preview requirements">
<img src="../assets/docs/widget/06.svg" width="100%" alt="Acceptance checklist">
</div>

<!-- SUMBER (teks asli; dipakai skrip scripts/docs/render_docs.py untuk membuat ulang kartu) -->
<details>
<summary>Teks biasa</summary>

# Sonavia Android Widget System

Status: **Parsial** — provider Turntable Wide, Cover, Compact, Playlists, dan Listening Insights ada di source; ukuran lain serta uji launcher masih tertunda.  
Reference research: Android App Widgets documentation, Auvalys, Musicolet, Oto Music, Spotify and Apple Music. References are used for feature patterns only; Sonavia must use its own brand and artwork.

## Existing widget providers

- Turntable — now playing, adaptive layout includes wide 4:1 and square 2x2 compositions.
- Turntable Compact — dedicated 2x1 picker provider with compact title/artist and play/pause/next controls (added 26 Dec 2026; build verification pending on the full latest tree).
- Playlists — now-playing header plus recent playlist/album artwork.
- Listening Insights — listening statistics.

Existing code is not proof that every launcher exposes every useful size or that preview metadata works on all Android versions. Test on actual launchers and Android versions.

## Target catalog

| Widget | Minimum useful size | Primary content |
|---|---:|---|
| Turntable Wide | 4x1 | Artwork, title, artist, previous/play/next, favorite, progress |
| Turntable Cover | 2x2 | Large cover, title/artist overlay, favorite and transport controls |
| Turntable Compact | 2x1 | Compact title/artist and play/pause/next |
| Playlist Shelf | 4x2 | Current track and recent playlists/albums |
| Playlist Grid | 2x2 | Favorite playlists as cover tiles |
| Listening Insights | 2x2 / 4x2 | Weekly minutes, top track, streak (only with enough data) |
| Lyrics | 4x2 | Current synced line and next line; no network fetch in widget update |
| Favorites | 2x2 / 4x2 | Favorite tracks with quick play |
| Recently Played | 4x2 | Recent tracks and artwork |
| Quick Controls | 2x1 / 4x1 | Shuffle, repeat, previous, play/pause, next |
| Listening Calendar | 4x2 | Month heatmap from local statistics |

## Design rules

- Preserve the existing 2x2 Turntable cover composition; do not replace it with a generic player tile.
- Use rounded outer corners and a subtle 1dp stroke. Keep the stroke inside the widget bounds and never cover artwork or touch targets.
- The wide progress indicator must represent real playback position and duration. It must not be a fake looping animation.
- Prefer event-driven widget updates. Do not refresh every second solely to animate a progress line; profile launcher cost and use a bounded cadence only if the platform and battery impact justify it.
- Artwork decode sizes must be capped for widget dimensions and use shared image cache keys.
- Provide content descriptions and sufficiently large touch targets.
- Widget actions must remain functional from a cold app start where applicable.

## Preview requirements

Each provider must define a truthful static preview layout, not reuse another widget's preview:
- `android:previewLayout` for Android versions that use layout previews.
- `android:previewImage` only where needed for legacy launcher behavior.
- Android 12+ `previewLayout` / `previewImage` behavior verified against current AppWidget docs.
- Android 15 generated previews only when implemented through the documented API and supported by the app.
- Provide meaningful preview artwork and labels; do not display live/private user listening data in a static preview.
- Preview must match supported widget sizes and not imply controls or data unavailable in that size.

## Acceptance checklist

- All widget providers appear in the system widget picker with correct Sonavia names and descriptions.
- 2x2 Turntable is selectable as a distinct useful size and retains its artwork-led layout.
- 2x1 Turntable Compact appears as a separate provider and its controls work from a cold start.
- Wide Turntable shows a real progress snapshot and updates when track/position state changes without excessive refresh.
- Each widget has its own correct preview on supported Android versions.
- Resize behavior is tested on at least two launcher implementations, including the user's Vivo launcher when available.
- Cold-start actions, playback state, artwork loading, and empty-library states are tested.
- Memory, battery, and update frequency are profiled before adding more widget providers.


### Widget Favorit
- Provider `Sonavia Favorit` membaca `SongRepository.getLikedSongs()` dari pustaka lokal.
- Menampilkan dua baris pada tinggi widget ringkas atau hingga empat baris pada ukuran lebih tinggi. Menekan lagu memulai playback melalui player aplikasi.
- Preview picker terpisah; tidak menggunakan lagu contoh sebagai data runtime.
- Perlu diuji pada launcher dan ukuran sel nyata; CI belum memverifikasi interaksi RemoteViews.


### Recently Played — 4×2

- Provider `Sonavia Baru diputar` menampilkan tiga event pemutaran terakhir dari `SongRepository.getRecentlyPlayedTracks(3)`: sampul, judul, artis, dan waktu. Baris pertama diberi label “Baru saja”; keadaan kosong menampilkan “Belum ada riwayat putar”.
- Mengetuk baris mengambil `SongEntity` lokal berdasarkan `videoId`, mengubahnya menjadi `Track`, lalu menyerahkannya ke player melalui `SharedViewModel.loadMediaItemFromTrack`.
- Sampul hanya dibaca dari memory/disk cache Coil yang sudah ada. Kebijakan network dinonaktifkan untuk widget ini; bila cache belum berisi gambar, tile memakai placeholder lokal dan tidak mengunduh gambar.
- Provider memakai `SonaviaWidgetTheme`, target picker 4×2, preview statis privat, dan `updatePeriodMillis=0`.
- Update dipicu saat judul/artis lagu yang sedang diputar berubah. Tidak ada timer atau polling per detik. Uji ukuran, cold-start playback, cache sampul, dan launcher fisik tetap diperlukan.


### B2a — penyempurnaan tiga widget baru

- **Lirik 4×2:** hanya header LIRIK / SINKRON, tiga baris lirik di area tengah, batang aksen vertikal pada baris aktif, dan progres baca-saja yang mengisi ruang tersedia hingga blok waktu. Judul lagu dan artis tidak ditampilkan.
- **Kontrol cepat 2×1:** header Kontrol cepat dan nama route audio aktif (fallback Speaker perangkat), dengan tombol putar/jeda, berikutnya, dan pemilih keluaran audio sistem. Setiap target tombol berukuran 48×48 dp. Provider Pemutar Ringkas lama tetap terpisah dan tidak diubah.
- **Baru diputar 4×2:** waktu relatif hari ini (<2 menit Baru saja; berikutnya N mnt lalu; setelahnya HH:mm), baris yang tersedia ditata dari atas, dan petunjuk mengisi riwayat hanya muncul bila kurang dari tiga lagu. Keadaan kosong tetap Belum ada riwayat putar.
- Font sistem tetap digunakan. Enam provider widget lama tidak diubah.


### PUSH A — komponen bersama dan player 2×1 / 4×1

- Komponen reusable berada di `SonaviaWidgetComponents.kt`: kartu surface bergaris 1dp bersudut 24dp, header ikon vektor, kontrol putar/jeda 36dp dalam target sentuh 48dp, pemilih keluaran audio elevated 34dp, serta progres baca-saja 3dp dengan waktu di bawahnya.
- Pemutar ringkas 2×1 memakai sampul 33dp, judul/artis, indikator “Diputar”, tombol putar/jeda dan berikutnya. Kontrol cepat 2×1 menampilkan route audio aktif dengan fallback “Speaker perangkat”, dan tiga kontrol dengan target 48dp.
- Playback 4×1 memakai sampul 64dp, teks 16/12sp, kontrol sebelumnya/putar/berikutnya, serta progres dari snapshot timeline aktual. Widget tidak menjadwalkan tick per detik dan request artwork menonaktifkan akses jaringan.
- Preview 2×1 dan 4×1 memiliki layout masing-masing serta previewImage fallback untuk launcher lama; warna preview menggunakan resource terang dan values-night gelap.
- Validasi CI dan uji launcher fisik dicatat terpisah dari implementasi; preview XML tidak dianggap bukti visual launcher.

</details>
<!-- /SUMBER -->
