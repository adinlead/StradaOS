package com.stradaos.launcher;

/**
 * GCJ-02 («coordenadas de Marte»): Gaode/Amap, Tencent y demás mapas chinos. El GPS, las rutas (OSRM) y el archivo
 * .map van en WGS-84; sobre teselas GCJ-02 hay un desfase de 300–600 m si no se corrige (ver {@link Gcj02}).
 * Heredable a propósito: {@link TencentShift} lo extiende para añadir la inversión del eje Y de sus teselas (TMS)
 * reutilizando este mismo desfase de coordenadas (toMap/fromMap del padre).
 */
class Gcj02Shift extends DatumShift {
    public void toMap(double lat, double lon, double[] out) { Gcj02.wgsToGcj(lat, lon, out); }
    public void fromMap(double lat, double lon, double[] out) { Gcj02.gcjToWgs(lat, lon, out); }
    public boolean shifts() { return true; }
}