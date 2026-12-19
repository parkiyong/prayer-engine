#!/usr/bin/env bash
# Skrip bantu lab untuk menjalankan perintah ADB skenario Spike A pada perangkat Android fisik.
# Catatan (HANDOVER §7): perilaku `dumpsys deviceidle force-idle` dan `am set-standby-bucket`
# dapat berbeda per OEM; verifikasi pada perangkat lab sebelum dijadikan prosedur baku.

set -euo pipefail

usage() {
  cat <<'EOF'
Pemakaian:
  ./adb-lab-scenarios.sh <aksi> <varian: v1|v2|v3|v4> [serial_adb]

Aksi:
  check          Tampilkan info perangkat, bucket standby, dan status izin exact alarm
  doze           Paksa perangkat masuk mode Doze (force-idle) untuk skenario S03
  unidle         Keluar dari mode Doze (unforce) setelah skenario S03
  bucket-rare    Set standby bucket paket ke 'rare' untuk skenario S04
  bucket-active  Kembalikan standby bucket paket ke 'active'
  force-stop     Lakukan force-stop paket untuk skenario S12
  dump-alarms    Tampilkan alarm terjadwal dari AlarmManager untuk paket ini
  pull-log       Salin alarm_spike_log.jsonl dari perangkat (butuh run-as debuggable atau ekspor SAF)

Contoh:
  ./adb-lab-scenarios.sh check v2
  ./adb-lab-scenarios.sh doze v3 R58M12345AB
EOF
}

if [[ $# -lt 2 ]]; then
  usage
  exit 1
fi

ACTION="$1"
VARIANT="$2"
SERIAL="${3:-}"

case "$VARIANT" in
  v1) PKG="dev.prayerengine.spike.alarm.v1" ;;
  v2) PKG="dev.prayerengine.spike.alarm.v2" ;;
  v3) PKG="dev.prayerengine.spike.alarm.v3" ;;
  v4) PKG="dev.prayerengine.spike.alarm.v4" ;;
  *)
    echo "Varian tidak dikenal: $VARIANT (harus v1, v2, v3, atau v4)" >&2
    exit 1
    ;;
esac

ADB=(adb)
if [[ -n "$SERIAL" ]]; then
  ADB=(adb -s "$SERIAL")
fi

case "$ACTION" in
  check)
    echo "=== Perangkat ==="
    "${ADB[@]}" shell getprop ro.product.manufacturer
    "${ADB[@]}" shell getprop ro.product.model
    echo "Android $( "${ADB[@]}" shell getprop ro.build.version.release ) (SDK $( "${ADB[@]}" shell getprop ro.build.version.sdk ))"
    echo "=== Standby Bucket ==="
    "${ADB[@]}" shell am get-standby-bucket "$PKG" || true
    echo "=== AppOps SCHEDULE_EXACT_ALARM ==="
    "${ADB[@]}" shell cmd appops get "$PKG" SCHEDULE_EXACT_ALARM || true
    ;;
  doze)
    echo "Memaksa deviceidle force-idle (pastikan layar mati)..."
    "${ADB[@]}" shell dumpsys deviceidle force-idle
    "${ADB[@]}" shell dumpsys deviceidle get deep
    ;;
  unidle)
    "${ADB[@]}" shell dumpsys deviceidle unforce
    ;;
  bucket-rare)
    "${ADB[@]}" shell am set-standby-bucket "$PKG" rare
    "${ADB[@]}" shell am get-standby-bucket "$PKG"
    ;;
  bucket-active)
    "${ADB[@]}" shell am set-standby-bucket "$PKG" active
    "${ADB[@]}" shell am get-standby-bucket "$PKG"
    ;;
  force-stop)
    echo "Menjalankan am force-stop $PKG (skenario S12)..."
    "${ADB[@]}" shell am force-stop "$PKG"
    ;;
  dump-alarms)
    "${ADB[@]}" shell dumpsys alarm | grep -A 5 -F "$PKG" || echo "Tidak ada alarm aktif untuk $PKG"
    ;;
  pull-log)
    OUT="spike-${VARIANT}-$(date +%Y%m%d-%H%M%S).jsonl"
    "${ADB[@]}" exec-out run-as "$PKG" cat files/alarm_spike_log.jsonl > "$OUT"
    echo "Log disalin ke: $OUT"
    ;;
  *)
    echo "Aksi tidak dikenal: $ACTION" >&2
    usage
    exit 1
    ;;
esac
