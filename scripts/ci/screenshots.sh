#!/usr/bin/env bash
# Dijalankan di dalam emulator (CI). Memasang APK x86_64, membuka tiap layar, menyimpan PNG dan dump UI.
set -u
OUT=shots
mkdir -p "$OUT"
APK=$(ls apks/*x86_64*debug.apk 2>/dev/null | head -1)
PKG=app.sonavia.dev
echo "APK: $APK"
adb install -r -g "$APK" || { echo "pasang gagal"; exit 1; }

shot() {
  sleep 3
  anr; sleep 2
  timeout 30 adb exec-out screencap -p > "$OUT/$1.png"
  timeout 30 adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 && adb pull /sdcard/ui.xml "$OUT/$1.xml" >/dev/null 2>&1
  echo "foto $1"
}
tap() { python3 scripts/ci/ui_tap.py "$@"; }
# dialog "tidak merespons" (ANR) dari peluncur emulator yang lambat: pilih Tunggu
anr() { tap "Wait" "Tunggu"; }
# Kembali sampai bilah navigasi utama tampil (layar akar). Bilah disembunyikan di Setelan, Info, dll.,
# jadi satu kali Back tidak cukup; mengetuk "Beranda" sekaligus memastikan kita ada di akar.
root() {
  for i in 1 2 3 4 5 6; do
    tap "Beranda" && return 0
    adb shell input keyevent 4; sleep 2; anr
  done
  return 1
}

adb shell settings put global hide_error_dialogs 1 >/dev/null 2>&1 || true
for k in window_animation_scale transition_animation_scale animator_duration_scale; do adb shell settings put global $k 0 >/dev/null 2>&1 || true; done
adb shell cmd locale set-app-locales "$PKG" --locales id >/dev/null 2>&1 || true
echo "--- resolusi aktivitas peluncur"
adb shell cmd package resolve-activity --brief -c android.intent.category.LAUNCHER "$PKG" | tee "$OUT/resolve.txt"
COMP=$(tail -1 "$OUT/resolve.txt" | tr -d '\r')
echo "komponen: $COMP"
timeout 40 adb shell am start -a android.intent.action.MAIN -c android.intent.category.LAUNCHER -n "$COMP" 2>&1 | tee "$OUT/start.txt" || true
sleep 25
shot 00-awal

# tutup dialog atau layar sambutan yang mungkin muncul
for i in 1 2 3 4; do
  anr
  tap "Batalkan" "Batal" "Cancel" "Lewati" "Skip" "Nanti" "Tolak" "Izinkan" "Allow" "OK" "Oke"
  sleep 3
done
shot 01-beranda

# Tombol Cari adalah ikon mandiri di kanan bilah navigasi (tidak punya label teks).
# Koordinat berasal dari bounds klik emulator Pixel 6 pada resolusi 1080x2400.
adb shell input tap 950 2230; sleep 3; shot 02-cari
root || { echo "tidak kembali ke layar akar (setelah Cari)"; exit 1; }
tap "Pustaka" || { echo "tab Pustaka tidak ditemukan"; exit 1; }
sleep 2; shot 03-pustaka
tap "Setelan" || { echo "tombol Setelan tidak ditemukan"; exit 1; }
sleep 2; shot 04-setelan
if tap "Info Sonavia"; then
  sleep 2; shot 05-info
else
  echo "lewati foto Info Sonavia: baris tidak tersedia pada hub Setelan versi ini"
fi
root || { echo "tidak kembali ke layar akar (setelah Info)"; exit 1; }
tap "Kamu" || { echo "tab Kamu tidak ditemukan"; exit 1; }
sleep 2; shot 06-kamu

# pratinjau data contoh (tanpa internet): sonavia://preview/<kind>
for kind in tracks artists albums; do
  for theme in white ivory dark; do
    preview="receipt-$kind-$theme"
    timeout 40 adb shell am start -a android.intent.action.VIEW -d "sonavia://preview/$preview" -n "$PKG/com.maxrave.simpmusic.MainActivity" >/dev/null 2>&1 || true
    sleep 5; anr
    shot "$preview"
    adb shell input keyevent 4; sleep 2
  done
done

# Pratinjau offline untuk layar baru dan Wrapped, pada kedua tema. Fixture profile-delete berisi kata sandi contoh agar tombol aktif terlihat; account-hub-in/out memotret kedua keadaan akun.
for theme in dark light; do
  for kind in info widget analytics bersama profile profile-avatar profile-avatar-sheet profile-avatar-photo profile-cover-sheet profile-cover-photo profile-kamu-in profile-kamu-cover-photo profile-kamu-out profile-username profile-delete public-profile-on public-profile-off account-hub-in account-hub-out; do
    adb shell am force-stop "$PKG"
    timeout 40 adb shell am start -a android.intent.action.VIEW -d "sonavia://preview/$kind?theme=$theme" -n "$PKG/com.maxrave.simpmusic.MainActivity" >/dev/null 2>&1 || true
    sleep 8; anr
    shot "tema-$theme-$kind"
    if [[ "$kind" == "public-profile-on" ]]; then
      adb shell input swipe 540 2050 540 620 350
      sleep 2; anr
      shot "tema-$theme-public-profile-on-bawah"
    fi
  done
done

for kind in player jalur bersama spotify masuk akun pspotify bagian; do
  timeout 40 adb shell am start -a android.intent.action.VIEW -d "sonavia://preview/$kind" -n "$PKG/com.maxrave.simpmusic.MainActivity" >/dev/null 2>&1 || true
  sleep 6; anr
  shot "07-pratinjau-$kind"
  adb shell input keyevent 4; sleep 2
done


# Uji layar utama dalam kedua tema. Query theme hanya mengubah AppTheme pada proses preview,
# bukan nilai tema yang disimpan pengguna.
for theme in dark light; do
  adb shell am force-stop "$PKG"
  timeout 40 adb shell am start -a android.intent.action.VIEW -d "sonavia://preview/beranda?theme=$theme" -n "$PKG/com.maxrave.simpmusic.MainActivity" >/dev/null 2>&1 || true
  sleep 25; anr; shot "tema-$theme-beranda"
  # dialog "Peringatan" (masuk ke YouTube) muncul lagi di tiap proses baru dan menutupi tombol Cari
  tap "Batalkan" "Batal" "Cancel"; sleep 2
  adb shell input tap 950 2230; sleep 3; shot "tema-$theme-cari"
  root || { echo "tidak kembali ke layar akar ($theme)"; exit 1; }
  tap "Kamu" || { echo "tab Kamu tidak ditemukan ($theme)"; exit 1; }
  sleep 2; shot "tema-$theme-kamu"
  root || true
  tap "Setelan" || { echo "Setelan tidak ditemukan ($theme)"; exit 1; }
  sleep 2; shot "tema-$theme-setelan"
  timeout 40 adb shell am start -a android.intent.action.VIEW -d "sonavia://preview/bersama?theme=$theme" -n "$PKG/com.maxrave.simpmusic.MainActivity" >/dev/null 2>&1 || true
  sleep 6; anr; shot "tema-$theme-bersama"
  timeout 40 adb shell am start -a android.intent.action.VIEW -d "sonavia://preview/akun?theme=$theme" -n "$PKG/com.maxrave.simpmusic.MainActivity" >/dev/null 2>&1 || true
  sleep 6; anr; shot "tema-$theme-akun"
  timeout 40 adb shell am start -a android.intent.action.VIEW -d "sonavia://preview/player?theme=$theme" -n "$PKG/com.maxrave.simpmusic.MainActivity" >/dev/null 2>&1 || true
  sleep 6; anr; shot "tema-$theme-player"
done

adb logcat -d -s AndroidRuntime:E DEBUG:F libc:F > "$OUT/crash.log" 2>&1
timeout 30 adb logcat -d -t 400 > "$OUT/logcat-tail.txt" 2>&1
adb shell dumpsys activity activities | grep -m5 -i "mResumedActivity\|topResumed" > "$OUT/resumed.txt" 2>&1 || true
wc -l "$OUT/crash.log"
echo selesai
