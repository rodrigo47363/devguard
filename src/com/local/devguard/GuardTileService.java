package com.local.devguard;

import android.content.ContentResolver;
import android.graphics.drawable.Icon;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.widget.Toast;

/** Tile de Ajustes rápidos: un toque alterna entre modo banco y modo desarrollo. */
public class GuardTileService extends TileService {

    @Override
    public void onStartListening() {
        super.onStartListening();
        refresh();
    }

    @Override
    public void onClick() {
        ContentResolver cr = getContentResolver();
        if (!Guard.canWrite(cr)) {
            toast("Sin permiso WRITE_SECURE_SETTINGS. Usa adb: pm grant " + getPackageName()
                    + " android.permission.WRITE_SECURE_SETTINGS");
            refresh();
            return;
        }

        String err;
        if (Guard.isProtected(cr)) {
            err = Guard.unprotect(cr);
            if (err == null) toast("🔓 Desarrollo y ADB ACTIVADOS");
        } else {
            err = Guard.protect(cr);
            if (err == null) toast("🔒 Modo banco: todo DESACTIVADO");
        }
        if (err != null) toast(err);
        refresh();
    }

    private void refresh() {
        Tile tile = getQsTile();
        if (tile == null) return;

        ContentResolver cr = getContentResolver();
        boolean protegido = Guard.isProtected(cr);
        boolean puede = Guard.canWrite(cr);

        tile.setState(protegido ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.setLabel(protegido ? "Banco seguro" : "Dev activo");
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            tile.setSubtitle(!puede ? "Sin permiso" : (protegido ? "Dev/ADB OFF" : "Dev/ADB ON"));
        }
        tile.setIcon(Icon.createWithResource(this,
                protegido ? R.drawable.ic_shield_on : R.drawable.ic_shield_off));
        tile.updateTile();
    }

    private void toast(final String msg) {
        try {
            Toast.makeText(getApplicationContext(), msg, Toast.LENGTH_SHORT).show();
        } catch (Throwable ignored) {
            // El contexto puede no estar disponible en algunos estados del tile.
        }
    }
}
