package com.local.devguard;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** Pantalla principal: interruptor de un toque + estado en vivo. */
public class MainActivity extends Activity {

    private TextView estado;
    private TextView aviso;
    private Button toggle;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(60, 90, 60, 60);

        TextView titulo = new TextView(this);
        titulo.setText("DevGuard");
        titulo.setTextSize(30);
        titulo.setGravity(Gravity.CENTER);
        root.addView(titulo);

        TextView subtitulo = new TextView(this);
        subtitulo.setText("Protección rápida para apps bancarias");
        subtitulo.setTextSize(14);
        subtitulo.setGravity(Gravity.CENTER);
        subtitulo.setPadding(0, 10, 0, 20);
        root.addView(subtitulo);

        estado = new TextView(this);
        estado.setTextSize(17);
        estado.setPadding(0, 30, 0, 30);
        root.addView(estado);

        toggle = new Button(this);
        toggle.setTextSize(18);
        toggle.setPadding(20, 36, 20, 36);
        toggle.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { alternar(); }
        });
        root.addView(toggle);

        Button refrescar = new Button(this);
        refrescar.setText("Actualizar estado");
        refrescar.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { pintar(); }
        });
        root.addView(refrescar);

        Button abrirDev = new Button(this);
        abrirDev.setText("Abrir opciones de desarrollador");
        abrirDev.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { abrirAjustesDesarrollador(); }
        });
        root.addView(abrirDev);

        aviso = new TextView(this);
        aviso.setTextSize(13);
        aviso.setPadding(0, 40, 0, 0);
        root.addView(aviso);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }

    @Override
    protected void onResume() {
        super.onResume();
        pintar();
    }

    private void alternar() {
        ContentResolver cr = getContentResolver();
        if (!Guard.canWrite(cr)) {
            Toast.makeText(this, "Falta WRITE_SECURE_SETTINGS. Conéctalo por ADB una vez.", Toast.LENGTH_LONG).show();
            pintar();
            return;
        }

        String err;
        if (Guard.isProtected(cr)) {
            err = Guard.unprotect(cr);
            if (err == null) Toast.makeText(this, "🔓 Desarrollo y ADB ACTIVADOS", Toast.LENGTH_SHORT).show();
        } else {
            err = Guard.protect(cr);
            if (err == null) Toast.makeText(this, "🔒 Modo banco: todo DESACTIVADO", Toast.LENGTH_SHORT).show();
        }
        if (err != null) {
            Toast.makeText(this, err, Toast.LENGTH_LONG).show();
        }
        pintar();
    }

    private void pintar() {
        ContentResolver cr = getContentResolver();
        boolean ok = Guard.canWrite(cr);
        boolean protegido = Guard.isProtected(cr);

        estado.setText(Guard.estado(cr));

        if (protegido) {
            toggle.setText("🔓 ACTIVAR desarrollo + ADB");
            toggle.setBackgroundColor(Color.parseColor("#1B5E20"));
            toggle.setTextColor(Color.WHITE);
        } else {
            toggle.setText("🔒 DESACTIVAR todo (modo banco)");
            toggle.setBackgroundColor(Color.parseColor("#B00020"));
            toggle.setTextColor(Color.WHITE);
        }
        // Mantener habilitado para que muestre el mensaje de error si no hay permiso.
        toggle.setAlpha(ok ? 1.0f : 0.5f);

        String pkg = getPackageName();
        aviso.setText(ok
                ? "Permiso concedido. El botón y el tile de Ajustes rápidos funcionan sin PC.\n\n"
                  + "Tip: añade el tile 'Banco seguro / Dev activo' en Ajustes rápidos."
                : "SIN PERMISO (el toggle no puede cambiar ajustes globales).\n\nConecta el teléfono por ADB una vez y ejecuta:\n\n"
                  + "adb -s 38e4f772 shell pm grant " + pkg + " android.permission.WRITE_SECURE_SETTINGS\n\n"
                  + "Luego vuelve a abrir esta app.");
        aviso.setTextColor(ok ? Color.DKGRAY : Color.parseColor("#E65100"));
    }

    private void abrirAjustesDesarrollador() {
        try {
            startActivity(new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS));
        } catch (Exception e) {
            try {
                startActivity(new Intent(Settings.ACTION_SETTINGS));
            } catch (Exception ignored) {
                Toast.makeText(this, "No se pudo abrir Ajustes", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
