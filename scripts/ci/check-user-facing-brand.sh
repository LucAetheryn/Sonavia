#!/usr/bin/env bash
set -euo pipefail
ROOT="composeApp/src/commonMain/kotlin/com/maxrave/simpmusic/ui"
if grep -RInE 'Enjoying SimpMusic|Buy me a coffee|FootgunsStarDialog|BlogPromoDialog|ReviewDialog|Res\.drawable\.mono|painterResource\(Res\.drawable\.mono' "$ROOT" \
  --exclude='CreditScreen.kt' --exclude='InfoSonaviaScreen.kt' --exclude='OpenSourceLicensesScreen.kt'; then
  echo "Ditemukan popup, teks promosi, atau drawable mono upstream pada UI umum."
  exit 1
fi
echo "Pemeriksaan popup dan drawable upstream lulus."
