package com.local.devguard;

import android.content.ContentResolver;
import android.provider.Settings;

/** Utilidades compartidas del toggle de modo banco/desarrollo. */
public final class Guard {
    public static final String K_DEV  = Settings.Global.DEVELOPMENT_SETTINGS_ENABLED; // "development_settings_enabled"
    public static final String K_ADB  = Settings.Global.ADB_ENABLED;                    // "adb_enabled"
    public static final String K_WIFI = "adb_wifi_enabled";

    private Guard() {}

    public static boolean get(ContentResolver cr, String key) {
        try {
            return Settings.Global.getInt(cr, key, 0) != 0;
        } catch (Throwable e) {
            return false;
        }
    }

    public static boolean canWrite(ContentResolver cr) {
        try {
            int actual = Settings.Global.getInt(cr, K_DEV, 0);
            Settings.Global.putInt(cr, K_DEV, actual);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean set(ContentResolver cr, String key, int value) {
        try {
            Settings.Global.putInt(cr, key, value);
            int readBack = Settings.Global.getInt(cr, key, value == 0 ? 1 : 0);
            return readBack == value;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Modo banco = opciones de desarrollador y ADB completamente apagados. */
    public static boolean isProtected(ContentResolver cr) {
        return !get(cr, K_DEV) && !get(cr, K_ADB) && !get(cr, K_WIFI);
    }

    /** "dev encendido" = no estamos en modo banco. */
    public static boolean isDevOn(ContentResolver cr) {
        return !isProtected(cr);
    }

    /** Apaga wifi-adb primero, luego adb y por último el modo desarrollador. */
    public static String protect(ContentResolver cr) {
        StringBuilder err = new StringBuilder();
        if (!set(cr, K_WIFI, 0)) err.append("wifi ");
        if (!set(cr, K_ADB, 0)) err.append("adb ");
        if (!set(cr, K_DEV, 0)) err.append("dev ");
        return err.length() == 0 ? null : ("No se pudo escribir: " + err.toString().trim());
    }

    /** Enciende el modo desarrollador primero, luego adb y por último wifi-adb. */
    public static String unprotect(ContentResolver cr) {
        StringBuilder err = new StringBuilder();
        if (!set(cr, K_DEV, 1)) err.append("dev ");
        if (!set(cr, K_ADB, 1)) err.append("adb ");
        if (!set(cr, K_WIFI, 1)) err.append("wifi ");
        return err.length() == 0 ? null : ("No se pudo escribir: " + err.toString().trim());
    }

    public static String estado(ContentResolver cr) {
        boolean protegido = isProtected(cr);
        return (protegido ? "ESTADO: MODO BANCO (seguro)" : "ESTADO: DESARROLLO ACTIVO")
             + "\n\nDesarrollador: " + (get(cr, K_DEV) ? "1 (ON)" : "0 (OFF)")
             + "\nADB USB: " + (get(cr, K_ADB) ? "1 (ON)" : "0 (OFF)")
             + "\nADB inalámbrico: " + (get(cr, K_WIFI) ? "1 (ON)" : "0 (OFF)");
    }
}
