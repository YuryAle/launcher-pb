package com.yury.launcherpb;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.widget.Toast;

import java.text.Collator;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

final class Apps {
    static final class App {
        final String nome;
        final String pkg;
        final String busca;

        App(String nome, String pkg) {
            this.nome = nome;
            this.pkg = pkg;
            this.busca = normalizar(nome);
        }
    }

    private Apps() {}

    static List<App> todos(Context c) {
        PackageManager pm = c.getPackageManager();
        Intent i = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> lista = pm.queryIntentActivities(i, 0);
        Set<String> vistos = new HashSet<>();
        List<App> out = new ArrayList<>();
        for (ResolveInfo r : lista) {
            String pkg = r.activityInfo.packageName;
            if (pkg.equals(c.getPackageName()) || !vistos.add(pkg)) continue;
            out.add(new App(r.loadLabel(pm).toString(), pkg));
        }
        Collator col = Collator.getInstance(new Locale("pt", "BR"));
        col.setStrength(Collator.PRIMARY);
        out.sort((a, b) -> col.compare(a.nome, b.nome));
        return out;
    }

    /** Nome do app, ou null se ele foi desinstalado. */
    static String nome(Context c, String pkg) {
        try {
            PackageManager pm = c.getPackageManager();
            ApplicationInfo ai = pm.getApplicationInfo(pkg, 0);
            return pm.getApplicationLabel(ai).toString();
        } catch (PackageManager.NameNotFoundException e) {
            return null;
        }
    }

    static boolean abrir(Context c, String pkg) {
        Intent i = c.getPackageManager().getLaunchIntentForPackage(pkg);
        if (i == null) {
            Toast.makeText(c, "Não foi possível abrir", Toast.LENGTH_SHORT).show();
            return false;
        }
        // já ajusta a cor antes de abrir, pra não piscar
        Gray.aplicarPara(c, pkg);
        ColorService.esquecerUltimo();
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
        c.startActivity(i);
        return true;
    }

    static String normalizar(String s) {
        String n = Normalizer.normalize(s, Normalizer.Form.NFD);
        return n.replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }
}
