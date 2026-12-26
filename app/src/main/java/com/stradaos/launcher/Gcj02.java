package com.stradaos.launcher;

/**
 * WGS-84 ↔ GCJ-02 («coordenadas de Marte»): el sistema de las teselas de Gaode/Amap, Tencent y demás mapas chinos.
 * El GPS, las rutas (OSRM) y el archivo .map van en WGS-84; sobre teselas GCJ-02 hay un desfase de 300–600 m si no
 * se corrige. Algoritmo público de transformación (el mismo que usan las librerías coordtransform); fuera de China
 * no hay desfase y las coordenadas pasan tal cual. Sin dependencias; compatible con API 16.
 */
final class Gcj02 {
    private Gcj02() { }

    private static final double A = 6378245.0;                  // semieje mayor (krasovsky 1940, el del algoritmo)
    private static final double EE = 0.00669342162296594323;    // excentricidad²

    /** Fuera de China (caja aproximada) no hay desfase GCJ-02. */
    static boolean outOfChina(double lat, double lon) {
        return lon < 72.004 || lon > 137.8347 || lat < 0.8293 || lat > 55.8271;
    }

    /** WGS-84 → GCJ-02 en out[0]=lat, out[1]=lon (sin asignar memoria: se llama por punto y por cuadro). */
    static void wgsToGcj(double lat, double lon, double[] out) {
        if (outOfChina(lat, lon)) { out[0] = lat; out[1] = lon; return; }
        double dLa = tLat(lon - 105.0, lat - 35.0);
        double dLo = tLon(lon - 105.0, lat - 35.0);
        double rad = Math.toRadians(lat);
        double magic = Math.sin(rad);
        magic = 1 - EE * magic * magic;
        double sq = Math.sqrt(magic);
        dLa = (dLa * 180.0) / ((A * (1 - EE)) / (magic * sq) * Math.PI);
        dLo = (dLo * 180.0) / (A / sq * Math.cos(rad) * Math.PI);
        out[0] = lat + dLa;
        out[1] = lon + dLo;
    }

    /** GCJ-02 → WGS-84: iteración del directo (3 pasos quedan por debajo del milímetro; sobra para teselas). */
    static void gcjToWgs(double lat, double lon, double[] out) {
        if (outOfChina(lat, lon)) { out[0] = lat; out[1] = lon; return; }
        double wLa = lat, wLo = lon;
        for (int i = 0; i < 3; i++) {
            wgsToGcj(wLa, wLo, out);
            wLa += lat - out[0];
            wLo += lon - out[1];
        }
        out[0] = wLa;
        out[1] = wLo;
    }

    private static double tLat(double x, double y) {
        double r = -100.0 + 2.0 * x + 3.0 * y + 0.2 * y * y + 0.1 * x * y + 0.2 * Math.sqrt(Math.abs(x));
        r += (20.0 * Math.sin(6.0 * x * Math.PI) + 20.0 * Math.sin(2.0 * x * Math.PI)) * 2.0 / 3.0;
        r += (20.0 * Math.sin(y * Math.PI) + 40.0 * Math.sin(y / 3.0 * Math.PI)) * 2.0 / 3.0;
        r += (160.0 * Math.sin(y / 12.0 * Math.PI) + 320.0 * Math.sin(y * Math.PI / 30.0)) * 2.0 / 3.0;
        return r;
    }

    private static double tLon(double x, double y) {
        double r = 300.0 + x + 2.0 * y + 0.1 * x * x + 0.1 * x * y + 0.1 * Math.sqrt(Math.abs(x));
        r += (20.0 * Math.sin(6.0 * x * Math.PI) + 20.0 * Math.sin(2.0 * x * Math.PI)) * 2.0 / 3.0;
        r += (20.0 * Math.sin(x * Math.PI) + 40.0 * Math.sin(x / 3.0 * Math.PI)) * 2.0 / 3.0;
        r += (150.0 * Math.sin(x / 12.0 * Math.PI) + 300.0 * Math.sin(x / 30.0 * Math.PI)) * 2.0 / 3.0;
        return r;
    }
}