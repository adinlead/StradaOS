package com.stradaos.launcher;

/**
 * Conversor de Tencent. Hereda de {@link Gcj02Shift} el desfase de coordenadas GCJ-02 (toMap/fromMap del padre, que
 * es el mismo que usa Gaode/Amap) y SOLO añade la inversión del eje Y de las teselas: Tencent numera en TMS (Y de
 * abajo a arriba), así que al cargar hay que pedir y' = 2^z - 1 - y. El resto de la conversión sigue en el padre.
 */
class TencentShift extends Gcj02Shift {
    @Override
    int tileY(int z, int y) { return (1 << z) - 1 - y; }
}