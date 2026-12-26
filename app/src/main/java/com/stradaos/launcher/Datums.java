package com.stradaos.launcher;

/**
 * Sistemas de coordenadas de teselas disponibles en el selector (Ajustes → Mapa → Avanzado).
 * WGS-84 es el normal (OSM y la mayoría); GCJ-02 lo usan Gaode/Amap; Tencent usa GCJ-02 con el eje Y en TMS
 * (ver {@link TencentShift}); BD-09, Baidu.
 * Para añadir uno nuevo: implementar CoordShift y agregarlo aquí en IDS, NAMES y ALL (mismo orden).
 */
final class Datums {
    private Datums() { }

    /** WGS-84: identidad, sin desfase. */
    static final DatumShift WGS84 = new DatumShift() {
        public void toMap(double lat, double lon, double[] out) { out[0] = lat; out[1] = lon; }
        public void fromMap(double lat, double lon, double[] out) { out[0] = lat; out[1] = lon; }
        public boolean shifts() { return false; }
    };

    /** GCJ-02 («coordenadas de Marte»): Gaode/Amap y demás mapas chinos (ver {@link Gcj02Shift}). */
    static final DatumShift GCJ02 = new Gcj02Shift();

    /** Tencent: GCJ-02 con las teselas numeradas en TMS (el eje Y se pide invertido: 2^z - 1 - y). */
    static final DatumShift TENCENT = new TencentShift();

    /** BD-09 (Baidu): GCJ-02 con un desfase extra. Fuera de China pasa tal cual, como GCJ-02. */
    static final DatumShift BD09 = new DatumShift() {
        public void toMap(double lat, double lon, double[] out) {
            Gcj02.wgsToGcj(lat, lon, out);
            if (!Gcj02.outOfChina(lat, lon)) gcjToBd(out[0], out[1], out);
        }
        public void fromMap(double lat, double lon, double[] out) {
            if (Gcj02.outOfChina(lat, lon)) { out[0] = lat; out[1] = lon; return; }
            // inversa iterada del directo (la fórmula pública bd→gcj es aproximada y deja ~0,1 m; así queda exacta)
            double gLa = lat, gLo = lon;
            for (int i = 0; i < 3; i++) {
                gcjToBd(gLa, gLo, out);
                gLa += lat - out[0];
                gLo += lon - out[1];
            }
            Gcj02.gcjToWgs(gLa, gLo, out);
        }
        public boolean shifts() { return true; }
    };

    // ── registro (mismo orden en las tres listas) ──
    static final String[] IDS = {"wgs84", "gcj02", "tencent", "bd09"};
    /** Nombres para el selector (en español; se traducen con I18n). */
    static final String[] NAMES = {"WGS-84 (OSM y la mayoría)", "GCJ-02 (Gaode/Amap)", "GCJ-02 (Tencent, TMS)", "BD-09 (Baidu)"};
    /** Explicación de cada sistema (debajo de su opción en la lista; se traduce con I18n). Mismo orden que IDS. */
    static final String[] DESCS = {
        "OSM y la mayoría de las fuentes; con otro sistema el archivo .map no se dibuja",
        "Gaode/Amap y otros mapas chinos: corrige el desfase de la flecha, la ruta y los alfileres",
        "Tencent: GCJ-02 con el eje Y invertido (TMS)",
        "Baidu: GCJ-02 con un desfase extra"
    };
    static final DatumShift[] ALL = {WGS84, GCJ02, TENCENT, BD09};

    /** Índice del id guardado en «map_datum»; 0 (WGS-84) si no se conoce. */
    static int indexOf(String id) {
        for (int i = 0; i < IDS.length; i++) if (IDS[i].equals(id)) return i;
        return 0;
    }

    /** ¿El id es un sistema conocido? (p. ej. el «coordinateSystem» de un complemento; ver la especificación) */
    static boolean known(String id) {
        if (id == null) return false;
        for (int i = 0; i < IDS.length; i++) if (IDS[i].equals(id)) return true;
        return false;
    }

    static DatumShift byId(String id) { return ALL[indexOf(id)]; }

    // ── BD-09: GCJ-02 con un desfase extra (algoritmo público; el paso WGS-84 ↔ GCJ-02 lo hace Gcj02) ──
    private static final double X_PI = Math.PI * 3000.0 / 180.0;

    private static void gcjToBd(double lat, double lon, double[] out) {
        double z = Math.hypot(lon, lat) + 0.00002 * Math.sin(lat * X_PI);
        double th = Math.atan2(lat, lon) + 0.000003 * Math.cos(lon * X_PI);
        out[0] = z * Math.sin(th) + 0.006;
        out[1] = z * Math.cos(th) + 0.0065;
    }
}