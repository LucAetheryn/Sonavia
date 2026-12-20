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
  adb exec-out screencap -p > "$OUT/$1.png"
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 && adb pull /sdcard/ui.xml "$OUT/$1.xml" >/dev/null 2>&1
  echo "foto $1"
}
tap() { python3 scripts/ci/ui_tap.py "$@" || true; }

adb shell am start -n "$PKG/com.maxrave.simpmusic.ui.MainActivity" >/dev/null 2>&1 || \
  adb shell monkey -p "$PKG" -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1
sleep 25
shot 00-awal

# lewati dialog atau layar sambutan yang mungkin muncul
for i in 1 2 3; do
  tap "Lewati" "Skip" "Mulai" "Nanti" "Tolak" "Izinkan" "Allow" "OK" "Oke" "Lanjut" "Lanjutkan"
  sleep 3
done
shot 01-beranda

tap "Cari";    shot 02-cari
tap "Pustaka"; shot 03-pustaka
tap "Setelan"; shot 04-setelan
tap "Profil";  shot 05-profil
adb shell input keyevent 4; sleep 2
tap "Info Sonavia"; shot 06-info
adb shell input keyevent 4; sleep 2

adb logcat -d -s AndroidRuntime:E > "$OUT/crash.log" 2>&1
wc -l "$OUT/crash.log"
echo selesai
