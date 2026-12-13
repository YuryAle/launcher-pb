package com.yury.launcherpb;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.provider.MediaStore;
import android.provider.Telephony;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Tudo que o launcher guarda: favoritos, apps coloridos e apps ocultos. */
final class Prefs {
    static final String COLORIDOS = "coloridos";
    static final String OCULTOS = "ocultos";
    static final String OUTROS = "outros";
    static final int MAX_FAVORITOS = 8;

    private Prefs() {}

    private static SharedPreferences p(Context c) {
        return c.getSharedPreferences("pb", Context.MODE_PRIVATE);
    }

    // ---------- favoritos (tela inicial) ----------

    static List<String> favoritos(Context c) {
        SharedPreferences p = p(c);
        if (!p.contains("favs")) {
            List<String> padrao = favoritosPadrao(c);
            salvarFavoritos(c, padrao);
            return padrao;
        }
        List<String> out = new ArrayList<>();
        for (String s : p.getString("favs", "").split("\n")) {
            if (!s.isEmpty()) out.add(s);
        }
        return out;
    }

    static void salvarFavoritos(Context c, List<String> lista) {
        p(c).edit().putString("favs", String.join("\n", lista)).apply();
    }

    static boolean ehFavorito(Context c, String pkg) {
        return favoritos(c).contains(pkg);
    }

    /** Adiciona ou remove. Retorna false se a tela inicial já estiver cheia. */
    static boolean alternarFavorito(Context c, String pkg) {
        List<String> l = favoritos(c);
        if (l.contains(pkg)) {
            l.remove(pkg);
        } else {
            if (l.size() >= MAX_FAVORITOS) return false;
            l.add(pkg);
        }
        salvarFavoritos(c, l);
        return true;
    }

    static void subirFavorito(Context c, String pkg) {
        List<String> l = favoritos(c);
        int i = l.indexOf(pkg);
        if (i > 0) {
            l.remove(i);
            l.add(i - 1, pkg);
            salvarFavoritos(c, l);
        }
    }

    /** Primeira vez: telefone, mensagens, câmera e WhatsApp (se existirem). */
    private static List<String> favoritosPadrao(Context c) {
        List<String> l = new ArrayList<>();
        PackageManager pm = c.getPackageManager();
        adicionarSeLancavel(pm, l, pacotePara(pm, new Intent(Intent.ACTION_DIAL)));
        try {
            adicionarSeLancavel(pm, l, Telephony.Sms.getDefaultSmsPackage(c));
        } catch (Exception ignored) {}
        adicionarSeLancavel(pm, l, "com.whatsapp");
        adicionarSeLancavel(pm, l, pacotePara(pm, new Intent(MediaStore.ACTION_IMAGE_CAPTURE)));
        return l;
    }

    private static String pacotePara(PackageManager pm, Intent i) {
        ResolveInfo r = pm.resolveActivity(i, PackageManager.MATCH_DEFAULT_ONLY);
        return r == null || r.activityInfo == null ? null : r.activityInfo.packageName;
    }

    private static void adicionarSeLancavel(PackageManager pm, List<String> l, String pkg) {
        if (pkg == null || l.contains(pkg)) return;
        if (pm.getLaunchIntentForPackage(pkg) != null) l.add(pkg);
    }

    // ---------- conjuntos (coloridos / ocultos) ----------

    static Set<String> conjunto(Context c, String chave) {
        return new HashSet<>(p(c).getStringSet(chave, new HashSet<>()));
    }

    static boolean contem(Context c, String chave, String pkg) {
        return conjunto(c, chave).contains(pkg);
    }

    static void alternar(Context c, String chave, String pkg) {
        Set<String> s = conjunto(c, chave);
        if (!s.remove(pkg)) s.add(pkg);
        p(c).edit().putStringSet(chave, s).apply();
    }

    static void remover(Context c, String chave, String pkg) {
        Set<String> s = conjunto(c, chave);
        if (s.remove(pkg)) p(c).edit().putStringSet(chave, s).apply();
    }

    // ---------- liga/desliga a cor por app ----------

    static boolean corPorAppLigada(Context c) {
        return p(c).getBoolean("cor_por_app", true);
    }

    static void setCorPorAppLigada(Context c, boolean v) {
        p(c).edit().putBoolean("cor_por_app", v).apply();
    }
}
