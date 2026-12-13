package com.yury.launcherpb;

import android.app.Activity;
import android.content.Intent;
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
import android.widget.Toast;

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
    private boolean modoOutros;
    private TextView rodape;
    private static final int PEDIDO_OUTROS = 1;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        int m = Ui.dp(this, 28);
        modoOutros = getIntent().getBooleanExtra("outros", false);

        LinearLayout raiz = new LinearLayout(this);
        raiz.setOrientation(LinearLayout.VERTICAL);
        raiz.setPadding(m, Ui.dp(this, 40), m, 0);
        // o foco fica na tela, não na busca: o teclado só abre se você tocar em "buscar"
        raiz.setFocusableInTouchMode(true);

        busca = new EditText(this);
        busca.setHint(modoOutros ? "outros apps" : "buscar");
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
        // no fim da lista principal: entrada para "outros apps"
        rodape = Ui.texto(this, "", 17, Ui.CINZA);
        rodape.setPadding(0, Ui.dp(this, 24), 0, Ui.dp(this, 12));
        if (!modoOutros) lista.addFooterView(rodape, null, true);

        adaptador = new Adaptador();
        lista.setAdapter(adaptador);
        raiz.addView(lista, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        lista.setOnItemClickListener((p, v, pos, id) -> {
            if (pos < visiveis.size()) abrir(visiveis.get(pos));
            else abrirOutros();
        });
        lista.setOnItemLongClickListener((p, v, pos, id) -> {
            if (pos >= visiveis.size()) return false;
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

    private Set<String> outros;

    private void recarregar() {
        todos.clear();
        Set<String> ocultos = Prefs.conjunto(this, Prefs.OCULTOS);
        outros = Prefs.conjunto(this, Prefs.OUTROS);
        for (Apps.App a : Apps.todos(this)) {
            if (!ocultos.contains(a.pkg)) todos.add(a);
        }
        coloridos = Prefs.conjunto(this, Prefs.COLORIDOS);
        filtrar();
    }

    private void filtrar() {
        String q = Apps.normalizar(busca.getText().toString().trim());
        visiveis.clear();
        int qtdOutros = 0;
        for (Apps.App a : todos) {
            boolean ehOutro = outros.contains(a.pkg);
            if (ehOutro) qtdOutros++;
            if (!q.isEmpty()) {
                // buscando: procura em tudo
                if (a.busca.contains(q)) visiveis.add(a);
            } else if (ehOutro == modoOutros) {
                visiveis.add(a);
            }
        }
        if (!modoOutros) {
            boolean mostrar = q.isEmpty() && qtdOutros > 0;
            rodape.setText(mostrar ? "outros apps (" + qtdOutros + ")  ›" : "");
            rodape.setVisibility(mostrar ? View.VISIBLE : View.GONE);
        }
        if (modoOutros && visiveis.isEmpty() && q.isEmpty()) {
            Toast.makeText(this, "Nenhum app aqui. Segure num app da lista e escolha "
                    + "\"Mover para outros apps\".", Toast.LENGTH_LONG).show();
        }
        adaptador.notifyDataSetChanged();
    }

    private void abrirOutros() {
        Intent i = new Intent(this, AppsActivity.class).putExtra("outros", true);
        startActivityForResult(i, PEDIDO_OUTROS);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    @Override
    protected void onActivityResult(int pedido, int resultado, Intent dados) {
        super.onActivityResult(pedido, resultado, dados);
        // abriu um app lá dentro: fecha esta lista também
        if (pedido == PEDIDO_OUTROS && resultado == RESULT_OK) finish();
    }

    private void abrir(Apps.App app) {
        if (Apps.abrir(this, app.pkg)) {
            setResult(RESULT_OK);
            finish();
        }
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
