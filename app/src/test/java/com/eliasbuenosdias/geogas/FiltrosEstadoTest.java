package com.eliasbuenosdias.geogas;

import com.eliasbuenosdias.geogas.utils.FiltrosEstado;

import org.junit.Test;

import static org.junit.Assert.assertThrows;

/**
 * PRUEBAS UNITARIAS PARA: FiltrosEstado.Builder
 *
 * Cubre la validación de precios máximos negativos en {@code build()}.
 * Cada prueba contiene una única aserción (ch09).
 */
public class FiltrosEstadoTest {

    @Test
    public void testPrecioMaximoGasolina95NegativoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () ->
                new FiltrosEstado.Builder().precioMaxGasolina95(-1.0).build());
    }

    @Test
    public void testPrecioMaximoDieselNegativoLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class, () ->
                new FiltrosEstado.Builder().precioMaxDiesel(-1.0).build());
    }
}
