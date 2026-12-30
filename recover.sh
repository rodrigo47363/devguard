#!/system/bin/sh
# Recuperación automática de prueba (se ejecuta desacoplada en el teléfono).
LOG=/data/local/tmp/recover.log
echo "start $(date +%H:%M:%S)" > $LOG
sleep 40

# Intento 1: pulsar el tile real (prueba el camino de la app)
cmd statusbar click-tile com.local.devguard/.GuardTileService
sleep 4
D=$(settings get global development_settings_enabled)
A=$(settings get global adb_enabled)
W=$(settings get global adb_wifi_enabled)
echo "tras_tile dev=$D adb=$A wifi=$W" >> $LOG

# Intento 2 (solo si el tile no pudo): escritura directa como shell
if [ "$D" != "1" ] || [ "$A" != "1" ]; then
  settings put global development_settings_enabled 1
  settings put global adb_enabled 1
  settings put global adb_wifi_enabled 1
  echo "fallback_shell_usado" >> $LOG
fi
echo "fin $(date +%H:%M:%S)" >> $LOG
