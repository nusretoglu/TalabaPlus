#!/usr/bin/env bash
# CI emulyatorida ilovani o'rnatib, asosiy holatlarning skrinshotlarini oladi.
set -euo pipefail

OUT=ci-output
PKG=uz.buxdtu.talabaplus
ACTIVITY=uz.buxdtu.talabaplus.MainActivity
mkdir -p "$OUT"

shot() { adb exec-out screencap -p > "$OUT/$1.png"; echo "skrinshot: $1"; }
launch() { adb shell am start -W -n "$1/$ACTIVITY"; }

# Emulyator yangi yuklanganda tizim ilovalari "isn't responding" oynasini chiqarishi mumkin.
# Skrinshotdan oldin bunday oyna qolmaganiga ishonch hosil qilinadi.
close_system_dialogs() {
  for _ in 1 2 3 4 5; do
    focus=$(adb shell dumpsys window | grep -E 'mCurrentFocus' || true)
    if echo "$focus" | grep -qiE 'not responding|Application Error'; then
      echo "Tizim dialogi yopilmoqda: $focus"
      adb shell am broadcast -a android.intent.action.CLOSE_SYSTEM_DIALOGS > /dev/null || true
      adb shell input keyevent KEYCODE_BACK
      sleep 2
    else
      return 0
    fi
  done
}

# Pastki qism (natijalar jadvali) ko'rinishi uchun ekranni suradi
scroll_down() { adb shell input swipe 540 1900 540 500 500; sleep 2; }

adb wait-for-device
adb shell settings put global hide_error_dialogs 1
adb shell cmd window user-rotation lock 0
adb shell cmd uimode night no

# Launcher va tizim xizmatlari to'liq ishga tushishi uchun kutish
adb shell input keyevent KEYCODE_HOME
sleep 20
close_system_dialogs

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
close_system_dialogs
shot 01-debug-light
scroll_down
shot 01b-debug-light-scrolled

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
close_system_dialogs
shot 02-debug-dark
scroll_down
shot 02b-debug-dark-scrolled
adb shell am force-stop "$PKG.debug"
adb shell cmd uimode night no
sleep 2

# 4) Release yig'ma (debug yorlig'i ko'rinmaydi)
launch "$PKG"
sleep 3
close_system_dialogs
shot 03-release-light
scroll_down
shot 03b-release-light-scrolled

# 5) Gorizontal holat (kontent aylantiriladi, kesilmaydi)
adb shell cmd window user-rotation lock 1
sleep 4
close_system_dialogs
shot 04-release-landscape
adb shell cmd window user-rotation lock 0
sleep 3

# 6) Ilovalar ro'yxati: ikkala ikonka yonma-yon
adb shell input keyevent KEYCODE_HOME
sleep 2
adb shell input swipe 540 2000 540 500 300
sleep 3
close_system_dialogs
shot 05-app-drawer

adb logcat -d -s TalabaPlus:D > "$OUT/logcat-lifecycle.txt"
cat "$OUT/logcat-lifecycle.txt"
