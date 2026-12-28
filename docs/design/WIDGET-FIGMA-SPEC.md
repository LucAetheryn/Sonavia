# Spesifikasi widget Sonavia (dari katalog Figma)

Sumber: Figma `Gi5njy71FiPQgZcrXCGd3t`, frame "SONAVIA / Widget catalog". Ukuran diukur dari render katalog (1 dp = 1 px pada 1x). Angka dibulatkan; selisih 1-2 dp dapat diterima. Palet widget HANYA untuk widget (UI aplikasi tetap champagne gold). Font: font sistem (batas Glance). Teks contoh, sampul foto, dan nama perangkat "Pixel Buds" di Figma hanya ilustrasi; data nyata dari aplikasi.

## Token (SonaviaWidgetTheme)
| | Gelap "Grafit" | Terang "Porselen" |
|---|---|---|
| canvas | #0B1216 | #EDF0F2 |
| surface | #121C22 | #FFFFFF |
| elevated | #182830 | #F3F5F6 |
| border | #223038 | #D9E0E4 |
| primer | #E8EEF1 | #162229 |
| sekunder | #8FA0AA | #50636D |
| aksen oranye | #FF6A45 | #E4502A |
Teks pada tombol oranye penuh memakai warna canvas (gelap: #0B1216; terang: putih/#FFFFFF).

## Aturan umum
- Setiap widget = SATU kartu: latar surface, garis tepi 1dp (border), sudut 24dp, di atas canvas/wallpaper. Tidak ada latar hitam pekat atau sudut siku.
- Padding kartu 14-16dp. Jarak antar elemen 8/12/16dp. Sampul/thumbnail sudut 8-10dp.
- Ikon header kecil (14-16dp, oranye): bar sinyal (Lirik, Baru diputar, Wawasan, pill Album), hati penuh (Favorit), daftar (Koleksi playlist). Vektor, bukan bitmap.
- Judul header 15sp semibold primer. Teks isi 13-14sp. Teks sekunder 11-12sp warna sekunder. Label kecil kapital (SINKRON, HARI INI, 3 PLAYLIST) 10sp bold, jarak huruf lebar, sekunder.
- Tombol putar/jeda = LINGKARAN oranye penuh (34-36dp), glyph jeda/putar warna canvas. Tombol berikutnya/sebelumnya = glyph primer tanpa lingkaran. Tombol keluaran audio = lingkaran elevated 34dp berisi ikon headphone/keluaran primer. Area sentuh minimal 48dp.
- Bilah progres: tinggi 4dp, ujung membulat, trek = warna border/elevated gelap, isi = oranye. Waktu elapsed (kiri) dan total (kanan) 10sp sekunder berada DI BAWAH bilah.

## 2x1 (180 x 88dp)
**Pemutar ringkas (Compact Player):** baris atas: thumbnail 34dp sudut 8dp, kanan thumbnail: judul 14sp semibold (1 baris, ellipsis) di atas artis 12sp sekunder. Baris bawah: kiri ikon bar sinyal oranye + "Diputar" (12sp sekunder); kanan: lingkaran oranye putar/jeda 36dp lalu glyph berikutnya.
**Kontrol cepat (Quick Controls):** header satu baris: "Kontrol cepat" 14sp semibold di kiri; nama keluaran audio nyata di kanan (11sp sekunder; fallback "Speaker perangkat"). Baris kontrol: lingkaran oranye putar/jeda 36dp, glyph berikutnya, lingkaran elevated 34dp berisi ikon keluaran. Ketiga kontrol berjarak merata, di bawah header.

## 4x1 (372 x 88dp) Playback (Now Playing)
Kiri: sampul 64dp sudut 10dp (dari kiri, tengah vertikal). Kanan sampul, atas: judul 15sp semibold + artis 12sp sekunder; di kanan blok judul: sebelumnya, lingkaran oranye putar/jeda 36dp, berikutnya. Bawah: bilah progres penuh lebar area teks, waktu kiri/kanan di bawah bilah. Progres hanya-baca dan nyata.

## 2x2 (180 x 188dp)
**Sampul album (Album Artwork):** sampul memenuhi seluruh kartu (sudut 24dp). Di bawah, pil mengambang (inset 8dp kiri/kanan/bawah, tinggi ~44dp, sudut 16dp, latar elevated ±85% opak) berisi ikon bar sinyal oranye, judul 14sp semibold, artis 12sp sekunder. Tanpa deretan tombol.
**Favorit:** header: ikon hati oranye + "Favorit". Tiga baris dengan jarak ±8dp: thumbnail 34dp sudut 8dp, judul 14sp semibold, artis 12sp sekunder.
**Wawasan (Listening Insights):** header: ikon bar sinyal oranye + "Wawasan". Angka besar (mis. "128") 34-36sp bold primer + "menit" 13sp sekunder sebaris; "Didengar minggu ini" 12sp sekunder. Grafik 7 batang (lebar ~16dp, jarak ~5dp, tinggi bervariasi 12-36dp, sudut 4dp): warna elevated, batang hari ini = oranye. Bawah: thumbnail 30dp + label "Baru ditemukan" 10sp sekunder di atas "Judul · Artis" 13sp semibold. Data nyata dari statistik lokal.

## 4x2 (372 x 188dp)
**Koleksi playlist:** header: ikon daftar oranye + "Koleksi playlist", kanan "3 PLAYLIST" (label kecil). Tiga kartu playlist sejajar (masing-masing kartu elevated sudut 12dp): sampul persegi di atas (sudut 8dp), nama playlist 14sp semibold, "N lagu" 12sp sekunder.
**Lirik:** header: ikon bar sinyal + "Lirik"; kanan: titik oranye + "SINKRON". Baris "Judul · Artis" 12sp sekunder (1 baris). Baris sebelumnya 14sp sekunder. Baris aktif di dalam KOTAK sorot (latar elevated, sudut 10dp, tinggi ±36dp, padding horizontal 12dp) dengan batang aksen oranye vertikal 3dp x 16dp di kiri dan teks oranye 17sp bold. Baris berikutnya 14sp sekunder. Bawah: bilah progres penuh lebar + waktu di bawahnya. Tanpa lirik: pesan "Lirik belum tersedia"; tanpa sesi media: "Belum ada yang diputar".
**Baru diputar:** header: ikon bar sinyal + "Baru diputar", kanan "HARI INI". Tiga baris: thumbnail 34-40dp sudut 8dp, judul 15sp semibold + artis 12sp sekunder, kanan: waktu 12sp sekunder ("Baru saja", "N mnt lalu", atau "HH.mm"). Ketuk baris = putar.

## Fallback
Sampul kosong: ikon bar sinyal pada latar elevated. Tanpa data: pesan Indonesia yang jelas. Tema mengikuti mode sistem (gelap = Grafit, terang = Porselen).

---
# KOREKSI: ukuran terukur dari render 2x (akurat ±1dp). Bila bertentangan dengan angka di atas, PAKAI BAGIAN INI.

Semua kartu: tinggi 88dp (1 baris) / 188dp (2 baris), lebar 180dp / 372dp, sudut 24dp, garis tepi 1dp, padding isi 12-14dp (4x1: 12dp; 4x2: 14dp; Favorit/Wawasan: 16dp).

## Ukuran huruf (sp) — Inter-like; di Android pakai font sistem
- Judul lagu: 2x1 = 13 semibold; 4x1 = 16 semibold; baris Favorit/Playlist = 13 semibold; baris Baru diputar = 14 semibold; pil Album = 13 semibold.
- Artis/sekunder: 11-12 (2x1 = 11; 4x1 = 12; Favorit = 11; Baru diputar = 12; Album = 11).
- Judul header kartu ("Favorit", "Wawasan", "Koleksi playlist", "Lirik", "Baru diputar", "Kontrol cepat"): 15 semibold (Kontrol cepat 2x1: 14).
- Label kapital (SINKRON, HARI INI, 3 PLAYLIST): 10 bold, jarak huruf ±1sp, sekunder.
- Waktu/label kecil: 10; waktu baris riwayat 12.
- Wawasan: angka "128" 30 bold; "menit" 13 sekunder (sebaris, rata baseline); "Didengar minggu ini" 11 sekunder; "Baru ditemukan" 10 sekunder; "Judul · Artis" 13 semibold.
- Lirik: baris sebelum/sesudah 13 sekunder; baris aktif 17 semibold oranye; baris "Judul · Artis" 12 sekunder.

## Per widget
**Pemutar ringkas 180x88:** thumbnail 33dp (sudut 8dp) di kiri atas; judul+artis di kanan thumbnail (jarak 12dp); baris bawah: ikon bar sinyal oranye 12dp + "Diputar" 12sp sekunder di kiri; lingkaran oranye putar/jeda 36dp dan glyph berikutnya 14dp di kanan (jarak antar-kontrol ±12dp).
**Kontrol cepat 180x88:** header: "Kontrol cepat" kiri, nama keluaran kanan (11sp sekunder). Kontrol: lingkaran oranye 36dp (kiri), glyph berikutnya 14dp (tengah), lingkaran elevated 34dp berisi ikon headphone 16dp (kanan); tersebar merata dengan padding 14dp.
**Playback 372x88:** sampul 64dp sudut 10dp (padding kiri 12dp), teks mulai 12dp di kanan sampul. Judul 16sp + artis 12sp di kiri-atas; kontrol di kanan-atas: sebelumnya (glyph 16dp), lingkaran oranye 36dp, berikutnya, jarak ±14dp. Bilah progres 3dp tinggi dari tepi teks sampai 12dp sebelum tepi kanan; waktu 10sp di bawah bilah.
**Album Artwork 180x188:** sampul penuh, sudut 24dp. Pil: inset 8dp kiri/kanan/bawah, tinggi 46dp, sudut 16dp, latar elevated ±85% opak; di dalamnya ikon bar sinyal oranye 12dp (padding kiri 12dp), judul 13sp + artis 11sp (jarak ikon-teks 10dp).
**Favorit 180x188:** header (hati oranye 14dp + judul 15sp) di y=16dp; tiga baris dengan jarak antar-baris (pitch) 48dp: thumbnail 34dp sudut 8dp, teks 10dp di kanan thumbnail.
**Wawasan 180x188:** header sama. Angka+menit di bawah header. Grafik 7 batang: lebar 16dp, jarak 5dp, tinggi dp = [12, 24, 16, 29, 21, 29(oranye, hari ini), 19], sudut 4dp, baseline sama, warna batang = elevated lebih terang (#34464F gelap / #D9E0E4 terang), batang hari ini oranye. Bawah: thumbnail 32dp sudut 8dp + dua baris teks.
**Koleksi playlist 372x188:** header di y=16dp. Tiga petak (lebar ±109dp, tinggi ±132dp, jarak 8dp, latar elevated sudut 12dp); di tiap petak: sampul 97x77dp sudut 8dp (inset 6dp), nama 13sp semibold di bawah sampul, "N lagu" 11sp sekunder. Padding kartu 14dp.
**Lirik 372x188:** header di y=14dp; "Judul · Artis" 12sp di bawahnya (jarak 6dp); baris sebelumnya 13sp; kotak sorot tinggi 36dp, sudut 8dp, latar elevated, padding horizontal 10dp, batang aksen 3x17dp sudut 2dp di kiri, jarak batang-teks 10dp; baris berikutnya 13sp; bilah progres 3dp tinggi penuh lebar isi; waktu 10sp di bawahnya.
**Baru diputar 372x188:** header; tiga baris dengan pitch 48dp: thumbnail 34dp sudut 8dp, teks 10dp di kanan thumbnail; waktu di kanan, rata kanan, tengah vertikal baris, 12sp sekunder.
