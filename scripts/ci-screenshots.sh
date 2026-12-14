#!/usr/bin/env bash
# CI emulyatorida ilovani o'rnatib, asosiy holatlarning skrinshotlarini oladi.
set -euo pipefail

OUT=ci-output
PKG=uz.buxdtu.talabaplus
ACTIVITY=uz.buxdtu.talabaplus.MainActivity
mkdir -p "$OUT"

shot() { adb exec-out screencap -p > "$OUT/$1.png"; echo "skrinshot: $1"; }
launch() { adb shell am start -W -n "$1/$ACTIVITY"; }

adb wait-for-device
adb shell settings put system accelerometer_rotation 0
adb shell settings put system user_rotation 0
adb shell cmd uimode night no

# debug va release yonma-yon o'rnatiladi
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/release/app-release.apk
adb shell pm list packages | grep talabaplus | sort | tee "$OUT/installed-packages.txt"

adb logcat -c

# 1) Kirish animatsiyasi videoga yoziladi
adb shell screenrecord --time-limit 5 /sdcard/entrance.mp4 &
RECORDER=$!
sleep 1
launch "$PKG.debug"
wait "$RECORDER" || true
adb pull /sdcard/entrance.mp4 "$OUT/entrance-debug.mp4" || echo "screenrecord mavjud emas"
sleep 1
shot 01-debug-light

# 2) Hayot sikli: fonga o'tkazib, qaytarish (onPause/onStop -> onStart/onResume)
adb shell input keyevent KEYCODE_HOME
sleep 2
launch "$PKG.debug"
sleep 2

# 3) Tungi mavzu
adb shell am force-stop "$PKG.debug"
adb shell cmd uimode night yes
sleep 2
launch "$PKG.debug"
sleep 3
shot 02-debug-dark
adb shell am force-stop "$PKG.debug"
adb shell cmd uimode night no
sleep 2

# 4) Release yig'ma (debug yorlig'i ko'rinmaydi)
launch "$PKG"
sleep 3
shot 03-release-light

# 5) Gorizontal holat (kontent aylantiriladi, kesilmaydi)
adb shell settings put system user_rotation 1
sleep 3
shot 04-release-landscape
adb shell settings put system user_rotation 0
sleep 2

# 6) Ilovalar ro'yxati: ikkala ikonka yonma-yon
adb shell input keyevent KEYCODE_HOME
sleep 2
adb shell input swipe 540 2000 540 500 300
sleep 3
shot 05-app-drawer

adb logcat -d -s TalabaPlus:D > "$OUT/logcat-lifecycle.txt"
cat "$OUT/logcat-lifecycle.txt"
