package com.stradaos.launcher;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/**
 * Complementos de fuentes de teselas (规范 «瓦片源插件配置格式 v1.0.0», ver docs/tile/tile-source-plugin-config-format-v1.0.0.md).
 *
 * Un archivo .json es una lista de complementos. Cada uno trae su cabecera (id, schemaVersion,
 * minSchemaVersion, version…), su nombre, la plantilla de URL y sus args (input / env / select) para que el
 * usuario los rellene en Ajustes → Mapa → Avanzado → Fuente del mapa.
 *
 * - La app no trae ninguna fuente integrada: todo lo que hay aquí lo importa el usuario.
 * - Los textos (name, description, placeholder, alert y nombres de opción) son cadenas tal cual: la app no los
 *   traduce ni busca por idioma (para otro idioma se importa otro archivo traducido).
 * - Importados: se guardan tal cual (con sus campos desconocidos) en files/tileplugins_importados.json; un id repetido
 *   reemplaza al anterior.
 * - Compatibilidad: solo se mira minSchemaVersion &gt; {@link #SCHEMA_VERSION} (el complemento se ve, pero no se puede
 *   elegir); «version» es solo informativo. Los campos y tipos de arg desconocidos se ignoran sin fallar.
 * - La corrección de coordenadas NO va en el complemento: la decide el ajuste «Sistema de coordenadas de las teselas»
 *   (p. ej. la opción de Tencent invierte el eje Y de sus teselas; la plantilla usa {x} {y} {z} normales).
 * - «coordinateSystem» (opcional): id de un sistema de la app (wgs84 / gcj02 / tencent / bd09, ver {@link Datums}).
 *   Al aplicar el complemento se usa su sistema si la app lo conoce; si falta o no se conoce, el ajuste actual queda
 *   como estaba.
 * - Marcadores: {x} {y} {z} se cambian por tesela en LiveMapView; los {flag} de los args se sustituyen aquí una vez
 *   y quedan fijos.
 */
final class TilePlugins {
    private TilePlugins() { }

    /** Versión de formato que entiende esta app (equivale al «schemaVersion» integrado). */
    static final int SCHEMA_VERSION = 100;

    private static final String IMPORTED_FILE = "tileplugins_importados.json";
    private static final String ARG_PREFIX = "tilearg_";

    /** Ids de las entradas fijas del selector (predeterminada y personalizada): un complemento no puede usarlos. */
    private static final String[] RESERVED_IDS = {"auto", "custom"};

    static final int T_INPUT = 0, T_ENV = 1, T_SELECT = 2;

    static final class Option {
        final String name, value;
        Option(String name, String value) { this.name = name; this.value = value; }
    }

    static final class Arg {
        final int type;
        final String flag, def, regex, envName;
        final boolean required;
        final String name, description, placeholder, alert;
        final Option[] options;
        Arg(int type, String flag, boolean required, String def, String regex, String envName,
            String name, String description, String placeholder, String alert, Option[] options) {
            this.type = type; this.flag = flag; this.required = required; this.def = def; this.regex = regex;
            this.envName = envName; this.name = name; this.description = description; this.placeholder = placeholder;
            this.alert = alert; this.options = options;
        }
    }

    static final class Plugin {
        final String id, version, author, homepage, license, coordinateSystem, url;
        final int schemaVersion, minSchemaVersion;
        final String name, description;
        final Arg[] args;
        final boolean imported;
        Plugin(String id, int schemaVersion, int minSchemaVersion, String version, String author, String homepage,
               String description, String license, String coordinateSystem, String name, String url, Arg[] args, boolean imported) {
            this.id = id; this.schemaVersion = schemaVersion; this.minSchemaVersion = minSchemaVersion;
            this.version = version; this.author = author; this.homepage = homepage; this.description = description;
            this.license = license; this.coordinateSystem = coordinateSystem; this.name = name; this.url = url;
            this.args = args; this.imported = imported;
        }
        /** ¿La app entiende el formato mínimo que pide el complemento? (la única puerta de compatibilidad) */
        boolean compatible() { return minSchemaVersion <= SCHEMA_VERSION; }
    }

    static final class Result {
        int count;
        String error;
    }

    private static String appVersion = "";
    private static int importedLoaded;

    // ───────────────────────── carga (solo importados) ─────────────────────────

    /** Lee los complementos importados por el usuario (la app no trae ninguno integrado). */
    static ArrayList<Plugin> load(Context c) {
        importedLoaded = 0;
        appVersion = Updates.currentVersion(c);
        ArrayList<Plugin> out = new ArrayList<Plugin>();
        File f = importFile(c);
        if (f.isFile()) {
            try {
                String im = new String(readBytes(f), "UTF-8");
                ArrayList<Plugin> imp = new ArrayList<Plugin>();
                parseInto(im, true, imp);
                importedLoaded = imp.size();
                for (Plugin p : imp) putById(out, p);
            } catch (Throwable e) { Guard.log("Complementos de teselas: " + e); }
        }
        return out;
    }

    private static void parseInto(String json, boolean imported, List<Plugin> out) {
        try {
            JSONArray arr = new JSONArray(stripBom(json));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                Plugin p = parse(o, imported);
                if (p != null) putById(out, p);
            }
        } catch (Throwable e) { Guard.log("Complementos de teselas: " + e); }
    }

    private static void putById(List<Plugin> list, Plugin p) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).id.equals(p.id)) { list.set(i, p); return; }
        }
        list.add(p);
    }

    private static Plugin parse(JSONObject o, boolean imported) {
        String id = str(o, "id", "").trim();
        String url = str(o, "URL", "").trim();
        if (id.length() == 0 || url.length() == 0) return null;
        String name = text(o, "name").trim();
        if (name.length() == 0) name = id;
        ArrayList<Arg> as = new ArrayList<Arg>();
        HashSet<String> flags = new HashSet<String>();
        JSONArray ja = o.optJSONArray("args");
        if (ja != null) {
            for (int i = 0; i < ja.length(); i++) {
                JSONObject ao = ja.optJSONObject(i);
                if (ao == null) continue;
                Arg a = parseArg(ao);
                if (a == null) continue;                       // tipo desconocido: se ignora
                if (reservedFlag(a.flag)) continue;            // x/y/z son marcadores estándar
                if (a.flag.length() > 0 && !flags.add(a.flag)) continue;   // flag repetido: vale el primero
                as.add(a);
            }
        }
        return new Plugin(id, intOf(o, "schemaVersion", SCHEMA_VERSION), intOf(o, "minSchemaVersion", 0),
            str(o, "version", ""), str(o, "author", ""), str(o, "homepage", ""), text(o, "description"),
            str(o, "license", ""), str(o, "coordinateSystem", "").trim(), name, url, as.toArray(new Arg[as.size()]), imported);
    }

    private static Arg parseArg(JSONObject ao) {
        String t = str(ao, "type", "");
        int type;
        if ("input".equals(t)) type = T_INPUT;
        else if ("env".equals(t)) type = T_ENV;
        else if ("select".equals(t)) type = T_SELECT;
        else return null;
        String flag = str(ao, "flag", "").trim();
        boolean required = ao.optBoolean("required", false);
        if (type == T_INPUT) {
            String def = hasVal(ao, "default") ? str(ao, "default", "") : null;
            return new Arg(type, flag, required, def, str(ao, "regex", ""), null, text(ao, "name"),
                text(ao, "description"), text(ao, "placeholder"), null, null);
        }
        if (type == T_ENV) {
            String def = hasVal(ao, "default") ? str(ao, "default", "") : null;
            return new Arg(type, flag, required, def, "", str(ao, "env-name", "").trim(), null, null, null,
                text(ao, "alert"), null);
        }
        ArrayList<Option> os = new ArrayList<Option>();
        String first = null, uniqueSel = null;
        int selCount = 0;
        JSONArray oa = ao.optJSONArray("options");
        if (oa != null) {
            for (int i = 0; i < oa.length(); i++) {
                JSONObject oo = oa.optJSONObject(i);
                if (oo == null) continue;
                String val = str(oo, "value", "");
                os.add(new Option(text(oo, "name"), val));
                if (first == null) first = val;
                if (oo.optBoolean("selected", false)) { selCount++; uniqueSel = val; }
            }
        }
        // por defecto: el único «selected:true»; si no hay exactamente uno, la primera opción
        String def = (selCount == 1 && uniqueSel != null) ? uniqueSel : first;
        return new Arg(type, flag, required, def, "", null, text(ao, "name"), text(ao, "description"),
            null, null, os.toArray(new Option[os.size()]));
    }

    static boolean reservedFlag(String f) {
        return f.length() == 0 || "x".equals(f) || "y".equals(f) || "z".equals(f);
    }

    static boolean reservedId(String id) {
        for (String r : RESERVED_IDS) if (r.equals(id)) return true;
        return false;
    }

    // ───────────────────────── textos ─────────────────────────

    static String displayName(Plugin p) {
        return p.name.length() > 0 ? p.name : p.id;
    }

    /** Descripción del complemento, tal cual viene en su archivo. */
    static String displayDescription(Plugin p) {
        return p.description;
    }

    // ───────────────────────── args: valores, entorno y URL ─────────────────────────

    static String prefKey(String pluginId, String flag) { return ARG_PREFIX + pluginId + "_" + flag; }

    /**
     * Valor efectivo de un argumento: lo guardado y, si no hay nada, su «default»; los input/select devuelven "" si no
     * tienen valor (nunca null). Los env devuelven null cuando el entorno no existe y tampoco hay «default» (es lo que
     * dispara el «alert» si es obligatorio).
     */
    static String valueOf(SharedPreferences sp, Plugin p, Arg a) {
        if (a.type == T_ENV) {
            String v = env(sp, a.envName);
            if (v != null && v.length() > 0) return v;
            return a.def;
        }
        String k = prefKey(p.id, a.flag);
        if (sp != null && sp.contains(k)) return sp.getString(k, "");
        return a.def != null ? a.def : "";
    }

    /** Claves de entorno de la tabla del documento (contexto no sensible de la app; null si no está). */
    static String env(SharedPreferences sp, String key) {
        if (key == null || key.length() == 0) return null;
        if ("app.language".equals(key)) return I18n.lang;                       // idioma ya resuelto (no «auto»)
        if ("app.versionName".equals(key)) return appVersion.length() > 0 ? appVersion : null;
        if ("app.theme".equals(key)) return Main.LIGHT ? "light" : "dark";      // tema que se ve ahora
        if ("user.name".equals(key)) return nonEmpty(sp != null ? sp.getString("user_name", "") : "");
        if ("vehicle.name".equals(key)) {
            String v = nonEmpty(sp != null ? sp.getString("car_name", "") : "");
            return v != null ? v : I18n.t("Mi vehículo");
        }
        if ("vehicle.tag".equals(key)) return nonEmpty(sp != null ? sp.getString("car_tag", "") : "");
        if ("device.model".equals(key)) return nonEmpty(Build.MODEL);
        if ("device.brand".equals(key)) {
            String b = nonEmpty(Build.BRAND);
            return b != null ? b : nonEmpty(Build.MANUFACTURER);
        }
        if ("device.androidVersion".equals(key)) return nonEmpty(Build.VERSION.RELEASE);
        return null;
    }

    private static String nonEmpty(String s) {
        if (s == null) return null;
        s = s.trim();
        return s.length() == 0 ? null : s;
    }

    /**
     * URL efectiva del complemento: sustituye una sola vez los {flag} de sus args (valores fijos). Los marcadores
     * {x} {y} {z} quedan para que LiveMapView los cambie por tesela.
     */
    static String buildUrl(Plugin p, SharedPreferences sp) {
        String u = p.url;
        for (Arg a : p.args) {
            if (a.flag.length() == 0) continue;
            String v = valueOf(sp, p, a);
            u = u.replace("{" + a.flag + "}", v == null ? "" : v);
        }
        return u;
    }

    // ───────────────────────── importar / quitar ─────────────────────────

    /** Importa un archivo .json con una lista de complementos. Los ids repetidos se reemplazan. */
    static Result importJson(Context c, String json) {
        Result r = new Result();
        JSONArray arr;
        try { arr = new JSONArray(stripBom(json)); }
        catch (Throwable e) { r.error = "El archivo no es una lista JSON de fuentes de teselas"; return r; }
        ArrayList<JSONObject> incoming = new ArrayList<JSONObject>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.optJSONObject(i);
            if (o == null || parse(o, true) == null) continue;     // sin id o sin URL: no sirve
            String id = str(o, "id", "").trim();
            if (reservedId(id)) continue;                           // id de una entrada fija del selector
            int ex = rawIndex(incoming, id);
            if (ex >= 0) incoming.set(ex, o); else incoming.add(o);
        }
        if (incoming.isEmpty()) { r.error = "No se encontró ninguna fuente válida en el archivo"; return r; }
        ArrayList<JSONObject> all = new ArrayList<JSONObject>();
        JSONArray old = readImportedArray(c);
        if (old != null) {
            for (int i = 0; i < old.length(); i++) {
                JSONObject o = old.optJSONObject(i);
                if (o == null) continue;
                String id = str(o, "id", "").trim();
                if (id.length() == 0 || reservedId(id)) continue;
                all.add(o);
            }
        }
        for (JSONObject o : incoming) {
            String id = str(o, "id", "").trim();
            int ex = rawIndex(all, id);
            if (ex >= 0) all.set(ex, o); else all.add(o);
        }
        try {
            JSONArray out = new JSONArray();
            for (JSONObject o : all) out.put(o);
            writeImportFile(c, out.toString());
        } catch (Throwable e) {
            Guard.log("Complementos de teselas: " + e);
            r.error = "No se pudo guardar la lista de fuentes";
            return r;
        }
        r.count = incoming.size();
        return r;
    }

    /** Quita un complemento importado de la lista guardada. */
    static void removeImported(Context c, String id) {
        ArrayList<JSONObject> keep = new ArrayList<JSONObject>();
        JSONArray old = readImportedArray(c);
        if (old != null) {
            for (int i = 0; i < old.length(); i++) {
                JSONObject o = old.optJSONObject(i);
                if (o == null) continue;
                if (id.equals(str(o, "id", "").trim())) continue;
                keep.add(o);
            }
        }
        try {
            if (keep.isEmpty()) importFile(c).delete();
            else writeObjectList(c, keep);
        } catch (Throwable e) { Guard.log("Complementos de teselas: " + e); }
    }

    /** Quita todos los complementos importados (la app no trae fuentes integradas). */
    static void removeAllImported(Context c) {
        try { importFile(c).delete(); } catch (Throwable ignored) { }
    }

    /** Cuántos complementos importados había en la última carga. */
    static int importedCount() { return importedLoaded; }

    private static int rawIndex(List<JSONObject> list, String id) {
        for (int i = 0; i < list.size(); i++) if (id.equals(str(list.get(i), "id", "").trim())) return i;
        return -1;
    }

    private static JSONArray readImportedArray(Context c) {
        File f = importFile(c);
        if (!f.isFile()) return null;
        try { return new JSONArray(stripBom(new String(readBytes(f), "UTF-8"))); }
        catch (Throwable e) { return null; }
    }

    private static void writeObjectList(Context c, List<JSONObject> list) throws Exception {
        JSONArray out = new JSONArray();
        for (JSONObject o : list) out.put(o);
        writeImportFile(c, out.toString());
    }

    private static File importFile(Context c) { return new File(c.getFilesDir(), IMPORTED_FILE); }

    private static void writeImportFile(Context c, String json) throws Exception {
        File f = importFile(c), tmp = new File(c.getFilesDir(), IMPORTED_FILE + ".tmp");
        byte[] data = json.getBytes("UTF-8");
        FileOutputStream os = new FileOutputStream(tmp);
        try {
            os.write(data);
            os.flush();
            try { os.getFD().sync(); } catch (Throwable ignored) { }
        } finally { os.close(); }
        if (tmp.length() != data.length) { tmp.delete(); throw new java.io.IOException("no se guardó completo"); }
        if (f.exists()) f.delete();
        if (!tmp.renameTo(f)) { tmp.delete(); throw new java.io.IOException("no se pudo guardar"); }
    }

    // ───────────────────────── utilidades JSON / archivos ─────────────────────────

    private static String stripBom(String s) {
        if (s != null && s.length() > 0 && s.charAt(0) == '\uFEFF') return s.substring(1);
        return s;
    }

    private static boolean hasVal(JSONObject o, String key) {
        if (o == null || !o.has(key)) return false;
        Object v = o.opt(key);
        return v != null && v != JSONObject.NULL;
    }

    private static String str(JSONObject o, String key, String def) {
        if (o == null || !o.has(key)) return def;
        Object v = o.opt(key);
        if (v == null || v == JSONObject.NULL) return def;
        return String.valueOf(v);
    }

    /** Texto plano: solo cadenas JSON; otros tipos (p. ej. un objeto i18n de versiones viejas) se ignoran. */
    private static String text(JSONObject o, String key) {
        if (o == null || !o.has(key)) return "";
        Object v = o.opt(key);
        return v instanceof String ? (String) v : "";
    }

    private static int intOf(JSONObject o, String key, int def) {
        try { return o.has(key) ? o.optInt(key, def) : def; } catch (Throwable e) { return def; }
    }

    private static byte[] readBytes(File f) throws Exception { return readBytes(new FileInputStream(f)); }

    private static byte[] readBytes(InputStream in) throws Exception {
        try {
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                bo.write(buf, 0, n);
                if (bo.size() > 8 * 1024 * 1024) throw new Exception("demasiado grande");
            }
            return bo.toByteArray();
        } finally {
            try { in.close(); } catch (Throwable ignored) { }
        }
    }
}
