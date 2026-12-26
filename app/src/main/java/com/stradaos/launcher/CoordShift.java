package com.stradaos.launcher;

/**
 * Conversor entre WGS-84 (GPS, rutas OSRM, archivo .map) y el sistema de coordenadas de las teselas del mapa.
 * Para añadir un sistema nuevo: implementar esta interfaz y registrarlo en {@link Datums} (IDS, NAMES, ALL).
 * Las implementaciones no tienen estado: una sola instancia compartida por todas las vistas del mapa.
 * out[] siempre tiene largo 2: out[0] = lat, out[1] = lon. Sin asignar memoria: se llama por punto y por cuadro.
 */
interface CoordShift {
    /** WGS-84 → sistema de las teselas. */
    void toMap(double lat, double lon, double[] out);

    /** Sistema de las teselas → WGS-84. */
    void fromMap(double lat, double lon, double[] out);

    /** false = identidad (WGS-84): el archivo .map puede dibujarse; true = hay desfase que corregir. */
    boolean shifts();
}