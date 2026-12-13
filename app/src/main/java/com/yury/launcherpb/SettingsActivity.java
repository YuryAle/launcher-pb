package com.yury.launcherpb;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class SettingsActivity extends Activity {

    static final String COMANDO = "pm grant com.yury.launcherpb android.permission.WRITE_SECURE_SETTINGS";

    private LinearLayout corpo;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        ScrollView sv = new ScrollView(this);
        corpo = new LinearLayout(this);
        corpo.setOrientation(LinearLayout.VERTICAL);
        int m = Ui.dp(this, 28);
        corpo.setPadding(m, Ui.dp(this, 40), m, Ui.dp(this, 40));
        sv.addView(corpo);
        setContentView(sv);
    }

    @Override
    protected void onResume() {
        super.onResume();
        montar();
    }

    private void montar() {
        corpo.removeAllViews();
        titulo("configurações");

        // ---------- cor por app ----------
        secao("cor por app");
        Switch chave = new Switch(this);
        chave.setText("Escala de cinza automática");
        chave.setTextColor(Ui.BRANCO);
        chave.setTextSize(17);
        chave.setChecked(Prefs.corPorAppLigada(this));
        chave.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 8));
        chave.setOnCheckedChangeListener((v, ligado) -> {
            Prefs.setCorPorAppLigada(this, ligado);
            Gray.definir(this, ligado);
            montar();
        });
        corpo.addView(chave);
        paragrafo("Tudo fica em preto e branco, menos os apps que você marcar como coloridos "
                + "(segure o dedo no app → \"Abrir colorido\"). Eles aparecem com ◐ na lista.");

        boolean perm = Gray.temPermissao(this);
        if (perm && Prefs.corPorAppLigada(this)) Gray.ativarServicoSozinho(this);
        boolean serv = Gray.servicoAtivo(this);
        status("1. Permissão especial", perm);
        if (!perm) {
            paragrafo("Precisa ser liberada uma vez só. Escolha um jeito:\n\n"
                    + "PELO PC: ative a Depuração USB, ligue o cabo e rode:\n"
                    + "adb shell " + COMANDO + "\n\n"
                    + "SÓ PELO CELULAR: instale o Shizuku e o aShell (gratuitos, na Play Store), "
                    + "inicie o Shizuku por Depuração sem fio, abra o aShell e cole o comando "
                    + "copiado abaixo.");
            botao("Copiar comando", () -> {
                ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
                cm.setPrimaryClip(ClipData.newPlainText("comando", COMANDO));
                Toast.makeText(this, "Comando copiado", Toast.LENGTH_SHORT).show();
            });
        }

        status("2. Serviço de acessibilidade", serv);
        if (!serv && !perm) {
            paragrafo("Libere a permissão do passo 1 que este serviço liga sozinho. Ou, se preferir, "
                    + "ative à mão:\n\n"
                    + "Em Acessibilidade > Apps instalados, ative \"Launcher PB – cor por app\". "
                    + "Ele só vê o nome do app aberto, não lê a tela.\n\n"
                    + "Se aparecer \"configuração restrita\": abra Informações do app, toque nos "
                    + "⋮ no canto e escolha \"Permitir configurações restritas\". Depois tente de novo.");
            botao("Abrir Acessibilidade",
                    () -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
            botao("Abrir informações do app",
                    () -> startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.parse("package:" + getPackageName()))));
        }

        // ---------- tela inicial ----------
        secao("tela inicial");
        botao("Definir como tela inicial padrão",
                () -> startActivity(new Intent(Settings.ACTION_HOME_SETTINGS)));
        botao("Apps escondidos", this::mostrarOcultos);

        // ---------- ajuda ----------
        secao("como usar");
        paragrafo("• Botão apps: todos os apps\n"
                + "• Segure o botão apps: esta tela\n"
                + "• Deslize para baixo: notificações\n"
                + "• Toque na hora: alarmes\n"
                + "• Segure num app: colorido, tela inicial, outros apps, esconder\n"
                + "• Apps pouco usados: mova para \"outros apps\", no fim da lista\n"
                + "• Segure num espaço vazio: esta tela\n"
                + "• No máximo " + Prefs.MAX_FAVORITOS + " apps na tela inicial, de propósito");
    }

    private void mostrarOcultos() {
        List<String> pkgs = new ArrayList<>(Prefs.conjunto(this, Prefs.OCULTOS));
        List<String> nomes = new ArrayList<>();
        List<String> validos = new ArrayList<>();
        for (String p : pkgs) {
            String n = Apps.nome(this, p);
            if (n != null) {
                nomes.add(n);
                validos.add(p);
            }
        }
        if (validos.isEmpty()) {
            Toast.makeText(this, "Nenhum app escondido", Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Toque para mostrar de novo")
                .setItems(nomes.toArray(new String[0]), (d, w) -> {
                    Prefs.remover(this, Prefs.OCULTOS, validos.get(w));
                    Toast.makeText(this, nomes.get(w) + " voltou para a lista",
                            Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    // ---------- peças de interface ----------

    private void titulo(String s) {
        TextView t = Ui.texto(this, s, 34, Ui.BRANCO);
        t.setPadding(0, 0, 0, Ui.dp(this, 12));
        corpo.addView(t);
    }

    private void secao(String s) {
        TextView t = Ui.texto(this, s.toUpperCase(), 12, Ui.CINZA);
        t.setLetterSpacing(0.15f);
        t.setPadding(0, Ui.dp(this, 28), 0, Ui.dp(this, 6));
        corpo.addView(t);
    }

    private void paragrafo(String s) {
        TextView t = Ui.texto(this, s, 15, Ui.CINZA);
        t.setTextIsSelectable(true);
        t.setLineSpacing(0, 1.2f);
        t.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 8));
        corpo.addView(t);
    }

    private void status(String s, boolean ok) {
        TextView t = Ui.texto(this, (ok ? "✓  " : "✗  ") + s, 17, ok ? Ui.BRANCO : Ui.CINZA);
        t.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 2));
        corpo.addView(t);
    }

    private void botao(String s, Runnable acao) {
        TextView t = Ui.texto(this, s, 16, Ui.BRANCO);
        t.setGravity(Gravity.CENTER);
        int p = Ui.dp(this, 12);
        t.setPadding(p, p, p, p);
        GradientDrawable borda = new GradientDrawable();
        borda.setStroke(Ui.dp(this, 1), Ui.CINZA_ESCURO);
        borda.setCornerRadius(Ui.dp(this, 6));
        t.setBackground(borda);
        t.setOnClickListener(v -> {
            try {
                acao.run();
            } catch (Exception e) {
                Toast.makeText(this, "Não foi possível abrir", Toast.LENGTH_SHORT).show();
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(this, 8);
        corpo.addView(t, lp);
    }
}
