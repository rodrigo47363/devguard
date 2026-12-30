#!/bin/bash
# Auditoría de integridad del dispositivo (sin root, solo ADB shell).
S="-s 38e4f772"

echo "===== ARRANQUE / VERIFIED BOOT ====="
for p in ro.boot.verifiedbootstate ro.boot.flash.locked ro.boot.veritymode ro.boot.warranty_bit \
         ro.debuggable ro.secure ro.build.type ro.build.tags ro.build.selinux \
         ro.product.manufacturer ro.product.model ro.build.version.security_patch; do
  printf "%-36s %s\n" "$p" "$(adb $S shell getprop $p | tr -d '\r')"
done

echo
echo "===== RASTROS DE ROOT ====="
adb $S shell 'for f in /system/bin/su /system/xbin/su /sbin/su /su/bin/su /data/local/su /data/local/bin/su; do [ -e "$f" ] && echo "EXISTE: $f"; done; echo "fin"'
adb $S shell pm list packages 2>/dev/null | grep -iE 'magisk|topjohnwu|kernelsu|apatch|xposed|lsposed|frida|edxposed|riru|zygisk' || echo "sin paquetes de root/xposed/frida"

echo
echo "===== PLAY STORE / GMS ====="
adb $S shell getprop | grep -iE 'gms|gsf|fingerprint' | head -5
adb $S shell pm list packages | grep -E 'com.google.android.gms|com.android.vending'
adb $S shell dumpsys package com.google.android.gms 2>/dev/null | grep -m1 versionName

echo
echo "===== DESARROLLADOR / ADB ====="
adb $S shell "settings get global development_settings_enabled; settings get global adb_enabled; settings get global adb_wifi_enabled; settings get global mock_location; settings get secure mock_location"

echo
echo "===== ACCESIBILIDAD / OVERLAYS ====="
echo -n "accesibilidad: "; adb $S shell settings get secure enabled_accessibility_services
echo -n "servicios notif: "; adb $S shell settings get secure enabled_notification_listeners
adb $S shell cmd appops query-op SYSTEM_ALERT_WINDOW allow 2>/dev/null | head -20

echo
echo "===== PERFILES / CLONADOS ====="
adb $S shell pm list users
for u in 0 999; do echo "-- user $u:"; adb $S shell pm list packages --user $u 2>/dev/null | grep -iE 'revolut|coppel|macrodroid|devguard'; done

echo
echo "===== REVOLUT / COPPEL ====="
for p in com.revolut.revolut com.coppel.coppelapp; do
  echo "-- $p"
  adb $S shell dumpsys package $p 2>/dev/null | grep -E 'versionName|firstInstallTime|installerPackageName|userId=|flags=' | head -6
done
