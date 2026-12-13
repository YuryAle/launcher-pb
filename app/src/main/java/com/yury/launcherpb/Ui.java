package com.yury.launcherpb;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.provider.Settings;
import android.util.TypedValue;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

final class Ui {
    static final int BRANCO = Color.WHITE;
    static final int CINZA = 0xFF8A8A8A;
    static final int CINZA_ESCURO = 0xFF3A3A3A;

    private Ui() {}

    static int dp(Context c, float v) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                c.getResources().getDisplayMetrics()));
    }

    static TextView texto(Context c, String s, float sp, int cor) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(cor);
        t.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        return t;
    }

    /** Menu de segurar o dedo num app. */
    static void menuDoApp(Activity a, String pkg, String nome, Runnable aoMudar) {
        boolean fav = Prefs.ehFavorito(a, pkg);
        boolean colorido = Prefs.contem(a, Prefs.COLORIDOS, pkg);
        boolean oculto = Prefs.contem(a, Prefs.OCULTOS, pkg);

        List<String> itens = new ArrayList<>();
        List<Runnable> acoes = new ArrayList<>();

        itens.add(colorido ? "Abrir em preto e branco" : "Abrir colorido");
        acoes.add(() -> {
            Prefs.alternar(a, Prefs.COLORIDOS, pkg);
            ColorService.esquecerUltimo();
            Toast.makeText(a, nome + (colorido ? ": preto e branco" : ": colorido"),
                    Toast.LENGTH_SHORT).show();
        });

        itens.add(fav ? "Tirar da tela inicial" : "Colocar na tela inicial");
        acoes.add(() -> {
            if (!Prefs.alternarFavorito(a, pkg)) {
                Toast.makeText(a, "A tela inicial já tem " + Prefs.MAX_FAVORITOS
                        + " apps. Tire um antes.", Toast.LENGTH_LONG).show();
            }
        });

        if (fav && Prefs.favoritos(a).indexOf(pkg) > 0) {
            itens.add("Mover para cima");
            acoes.add(() -> Prefs.subirFavorito(a, pkg));
        }

        boolean outro = Prefs.contem(a, Prefs.OUTROS, pkg);
        itens.add(outro ? "Mover para a lista principal" : "Mover para outros apps");
        acoes.add(() -> Prefs.alternar(a, Prefs.OUTROS, pkg));

        itens.add(oculto ? "Mostrar na lista de apps" : "Esconder da lista de apps");
        acoes.add(() -> Prefs.alternar(a, Prefs.OCULTOS, pkg));

        itens.add("Informações do app");
        acoes.add(() -> a.startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:" + pkg))));

        itens.add("Desinstalar");
        acoes.add(() -> a.startActivity(new Intent(Intent.ACTION_DELETE,
                Uri.parse("package:" + pkg))));

        new AlertDialog.Builder(a)
                .setTitle(nome)
                .setItems(itens.toArray(new String[0]), (d, w) -> {
                    acoes.get(w).run();
                    if (aoMudar != null) aoMudar.run();
                })
                .show();
    }
}
