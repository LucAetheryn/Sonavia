#!/usr/bin/env bash
set -euo pipefail
ROOT="composeApp/src/commonMain/kotlin/com/maxrave/simpmusic/ui"
PATTERN='Enjoying SimpMusic|Buy me a coffee|FootgunsStarDialog|BlogPromoDialog|ReviewDialog|"[^"]*SimpMusic[^"]*"|Res\.drawable\.(mono|monochrome)|painterResource\(Res\.drawable\.(mono|monochrome)'
if grep -RInE "$PATTERN" "$ROOT" \
  --exclude="CreditScreen.kt" --exclude="InfoSonaviaScreen.kt" --exclude="OpenSourceLicensesScreen.kt"; then
  echo "Ditemukan popup, teks promosi, atau logo upstream pada UI umum."
  exit 1
fi
echo "Pemeriksaan popup dan logo upstream lulus."
