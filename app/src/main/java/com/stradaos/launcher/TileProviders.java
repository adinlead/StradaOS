package com.stradaos.launcher;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;

/**
 * Proveedores de teselas del selector (Ajustes → Mapa y clima → Avanzado → Fuente del mapa).
 *
 * Solo hay dos entradas fijas —«Predeterminada» (las fuentes clásicas del sistema: las ranuras 1..6 de LiveMapView,
 * con prueba automática) y «Personalizada» (URL propia)— más los complementos que el usuario importe con
 * {@link TilePlugins}. La app no trae ninguna fuente de teselas integrada.
 * Ver docs/tile/tile-source-plugin-config-format-v1.0.0.md.
 *
 * Un complemento no declara sistema de coordenadas: al elegirlo NO se toca «map_datum» (eso lo decide el ajuste
 * «Sistema de coordenadas de las teselas»; p. ej. la opción de Tencent para el eje Y en TMS). Su plantilla de URL usa
 * {z}/{x}/{y} y los {flag} de sus args, que {@link TilePlugins#buildUrl} sustituye una sola vez. Tanto los
 * complementos como «Personalizada» se vuelcan en la ranura 0 de LiveMapView; «auto» usa las ranuras del sistema.
 */
final class TileProviders {
    private TileProviders() { }

    static final class P {
        final String id, name, datumId;
        /** Complemento que respalda esta entrada, o null en las fijas (predeterminada / personalizada). */
        final TilePlugins.Plugin plugin;

        P(String id, String name, String datumId) {
            this.id = id; this.name = name; this.datumId = datumId;
            this.plugin = null;
        }

        P(TilePlugins.Plugin pl) {
            this.id = pl.id; this.name = null; this.datumId = null;
            this.plugin = pl;
        }
    }

    private static final ArrayList<P> LIST = new ArrayList<P>();
    static P[] ALL = new P[0];
    static String[] IDS = new String[0];
    private static Context app;
    private static boolean loaded;

    /** Arma la lista una sola vez (fijas + complementos importados) y pasa las claves viejas. */
    static synchronized void init(Context c) {
        if (c == null) return;
        app = c.getApplicationContext();
        if (loaded) return;
        loaded = true;
        reload(app);
        migrateKeys(app);
    }

    /** Vuelve a leer los complementos importados y rearma la lista (tras importar o quitar). */
    static synchronized void reload(Context c) {
        if (c != null) app = c.getApplicationContext();
        LIST.clear();
        LIST.add(new P("auto", "Predeterminada", "wgs84"));
        LIST.add(new P("custom", "Personalizada", "wgs84"));
        if (app != null) {
            List<TilePlugins.Plugin> ps = TilePlugins.load(app);
            for (TilePlugins.Plugin pl : ps) {
                if (TilePlugins.reservedId(pl.id)) continue;   // no puede pisar una entrada fija
                LIST.add(new P(pl));
            }
        }
        ALL = LIST.toArray(new P[LIST.size()]);
        IDS = new String[ALL.length];
        for (int i = 0; i < ALL.length; i++) IDS[i] = ALL[i].id;
    }

    /** 2.57 → complementos: las claves viejas «mapkeys_<id>» (varias por ';') pasan al arg tks (la primera). */
    private static void migrateKeys(Context c) {
        SharedPreferences sp = c.getSharedPreferences("launcher", 0);
        SharedPreferences.Editor e = null;
        for (P p : ALL) {
            if (p.plugin == null || !p.id.startsWith("tianditu")) continue;
            String nk = TilePlugins.prefKey(p.id, "tks");
            if (sp.contains(nk)) continue;
            String old = sp.getString("mapkeys_" + p.id, "").trim();
            if (old.length() == 0) continue;
            String first = old.split(";")[0].trim();
            if (first.length() == 0) continue;
            if (e == null) e = sp.edit();
            e.putString(nk, first);
        }
        if (e != null) e.apply();
    }

    /** Nombre para mostrar (las fijas se traducen; los complementos traen su texto tal cual en el archivo). */
    static String nameOf(P p) {
        return p.plugin != null ? TilePlugins.displayName(p.plugin) : I18n.t(p.name);
    }

    /** Descripción para la lista de fuentes (debajo del nombre): fijas traducidas; complementos, su description tal cual. */
    static String descOf(P p) {
        if (p.plugin != null) return TilePlugins.displayDescription(p.plugin);
        return I18n.t("auto".equals(p.id) ? "Usa las fuentes del sistema (OSM y otras)" : "Tu propia URL con {z}/{x}/{y}");
    }

    /** ¿Se puede elegir? Un complemento con minSchemaVersion mayor que el formato de la app queda bloqueado. */
    static boolean selectable(P p) {
        return p.plugin == null || p.plugin.compatible();
    }

    static int indexOf(String id) {
        for (int i = 0; i < IDS.length; i++) if (IDS[i].equals(id)) return i;
        return 0;   // auto por defecto
    }

    static P byId(String id) { return ALL[indexOf(id)]; }
}
