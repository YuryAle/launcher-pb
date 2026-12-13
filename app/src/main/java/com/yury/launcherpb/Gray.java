package com.yury.launcherpb;

import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.Context;
import android.content.pm.PackageManager;
import android.provider.Settings;

/** Liga e desliga a escala de cinza do sistema (a mesma de Acessibilidade > Correção de cor). */
final class Gray {
    private static final String ATIVO = "accessibility_display_daltonizer_enabled";
    private static final String MODO = "accessibility_display_daltonizer";
    private static final int MONOCROMIA = 0; // escala de cinza

    static final String PERMISSAO = "android.permission.WRITE_SECURE_SETTINGS";

    private Gray() {}

    static boolean temPermissao(Context c) {
        return c.checkSelfPermission(PERMISSAO) == PackageManager.PERMISSION_GRANTED;
    }

    static boolean servicoAtivo(Context c) {
        String ativos = Settings.Secure.getString(c.getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if (ativos == null) return false;
        ComponentName meu = new ComponentName(c, ColorService.class);
        for (String s : ativos.split(":")) {
            ComponentName cn = ComponentName.unflattenFromString(s);
            if (meu.equals(cn)) return true;
        }
        return false;
    }

    /**
     * Com a permissão especial, o próprio app liga o serviço de acessibilidade,
     * sem passar pela tela de "configuração restrita".
     */
    static boolean ativarServicoSozinho(Context c) {
        if (!temPermissao(c) || servicoAtivo(c)) return servicoAtivo(c);
        try {
            ContentResolver r = c.getContentResolver();
            String meu = new ComponentName(c, ColorService.class).flattenToString();
            String atual = Settings.Secure.getString(r, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            String novo = (atual == null || atual.isEmpty()) ? meu : atual + ":" + meu;
            Settings.Secure.putString(r, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, novo);
            Settings.Secure.putInt(r, Settings.Secure.ACCESSIBILITY_ENABLED, 1);
        } catch (Exception ignored) {
        }
        return servicoAtivo(c);
    }

    /** cinza = true deixa a tela em preto e branco; false volta às cores. */
    static void definir(Context c, boolean cinza) {
        if (!temPermissao(c)) return;
        ContentResolver r = c.getContentResolver();
        try {
            if (cinza) {
                if (Settings.Secure.getInt(r, MODO, -1) != MONOCROMIA) {
                    Settings.Secure.putInt(r, MODO, MONOCROMIA);
                }
                if (Settings.Secure.getInt(r, ATIVO, 0) != 1) {
                    Settings.Secure.putInt(r, ATIVO, 1);
                }
            } else if (Settings.Secure.getInt(r, ATIVO, 0) != 0) {
                Settings.Secure.putInt(r, ATIVO, 0);
            }
        } catch (Exception ignored) {
        }
    }

    /** Aplica a regra para um app: cinza, a não ser que esteja marcado como colorido. */
    static void aplicarPara(Context c, String pkg) {
        if (!Prefs.corPorAppLigada(c)) return;
        boolean colorido = pkg != null && Prefs.contem(c, Prefs.COLORIDOS, pkg);
        definir(c, !colorido);
    }
}
