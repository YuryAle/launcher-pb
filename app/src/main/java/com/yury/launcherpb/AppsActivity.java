package com.yury.launcherpb;

import android.app.Activity;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Lista de todos os apps, só texto, com busca. */
public class AppsActivity extends Activity {

    private final List<Apps.App> todos = new ArrayList<>();
    private final List<Apps.App> visiveis = new ArrayList<>();
    private Set<String> coloridos;
    private EditText busca;
    private Adaptador adaptador;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        int m = Ui.dp(this, 28);

        LinearLayout raiz = new LinearLayout(this);
        raiz.setOrientation(LinearLayout.VERTICAL);
        raiz.setPadding(m, Ui.dp(this, 40), m, 0);
        // o foco fica na tela, não na busca: o teclado só abre se você tocar em "buscar"
        raiz.setFocusableInTouchMode(true);

        busca = new EditText(this);
        busca.setHint("buscar");
        busca.setHintTextColor(Ui.CINZA_ESCURO);
        busca.setTextColor(Ui.BRANCO);
        busca.setTextSize(22);
        busca.setBackground(null);
        busca.setSingleLine(true);
        busca.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        busca.setImeOptions(EditorInfo.IME_ACTION_GO);
        raiz.addView(busca);

        View linha = new View(this);
        linha.setBackgroundColor(Ui.CINZA_ESCURO);
        raiz.addView(linha, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 1)));

        ListView lista = new ListView(this);
        lista.setDivider(null);
        lista.setVerticalScrollBarEnabled(false);
        lista.setPadding(0, Ui.dp(this, 8), 0, Ui.dp(this, 24));
        lista.setClipToPadding(false);
        adaptador = new Adaptador();
        lista.setAdapter(adaptador);
        raiz.addView(lista, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        lista.setOnItemClickListener((p, v, pos, id) -> abrir(visiveis.get(pos)));
        lista.setOnItemLongClickListener((p, v, pos, id) -> {
            Apps.App app = visiveis.get(pos);
            Ui.menuDoApp(this, app.pkg, app.nome, this::recarregar);
            return true;
        });

        busca.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b2, int c) {}
            public void onTextChanged(CharSequence s, int a, int b2, int c) {}
            public void afterTextChanged(Editable e) { filtrar(); }
        });
        busca.setOnEditorActionListener((v, acao, ev) -> {
            boolean enter = acao == EditorInfo.IME_ACTION_GO
                    || (ev != null && ev.getKeyCode() == KeyEvent.KEYCODE_ENTER);
            if (enter && !visiveis.isEmpty()) {
                abrir(visiveis.get(0));
                return true;
            }
            return false;
        });

        setContentView(raiz);
    }

    @Override
    protected void onResume() {
        super.onResume();
        recarregar();
        busca.clearFocus();
    }

    private void recarregar() {
        todos.clear();
        Set<String> ocultos = Prefs.conjunto(this, Prefs.OCULTOS);
        for (Apps.App a : Apps.todos(this)) {
            if (!ocultos.contains(a.pkg)) todos.add(a);
        }
        coloridos = Prefs.conjunto(this, Prefs.COLORIDOS);
        filtrar();
    }

    private void filtrar() {
        String q = Apps.normalizar(busca.getText().toString().trim());
        visiveis.clear();
        for (Apps.App a : todos) {
            if (q.isEmpty() || a.busca.contains(q)) visiveis.add(a);
        }
        adaptador.notifyDataSetChanged();
    }

    private void abrir(Apps.App app) {
        if (Apps.abrir(this, app.pkg)) finish();
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private class Adaptador extends BaseAdapter {
        public int getCount() { return visiveis.size(); }
        public Object getItem(int i) { return visiveis.get(i); }
        public long getItemId(int i) { return i; }

        public View getView(int i, View reaproveitar, ViewGroup pai) {
            TextView t = reaproveitar instanceof TextView ? (TextView) reaproveitar
                    : Ui.texto(AppsActivity.this, "", 21, Ui.BRANCO);
            t.setPadding(0, Ui.dp(AppsActivity.this, 11), 0, Ui.dp(AppsActivity.this, 11));
            Apps.App a = visiveis.get(i);
            String nome = a.nome.toLowerCase();
            t.setText(coloridos.contains(a.pkg) ? nome + "   ◐" : nome);
            return t;
        }
    }
}
