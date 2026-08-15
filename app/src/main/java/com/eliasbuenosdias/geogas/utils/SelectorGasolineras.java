package com.eliasbuenosdias.geogas.utils;

import android.util.Log;

import com.eliasbuenosdias.geogas.models.GasolineraAPI;

import org.osmdroid.util.BoundingBox;

import java.util.ArrayList;
import java.util.List;

/**
 * Selecciona qué gasolineras deben mostrarse en el mapa.
 * <p>
 * Encapsula el filtrado por viewport y el recorte por puntuación de
 * relevancia, separando esta lógica del {@code GasStationViewModel}.
 * </p>
 */
public class SelectorGasolineras {

    private static final int MAX_VISIBLES = 200;

    private final PuntuadorGasolineras puntuador;
    private final int maxVisibles;

    /**
     * Construye un selector con el límite por defecto de visibles.
     *
     * @param puntuador el puntuador para priorizar gasolineras, o {@code null}
     */
    public SelectorGasolineras(PuntuadorGasolineras puntuador) {
        this(puntuador, MAX_VISIBLES);
    }

    /**
     * Construye un selector con un límite configurable de visibles.
     *
     * @param puntuador   el puntuador para priorizar gasolineras, o {@code null}
     * @param maxVisibles número máximo de gasolineras a devolver
     */
    public SelectorGasolineras(PuntuadorGasolineras puntuador, int maxVisibles) {
        this.puntuador = puntuador;
        this.maxVisibles = maxVisibles;
    }

    /**
     * Selecciona las gasolineras visibles dado un viewport.
     * <p>
     * Sin viewport devuelve las candidatas tal cual. Con viewport, filtra las
     * contenidas en él y, si hay puntuador, se queda con las {@code maxVisibles}
     * de mayor relevancia.
     * </p>
     *
     * @param candidatas la lista de gasolineras a considerar
     * @param viewport   el área visible del mapa, o {@code null}
     * @return las gasolineras seleccionadas
     */
    public List<GasolineraAPI> seleccionar(List<GasolineraAPI> candidatas, BoundingBox viewport) {
        if (viewport == null) {
            return candidatas;
        }
        List<GasolineraAPI> enViewport = filtrarPorViewport(candidatas, viewport);
        return puntuador != null ? limitarPorPuntuacion(enViewport) : enViewport;
    }

    private List<GasolineraAPI> filtrarPorViewport(List<GasolineraAPI> candidatas, BoundingBox viewport) {
        List<GasolineraAPI> resultado = new ArrayList<>();
        for (GasolineraAPI g : candidatas) {
            try {
                double lat = NumericoUtil.parsear(g.getLatitud());
                double lon = NumericoUtil.parsear(g.getLongitud());
                if (viewport.contains(lat, lon)) {
                    resultado.add(g);
                }
            } catch (NumberFormatException e) {
                Log.w("GeoGas", "Gasolinera con coordenadas inválidas: " + g.getId(), e);
            }
        }
        return resultado;
    }

    private List<GasolineraAPI> limitarPorPuntuacion(List<GasolineraAPI> enViewport) {
        List<PuntuadorGasolineras.GasolineraPuntuada> puntuadas = puntuador.ordenarPorPuntuacion(enViewport);
        int limite = Math.min(maxVisibles, puntuadas.size());
        List<GasolineraAPI> resultado = new ArrayList<>();
        for (int i = 0; i < limite; i++) {
            resultado.add(puntuadas.get(i).getGasolinera());
        }
        return resultado;
    }
}