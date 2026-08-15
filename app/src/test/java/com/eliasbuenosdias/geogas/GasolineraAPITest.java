package com.eliasbuenosdias.geogas;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.eliasbuenosdias.geogas.models.GasolineraAPI;

/**
 * PRUEBAS UNITARIAS PARA: GasolineraAPI
 *
 * Cubre getters/setters del modelo y el manejo de valores nulos/vacíos.
 * Cada prueba contiene una única aserción (ch09).
 */
public class GasolineraAPITest {

    private GasolineraAPI gasolinera;

    @Before
    public void setUp() {
        gasolinera = new GasolineraAPI();
    }

    @Test
    public void testGetterSetterId() {
        gasolinera.setId("12345");

        assertEquals("12345", gasolinera.getId());
    }

    @Test
    public void testGetterSetterRotulo() {
        gasolinera.setRotulo("Repsol Test");

        assertEquals("Repsol Test", gasolinera.getRotulo());
    }

    @Test
    public void testGetterSetterDireccion() {
        gasolinera.setDireccion("Calle Ejemplo 123");

        assertEquals("Calle Ejemplo 123", gasolinera.getDireccion());
    }

    @Test
    public void testGetterSetterCodigoPostal() {
        gasolinera.setCodigoPostal("28001");

        assertEquals("28001", gasolinera.getCodigoPostal());
    }

    @Test
    public void testGetterSetterLocalidad() {
        gasolinera.setLocalidad("Madrid");

        assertEquals("Madrid", gasolinera.getLocalidad());
    }

    @Test
    public void testGetterSetterMunicipio() {
        gasolinera.setMunicipio("Madrid");

        assertEquals("Madrid", gasolinera.getMunicipio());
    }

    @Test
    public void testGetterSetterProvincia() {
        gasolinera.setProvincia("Madrid");

        assertEquals("Madrid", gasolinera.getProvincia());
    }

    @Test
    public void testGetterSetterLatitud() {
        gasolinera.setLatitud("40.4168");

        assertEquals("40.4168", gasolinera.getLatitud());
    }

    @Test
    public void testGetterSetterLongitud() {
        gasolinera.setLongitud("-3.7038");

        assertEquals("-3.7038", gasolinera.getLongitud());
    }

    @Test
    public void testGetterSetterPrecioGasolina95() {
        gasolinera.setPrecioGasolina95("1.45");

        assertEquals("1.45", gasolinera.getPrecioGasolina95());
    }

    @Test
    public void testGetterSetterPrecioGasoleoA() {
        gasolinera.setPrecioGasoleoA("1.35");

        assertEquals("1.35", gasolinera.getPrecioGasoleoA());
    }

    @Test
    public void testGetterSetterPrecioGasoleoPremium() {
        gasolinera.setPrecioGasoleoPremium("1.50");

        assertEquals("1.50", gasolinera.getPrecioGasoleoPremium());
    }

    @Test
    public void testGetterSetterPrecioGLP() {
        gasolinera.setPrecioGLP("0.80");

        assertEquals("0.80", gasolinera.getPrecioGLP());
    }

    @Test
    public void testRotuloNuloPorDefecto() {
        assertNull(gasolinera.getRotulo());
    }

    @Test
    public void testPrecioGasolina95NuloPorDefecto() {
        assertNull(gasolinera.getPrecioGasolina95());
    }

    @Test
    public void testPrecioGasoleoANuloPorDefecto() {
        assertNull(gasolinera.getPrecioGasoleoA());
    }

    @Test
    public void testHorarioNuloPorDefecto() {
        assertNull(gasolinera.getHorario());
    }

    @Test
    public void testRotuloPuedeSerVacio() {
        gasolinera.setRotulo("");

        assertEquals("", gasolinera.getRotulo());
    }

    @Test
    public void testPrecioGasolina95PuedeSerVacio() {
        gasolinera.setPrecioGasolina95("");

        assertEquals("", gasolinera.getPrecioGasolina95());
    }

    @Test
    public void testHorarioPuedeSerVacio() {
        gasolinera.setHorario("");

        assertEquals("", gasolinera.getHorario());
    }
}
