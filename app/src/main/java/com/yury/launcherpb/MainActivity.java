package com.yury.launcherpb;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.AlarmClock;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.LinearLayout;
import android.widget.TextClock;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** Tela inicial: hora, data e no máximo 8 apps em texto. */
public class MainActivity extends Activity {

    private LinearLayout listaFavoritos;
    private GestureDetector gestos;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout raiz = new LinearLayout(this);
        raiz.setOrientation(LinearLayout.VERTICAL);
        int m = Ui.dp(this, 32);
        raiz.setPadding(m, Ui.dp(this, 56), m, Ui.dp(this, 28));

        TextClock hora = new TextClock(this);
        hora.setFormat24Hour("HH:mm");
        hora.setFormat12Hour("HH:mm");
        hora.setTextSize(72);
        hora.setTextColor(Ui.BRANCO);
        hora.setTypeface(android.graphics.Typeface.create("sans-serif-thin",
                android.graphics.Typeface.NORMAL));
        hora.setOnClickListener(v -> abrirSeguro(new Intent(AlarmClock.ACTION_SHOW_ALARMS)));
        raiz.addView(hora);

        TextClock data = new TextClock(this);
        data.setFormat24Hour("EEEE, d 'de' MMMM");
        data.setFormat12Hour("EEEE, d 'de' MMMM");
        data.setTextSize(16);
        data.setTextColor(Ui.CINZA);
        raiz.addView(data);

        View espaco = new View(this);
        raiz.addView(espaco, new LinearLayout.LayoutParams(1, 0, 1f));

        listaFavoritos = new LinearLayout(this);
        listaFavoritos.setOrientation(LinearLayout.VERTICAL);
        raiz.addView(listaFavoritos);

        View espaco2 = new View(this);
        raiz.addView(espaco2, new LinearLayout.LayoutParams(1, 0, 0.6f));

        // botão central: todos os apps
        TextView botaoApps = Ui.texto(this, "apps", 16, Ui.BRANCO);
        botaoApps.setGravity(Gravity.CENTER);
        int ph = Ui.dp(this, 36), pv = Ui.dp(this, 12);
        botaoApps.setPadding(ph, pv, ph, pv);
        android.graphics.drawable.GradientDrawable borda = new android.graphics.drawable.GradientDrawable();
        borda.setStroke(Ui.dp(this, 1), Ui.CINZA);
        borda.setCornerRadius(Ui.dp(this, 100));
        botaoApps.setBackground(borda);
        botaoApps.setOnClickListener(v -> abrirTodosApps());
        botaoApps.setOnLongClickListener(v -> {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        });
        LinearLayout.LayoutParams lpBotao = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lpBotao.gravity = Gravity.CENTER_HORIZONTAL;
        lpBotao.bottomMargin = Ui.dp(this, 12);
        raiz.addView(botaoApps, lpBotao);

        // segurar num espaço vazio = configurações
        raiz.setOnLongClickListener(v -> {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        });

        gestos = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onFling(MotionEvent e1, MotionEvent e2, float vx, float vy) {
                if (e1 == null) return false;
                float dy = e2.getY() - e1.getY();
                if (Math.abs(dy) < Ui.dp(MainActivity.this, 80) || Math.abs(vy) < Math.abs(vx)) {
                    return false;
                }
                if (dy < 0) return false; // deslizar pra cima não faz nada
                abrirNotificacoes();
                return true;
            }
        });

        setContentView(raiz);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (gestos.onTouchEvent(ev)) {
            MotionEvent cancel = MotionEvent.obtain(ev);
            cancel.setAction(MotionEvent.ACTION_CANCEL);
            super.dispatchTouchEvent(cancel);
            cancel.recycle();
            return true;
        }
        return super.dispatchTouchEvent(ev);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (Prefs.corPorAppLigada(this)) {
            Gray.ativarServicoSozinho(this);
            Gray.definir(this, true);
        }
        montarFavoritos();
        esconderBarra();
    }

    private void montarFavoritos() {
        listaFavoritos.removeAllViews();
        List<String> favs = Prefs.favoritos(this);
        List<String> validos = new ArrayList<>();
        for (String pkg : favs) {
            String nome = Apps.nome(this, pkg);
            if (nome == null) continue; // desinstalado
            validos.add(pkg);
            TextView t = Ui.texto(this, nome.toLowerCase(), 28, Ui.BRANCO);
            t.setPadding(0, Ui.dp(this, 10), 0, Ui.dp(this, 10));
            t.setOnClickListener(v -> Apps.abrir(this, pkg));
            t.setOnLongClickListener(v -> {
                Ui.menuDoApp(this, pkg, nome, this::montarFavoritos);
                return true;
            });
            listaFavoritos.addView(t);
        }
        if (validos.size() != favs.size()) Prefs.salvarFavoritos(this, validos);
        if (validos.isEmpty()) {
            TextView t = Ui.texto(this,
                    "segure o dedo num app da lista para colocá-lo aqui", 15, Ui.CINZA);
            listaFavoritos.addView(t);
        }
    }

    /** Esconde a barra de notificações na tela inicial (deslize de cima para ver). */
    private void esconderBarra() {
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController c = getWindow().getInsetsController();
            if (c != null) {
                c.hide(WindowInsets.Type.statusBars());
                c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        }
    }

    @Override
    public void onWindowFocusChanged(boolean foco) {
        super.onWindowFocusChanged(foco);
        if (foco) esconderBarra();
    }

    private void abrirTodosApps() {
        startActivity(new Intent(this, AppsActivity.class));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    @SuppressWarnings("JavaReflectionMemberAccess")
    private void abrirNotificacoes() {
        try {
            Object sb = getSystemService("statusbar");
            Class.forName("android.app.StatusBarManager")
                    .getMethod("expandNotificationsPanel").invoke(sb);
        } catch (Exception ignored) {
        }
    }

    private void abrirSeguro(Intent i) {
        try {
            startActivity(i);
        } catch (Exception ignored) {
        }
    }

    @Override
    public void onBackPressed() {
        // tela inicial: voltar não faz nada
    }
}
