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
