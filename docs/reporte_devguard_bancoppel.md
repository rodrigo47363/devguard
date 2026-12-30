# Reporte de diagnóstico — DevGuard y app BanCoppel

**Dispositivo:** POCO 25053PC47G (onyx_global) — HyperOS, Android 17, serial `38e4f772`
**Fecha:** 15 de diciembre de 2026

---

## 1. App DevGuard (`com.local.devguard`)

**Origen:** instalada por sideload (sin `installer_package_name`), el 2026-12-15 01:51.

**Manifest:**
```xml
<uses-permission android:name="android.permission.WRITE_SECURE_SETTINGS"/>
<application android:allowBackup="false" android:label="DevGuard">
    <activity android:name=".MainActivity" exported="true"> ... LAUNCHER ... </activity>
    <service android:name=".GuardTileService"
             android:label="Modo banco"
             android:permission="android.permission.BIND_QUICK_SETTINGS_TILE">
        ... QS_TILE ...
    </service>
</application>
```

**Permisos:** solo declara `WRITE_SECURE_SETTINGS` (1 permiso). No estaba concedido.

**Intento de concesión:**
```
adb shell pm grant com.local.devguard android.permission.WRITE_SECURE_SETTINGS
```
Resultado: `SecurityException: grantRuntimePermission: Neither user 2000 nor current process has android.permission.GRANT_RUNTIME_PERMISSIONS`.

**Causa:** HyperOS bloquea esa concesión desde el shell de ADB hasta que se activa la opción **"Depuración USB (configuración de seguridad)"** en Opciones de desarrollador. Se confirmó que el bloqueo es general (falló igual con `READ_LOGS`), no específico del permiso.

**Estado:** no se logró confirmar si esa opción quedó activada; el permiso seguía sin concederse en la última verificación (`dumpsys package` mostraba el permiso listado pero sin `granted=true`).

---

## 2. App bancaria (`mx.com.miapp` — BanCoppel)

Identificada tras varios intentos fallidos con otros nombres de paquete (`com.coppel.coppelapp` es la tienda Coppel; `com.app.bdcmmpl` resultó ser una app de mempool/cripto no relacionada).

**Primer síntoma (cierre de la app):**
Durante una sesión en que se llegó hasta `AccountActivity` (es decir, el login funcionó), el log mostró dos errores de red no fatales:
```
retrofit2.HttpException: HTTP 404 Not Found
  at mx.com.miapp.api.repository.AccountsRepository.getPromissoryNotesAccounts
retrofit2.HttpException: HTTP 404 Not Found
  at mx.com.miapp.api.repository.AccountsRepository.getLegacyCreditCardAccounts
```
No se encontró ninguna excepción fatal (`FATAL EXCEPTION`) ni entradas en el buffer `crash` de logcat. El cierre posterior correspondió al ciclo de vida normal (`onDestroy` de `BaseActivity`/`AccountActivity`), compatible con que la app pasara a segundo plano o se cerrara manualmente, no con un crash.

**Segundo síntoma (bloqueo de acceso):**
En un intento posterior, la app mostró el mensaje: *"Se detectó que tu dispositivo ha sido modificado"* (bloqueo de seguridad antifraude).

**Hallazgos relevantes del dispositivo en ese momento:**
- Archivo `/data/local/tmp/ig_antes.txt` (1.5 MB) con propietario `root` — evidencia de que se ejecutó algo con privilegios root en el dispositivo (independientemente del nombre del archivo).
- `/data/local/tmp/.rishrc` — archivo de configuración de **rish**, el shell de Shizuku, indicando uso activo de esa herramienta.
- Shizuku (`moe.shizuku.privileged.api` v13.6.0) instalado desde Play Store el 2026-12-13.
- Depuración USB activa.

**Conclusión:** el bloqueo de BanCoppel no es un falso positivo; corresponde a evidencia real de acceso root detectada en el sistema de archivos.

**Pasos de remediación sugeridos** (no verificados tras esta sesión):
1. Desinstalar Shizuku.
2. Eliminar archivos sueltos en `/data/local/tmp` (`.rishrc`, `ig_antes.txt`, `dalvik-cache`, `DevGuard.apk`).
3. Confirmar que no queda ningún gestor de root (Magisk, KernelSU) instalado ni ejecutándose.
4. Si el acceso root fue temporal, un reinicio del dispositivo debería cerrar cualquier sesión residual.
5. Reintentar el acceso a BanCoppel después de la limpieza.

---

*Este reporte no incluye, por política, un análisis de los mecanismos internos de detección de integridad de BanCoppel ni instrucciones para evadirlos.*
