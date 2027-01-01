<div align="center"><picture><source media="(max-width: 600px)" srcset="../assets/docs/wrapped-mobile.svg"><img src="../assets/docs/wrapped-desktop.svg" width="100%" alt="Wrapped"></picture></div>

<div align="center"><img src="../assets/line.svg" width="100%" alt=""></div>

<!-- CARDS -->
<div align="center">
<img src="../assets/docs/wrapped/01.svg" width="100%" alt="Sonavia Wrapped — Product &amp; Data Specification">
<img src="../assets/docs/wrapped/02.svg" width="100%" alt="Audit implementasi source (1 Januari 2027)">
<img src="../assets/docs/wrapped/03.svg" width="100%" alt="Product goal">
<img src="../assets/docs/wrapped/04.svg" width="100%" alt="Experience surfaces">
<img src="../assets/docs/wrapped/05.svg" width="100%" alt="Story cards">
<img src="../assets/docs/wrapped/06.svg" width="100%" alt="Event model (local database)">
<img src="../assets/docs/wrapped/07.svg" width="100%" alt="Counting rules (initial proposal)">
<img src="../assets/docs/wrapped/08.svg" width="100%" alt="Reliability and privacy">
<img src="../assets/docs/wrapped/09.svg" width="100%" alt="Performance and accessibility">
<img src="../assets/docs/wrapped/10.svg" width="100%" alt="Implementation sequence">
<img src="../assets/docs/wrapped/11.svg" width="100%" alt="Acceptance criteria">
</div>

<!-- SUMBER (teks asli; dipakai skrip scripts/docs/render_docs.py untuk membuat ulang kartu) -->
<details>
<summary>Teks biasa</summary>

# Sonavia Wrapped — Product & Data Specification

Status: **Parsial** — reel 12 kartu beranimasi, banner Beranda, share-image, event analytics, dan kontrol tracking lokal ada; model event dan statistik belum memenuhi seluruh acceptance criteria.  
Owner: Sonavia  
Product principle: local-first, private, explainable listening history.


## Audit implementasi source (1 Januari 2027)

- `WrappedViewModel` dan `WrappedScreen` membentuk reel 12 kartu mengikuti desain Figma: opening, menit, lagu pertama, lagu teratas, 5 lagu teratas, album, artis, jam, hari terbesar, dekade, tipe pendengar, dan ringkasan. Semua kartu beranimasi dan digambar di kanvas 1080 x 1920 dengan koordinat dari desain.
- Rangkuman dihitung sejak awal Sonavia dipakai (bukan menunggu satu tahun penuh). Ambang minimum 1 hari aktif; Statistik selera tetap memakai 30 hari.
- Beranda menampilkan banner Wrapped setiap Desember. Setiap kartu bisa disimpan dan dibagikan sebagai gambar dari tombol Share.
- Lembar struk sudah dihapus; diganti kartu Wrapped di atas.
- Event analytics dan `PlaybackEventEntity` ada; `SettingScreen` menyediakan toggle tracking lokal dan tindakan clear listening history.
- Belum: font Syne (sementara memakai font tebal bawaan), pengecualian track/playlist, ekspor riwayat, year-over-year. Pencatatan lokal saat transisi masih memakai posisi playhead dan ambang persentase, bukan durasi audible akumulatif. Data historis sebelum tracking aktif tidak boleh dibuat ulang.
- Status uji: build CI berhasil; belum dibuktikan di banyak perangkat nyata.

## Product goal

Create an annual listening story and an always-available all-time listening dashboard. The experience should feel celebratory and shareable without requiring an account, uploading listening history, or inventing statistics that were never recorded.

Reference patterns researched:
- Spotify Wrapped 2026 methodology: track eligibility threshold, separate totals from taste rankings, offline plays, privacy/exclusion handling, transparent cut-off. https://newsroom.spotify.com/2026-12-02/wrapped-explained-listening-receipts/
- Apple Music Replay 2026: monthly/yearly insights, highlight reel, shareable cards/video, and all-time listening dashboard. https://www.apple.com/newsroom/2026/11/apple-music-replay-launches-redesigned-highlight-reel-and-all-time-view/
- Apple Support Replay methodology: play counts and listening duration across songs, artists, albums, playlists and genres. https://support.apple.com/en-ie/109356
- Auvalys: recap/streak and offline-first, local music-oriented product patterns. https://auvalys.id/

These are product references only. Do not copy their UI, copy, assets, scoring implementation, or trademarks.

## Experience surfaces

1. **Wrapped home** — current year card, data-coverage indicator, and previous years.
2. **Story reel** — full-screen, accessible cards with reduced-motion alternative.
3. **Listening dashboard** — monthly/yearly/all-time statistics with sortable lists.
4. **Share Studio** — export selected cards as image; never include private listening unless the user explicitly chooses it.
5. **Year Playlist** — create a local playlist from eligible top tracks; do not silently create a cloud playlist.
6. **Data & Privacy** — explain collection, pause tracking, exclude current session/track, delete/export history.

## Story cards

- Your Year in Sound: total listening duration.
- Top Tracks: play count and listened duration.
- Top Artists: weighted track plays; document primary/featured artist weighting.
- Top Albums: coverage score and play distribution; exclude singles/EPs from album stories unless clearly labeled.
- Your Genres: weighted by eligible listening time or plays, with source/coverage disclosure.
- Listening Calendar: most active day/month and consistency.
- Discovery: first-time tracks/artists during the selected period.
- Listening Streak: days with at least a configured threshold of real listening.
- Milestones: first play, most replayed track, longest session (only if measured reliably).
- Your Music Personality: transparent, deterministic labels derived from actual statistics; never use opaque AI inference as fact.
- All-Time: total listening duration, top tracks/artists/albums, earliest recorded listen, and history coverage.

Every story is optional and only shown when its minimum data threshold is met. Empty or insufficient data should show a clear explanation, not fabricated values.

## Event model (local database)

Suggested append-only table `listening_event`:
- `id`: stable UUID
- `track_id`: stable local/catalog identifier; nullable only for unknown media
- `track_title_snapshot`, `artist_snapshot`, `album_snapshot`: metadata snapshots to preserve history after edits
- `played_at_epoch_ms`: UTC timestamp
- `source`: local / stream / download / cast / other
- `session_id`: groups events from one continuous playback session
- `position_start_ms`, `position_end_ms`, `audible_duration_ms`
- `completion_reason`: ended / skipped / stopped / interrupted / unknown
- `is_private`: private session exclusion flag
- `excluded_from_taste`: user exclusion flag
- `schema_version`: migration support

Do not store raw audio, microphone recordings, contact data, or precise location in analytics events.

## Counting rules (initial proposal)

- A track qualifies as a play after at least 30 seconds of audible playback; for tracks shorter than 30 seconds, require at least 50% of duration. This is Sonavia's own rule, inspired by public streaming methodology, not a claim of equivalence with Spotify.
- Count each qualifying playback session once. Prevent duplicate events after process death/retry using a stable event/session ID.
- Listening duration is actual elapsed audible playback, capped by valid track duration and excluding paused/buffering time.
- Offline listening counts and is reconciled locally; no network required.
- Private sessions may count toward total listening time only if the user chooses, but must not affect taste rankings by default.
- User-excluded tracks/playlists must not affect taste-based stories.
- Multi-artist weighting must be deterministic and documented (primary artist receives full or majority weight; featured artists receive smaller shares).
- Album score should require meaningful catalog coverage and should clearly distinguish albums from singles/EPs.
- Year range defaults to Jan 1 00:00 through Dec 31 23:59:59 in the user's selected device timezone at event time. Store UTC and timezone offset to avoid DST/timezone ambiguity.
- Wrapped can be generated at any time. If the year is incomplete, label it **Year to date**. Never pretend the calendar year is complete.
- Historical statistics begin only when reliable event tracking is introduced. Never infer plays from a current playlist, cache, download count, or server play count.

## Reliability and privacy

- Tracking is local-first and works offline.
- Provide pause/resume tracking, private session, per-track/playlist exclusion, export, and delete controls.
- Use database transactions and idempotent writes.
- Aggregate on demand or through bounded background work; do not continuously recompute on every progress tick.
- Do not record every second. Persist session start/stop checkpoints and periodic coarse checkpoints only when needed to recover safely.
- Retention policy must be visible; no hidden upload or telemetry.
- If cloud sync is added later, it must be opt-in, encrypted in transit, and explain exactly which data leaves the device.

## Performance and accessibility

- Paginate long histories and top lists.
- Index `played_at_epoch_ms`, `track_id`, and `session_id`.
- Precompute yearly/monthly aggregates only when profiling shows a need.
- Generate share cards at export resolution, not at playback time.
- Support TalkBack labels, large text, contrast, and reduced motion.
- Keep story transitions lightweight; avoid video rendering unless user explicitly exports a reel.

## Implementation sequence

1. Audit existing analytics events and database schema; reuse existing reliable play events before adding a parallel event system.
2. Add versioned event schema and migrations; unit-test deduplication, pause/resume, short tracks, offline playback, timezone boundaries, private mode, and exclusions.
3. Build deterministic aggregation queries and fixture-based tests.
4. Build All-Time and monthly dashboard.
5. Build annual story cards and Year Playlist.
6. Build share-image export and privacy controls.
7. Validate with real device playback across process death, service restart, and offline scenarios.

## Acceptance criteria

- No fabricated history; every stat traces to local event data.
- A qualifying play is counted exactly once across service/process restarts.
- Paused and buffering time are not counted as audible listening.
- Private/excluded sessions do not influence taste rankings.
- All-time and annual totals reconcile with raw events.
- Offline events appear without internet.
- User can pause tracking, export, and delete history.
- Unit tests cover counting boundaries and calendar boundaries.
- No measurable playback jank or excessive battery use from analytics.
- UI labels data coverage and the first date from which history is available.

</details>
<!-- /SUMBER -->
