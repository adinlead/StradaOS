package com.stradaos.launcher;

/**
 * Base de los conversores de teselas. Además del desfase de coordenadas (CoordShift: WGS-84 ↔ sistema del mapa),
 * normaliza el índice Y de la tesela al cargarla. La mayoría de fuentes usan XYZ (Y de arriba a abajo): identidad.
 * Tencent numera en TMS (Y de abajo a arriba) y lo sobrescribe. Para añadir una fuente con otra numeración: heredar
 * del conversor de su sistema de coordenadas y sobrescribir {@link #tileY}. Sin estado: una instancia compartida.
 */
abstract class DatumShift implements CoordShift {
    /** Índice Y de tesela normalizado al cargar: identidad (XYZ). Tencent lo invierte (TMS). */
    int tileY(int z, int y) { return y; }
}