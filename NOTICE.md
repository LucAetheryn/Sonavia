# NOTICE

Sonavia dibangun di atas karya open-source. File ini mencatat asal kode, lisensi, dan perubahan agar kewajiban GPL-3.0 terpenuhi.

## Basis kode

| Komponen | Sumber | Commit | Lisensi |
|---|---|---|---|
| SimpMusic | https://github.com/maxrave-dev/SimpMusic (branch `dev`) | `a48c68812aa1e4a998a88031e46382da52bf417a` | GPL-3.0 |
| core (submodule SimpMusic) | https://github.com/maxrave-dev/core | `1670c8cc14910f9d168d28f6d5551eed84868e62` | Lihat repo asal |

Hak cipta atas kode asli tetap milik para penulisnya (maxrave-dev dan kontributor SimpMusic). Header hak cipta di file sumber dipertahankan.

## Cara kode dimasukkan

- Kode diambil dengan `git clone --depth 1` (tanpa riwayat commit). Riwayat lengkap ada di repo asal pada commit di atas.
- Submodule `core` dimasukkan sebagai berkas biasa pada commit yang ditunjuk SimpMusic, supaya proyek bisa dibaca dan dibangun tanpa inisialisasi submodule. Entri `.gitmodules` dihapus.
- Berkas asli README, CONTRIBUTING, dan CODE_OF_CONDUCT SimpMusic disimpan di `docs/upstream/`.

## Yang tidak ikut disalin

- `.github/` (alur kerja CI milik SimpMusic, bergantung pada rahasia dan pengaturan mereka).
- `.claude/`, `CLAUDE.md`, `skills-lock.json` (konfigurasi alat pengembangan milik maintainer SimpMusic).

## Lisensi

Sonavia dirilis di bawah GNU General Public License v3.0. Teks lengkap ada di `LICENSE` (dari SimpMusic). Bila Sonavia dibagikan ke pihak lain, kode sumber lengkap beserta perubahannya wajib tersedia di bawah lisensi yang sama.

## Merek dan afiliasi

Nama dan logo SimpMusic tidak dipakai di Sonavia. Sonavia tidak berafiliasi dengan, tidak didukung oleh, dan tidak diresmikan oleh YouTube, Google, Spotify, Tidal, Qobuz, atau SimpMusic. Semua merek dagang milik pemiliknya masing-masing. Penggunaan layanan pihak ketiga tunduk pada ketentuan layanan mereka.

## Status

Tahap Fase 0: kode basis sudah dimasukkan, belum di-rebrand dan belum dibangun atau diuji di repo ini.
