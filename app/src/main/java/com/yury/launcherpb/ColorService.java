package com.yury.launcherpb;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.view.accessibility.AccessibilityEvent;
import android.view.inputmethod.InputMethodInfo;
import android.view.inputmethod.InputMethodManager;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Só observa QUAL app veio para a frente (nome do pacote).
 * Não lê textos da tela nem o que é digitado.
 */
public class ColorService extends AccessibilityService {

    private final Map<String, Boolean> lancavel = new HashMap<>();
    private final Set<String> ignorar = new HashSet<>();
    private final Set<String> telasIniciais = new HashSet<>();
    private String ultimo;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        ignorar.add("android");
        ignorar.add("com.android.systemui");
        ignorar.add("com.samsung.android.app.cocktailbarservice"); // painel lateral
        try {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            for (InputMethodInfo i : imm.getInputMethodList()) ignorar.add(i.getPackageName());
        } catch (Exception ignored) {}

        telasIniciais.add(getPackageName());
        Intent home = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME);
        for (ResolveInfo r : getPackageManager().queryIntentActivities(home, 0)) {
            telasIniciais.add(r.activityInfo.packageName);
        }
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent e) {
        if (e.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return;
        if (e.getPackageName() == null) return;
        String pkg = e.getPackageName().toString();
        if (ignorar.contains(pkg) || pkg.equals(ultimo)) return;

        if (telasIniciais.contains(pkg)) {
            ultimo = pkg;
            if (Prefs.corPorAppLigada(this)) Gray.definir(this, true);
            return;
        }
        if (!ehLancavel(pkg)) return; // pop-ups e janelas do sistema

        ultimo = pkg;
        Gray.aplicarPara(this, pkg);
    }

    private boolean ehLancavel(String pkg) {
        Boolean b = lancavel.get(pkg);
        if (b == null) {
            PackageManager pm = getPackageManager();
            b = pm.getLaunchIntentForPackage(pkg) != null;
            lancavel.put(pkg, b);
        }
        return b;
    }

    /** Chamado pelo launcher quando você muda a cor de um app. */
    static void esquecerUltimo() {
        // o próximo evento sempre reaplica a regra
        if (instancia != null) instancia.ultimo = null;
    }

    private static ColorService instancia;

    @Override
    public void onCreate() {
        super.onCreate();
        instancia = this;
    }

    @Override
    public void onDestroy() {
        instancia = null;
        super.onDestroy();
    }

    @Override
    public void onInterrupt() {}
}
