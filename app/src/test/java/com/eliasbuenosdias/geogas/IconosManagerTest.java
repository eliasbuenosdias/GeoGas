package com.eliasbuenosdias.geogas;

import android.content.Context;

import com.eliasbuenosdias.geogas.utils.Favoritos;
import com.eliasbuenosdias.geogas.utils.IconosManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;

/**
 * PRUEBAS UNITARIAS PARA: IconosManager
 *
 * Verifica la selección exacta del recurso de icono según densidad, zoom y si
 * la gasolinera es favorita. Cada prueba contiene una única aserción (ch09).
 */
@RunWith(MockitoJUnitRunner.class)
public class IconosManagerTest {

    @Mock
    private Context mockContext;

    @Mock
    private Favoritos mockFavoritos;

    private IconosManager iconosManager;

    @Before
    public void setUp() {
        iconosManager = new IconosManager(mockContext, mockFavoritos);
    }

    @Test
    public void testNormalNoFavorita() {
        assertEquals(R.drawable.ic_gas_station, iconosManager.obtenerIconoGasolinera(false, 10, 15.0));
    }

    @Test
    public void testNormalFavorita() {
        assertEquals(R.drawable.ic_star, iconosManager.obtenerIconoGasolinera(true, 10, 15.0));
    }

    @Test
    public void testSmallNoFavorita() {
        assertEquals(R.drawable.ic_gas_station_small, iconosManager.obtenerIconoGasolinera(false, 20, 15.0));
    }

    @Test
    public void testSmallFavorita() {
        assertEquals(R.drawable.ic_star_small, iconosManager.obtenerIconoGasolinera(true, 20, 15.0));
    }

    @Test
    public void testTinyNoFavorita() {
        assertEquals(R.drawable.ic_gas_station_tiny, iconosManager.obtenerIconoGasolinera(false, 50, 15.0));
    }

    @Test
    public void testTinyFavorita() {
        assertEquals(R.drawable.ic_star_tiny, iconosManager.obtenerIconoGasolinera(true, 50, 15.0));
    }

    @Test
    public void testZoomAltoLímiteAltaDensidadIgualNoCambia() {
        assertEquals(R.drawable.ic_gas_station, iconosManager.obtenerIconoGasolinera(false, 15, 15.0));
    }

    @Test
    public void testZoomAltoJustoPorEncimaDeAltaDensidad() {
        assertEquals(R.drawable.ic_gas_station_small, iconosManager.obtenerIconoGasolinera(false, 16, 15.0));
    }

    @Test
    public void testZoomAltoLímiteMuyAltaDensidadIgualNoCambia() {
        assertEquals(R.drawable.ic_gas_station_small, iconosManager.obtenerIconoGasolinera(false, 40, 15.0));
    }

    @Test
    public void testZoomAltoJustoPorEncimaDeMuyAltaDensidad() {
        assertEquals(R.drawable.ic_gas_station_tiny, iconosManager.obtenerIconoGasolinera(false, 41, 15.0));
    }

    @Test
    public void testZoomBajoLímiteAltaDensidadIgualNoCambia() {
        assertEquals(R.drawable.ic_gas_station, iconosManager.obtenerIconoGasolinera(false, 25, 14.0));
    }

    @Test
    public void testZoomBajoJustoPorEncimaDeAltaDensidad() {
        assertEquals(R.drawable.ic_gas_station_small, iconosManager.obtenerIconoGasolinera(false, 26, 14.0));
    }

    @Test
    public void testZoomBajoJustoPorEncimaDeMuyAltaDensidad() {
        assertEquals(R.drawable.ic_gas_station_tiny, iconosManager.obtenerIconoGasolinera(false, 81, 14.0));
    }
}
