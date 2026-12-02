#!/usr/bin/env bash
set -euo pipefail
mkdir -p smoke
adb shell getprop ro.product.cpu.abilist | tee smoke/device-abis.txt
adb install -g dist/SAM-Edition-V5.apk
adb shell appops set com.sam.edition MANAGE_EXTERNAL_STORAGE allow
adb logcat -c
adb shell am start -W -n com.sam.edition/com.movtery.zalithlauncher.ui.activities.SplashActivity | tee smoke/start.txt
grep -q 'Status: ok' smoke/start.txt
for attempt in $(seq 1 36); do
  adb shell uiautomator dump /sdcard/sam-smoke.xml >/dev/null || true
  adb pull /sdcard/sam-smoke.xml smoke/ui.xml >/dev/null 2>&1 || true
  if grep -q 'Unofficial modified version' smoke/ui.xml 2>/dev/null; then break; fi
  sleep 5
done
adb exec-out screencap -p > smoke/launcher.png
adb logcat -d -b crash > smoke/crash.log
adb shell dumpsys activity activities | grep -E 'mResumedActivity|topResumedActivity' > smoke/foreground.txt || true
adb shell pidof com.sam.edition
grep -q 'Unofficial modified version' smoke/ui.xml
grep -q 'Get a version' smoke/ui.xml
