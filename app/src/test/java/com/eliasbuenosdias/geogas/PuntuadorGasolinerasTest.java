package com.eliasbuenosdias.geogas;

import com.eliasbuenosdias.geogas.models.GasolineraAPI;
import com.eliasbuenosdias.geogas.utils.Favoritos;
import com.eliasbuenosdias.geogas.utils.PuntuadorGasolineras;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

/**
 * PRUEBAS UNITARIAS PARA: PuntuadorGasolineras
 *
 * Cubre el algoritmo de puntuación para ordenar gasolineras por relevancia:
 * - Puntuación basada en precios (más barato = más puntos)
 * - Puntuación basada en variedad de combustibles
 * - Puntuación extra para gasolineras favoritas
 * - Ordenación de mayor a menor puntuación
 *
 * Cada prueba contiene una única aserción (ch09).
 */
@RunWith(MockitoJUnitRunner.class)
public class PuntuadorGasolinerasTest {

    @Mock
    private Favoritos mockFavoritos;

    private PuntuadorGasolineras puntuador;

    @Before
    public void setUp() {
        puntuador = new PuntuadorGasolineras(mockFavoritos);
    }

    @Test
    public void testGasolineraCompletaObtienePuntuacionPositiva() {
        GasolineraAPI gasolinera = new GasolineraAPI();
        gasolinera.setId("ES123");
        gasolinera.setPrecioGasolina95("1.40");
        gasolinera.setPrecioGasoleoA("1.30");
        gasolinera.setPrecioGLP("0.80");
        gasolinera.setPrecioGasolina98("1.60");
        when(mockFavoritos.esFavorita("ES123")).thenReturn(true);

        double puntuacion = puntuador.calcularPuntuacion(gasolinera);

        assertTrue(puntuacion > 0);
    }

    @Test
    public void testGasolineraCompletaNoSuperaLaPuntuacionMaxima() {
        GasolineraAPI gasolinera = new GasolineraAPI();
        gasolinera.setId("ES123");
        gasolinera.setPrecioGasolina95("1.40");
        gasolinera.setPrecioGasoleoA("1.30");
        gasolinera.setPrecioGLP("0.80");
        gasolinera.setPrecioGasolina98("1.60");
        when(mockFavoritos.esFavorita("ES123")).thenReturn(true);

        double puntuacion = puntuador.calcularPuntuacion(gasolinera);

        assertTrue(puntuacion <= 1.0);
    }

    @Test
    public void testGasolineraSinPreciosObtieneCero() {
        GasolineraAPI gasolinera = new GasolineraAPI();
        gasolinera.setId("ES456");
        when(mockFavoritos.esFavorita("ES456")).thenReturn(false);

        double puntuacion = puntuador.calcularPuntuacion(gasolinera);

        assertEquals(0.0, puntuacion, 0.001);
    }

    @Test
    public void testGasolineraFavoritaSuperaElUmbral() {
        GasolineraAPI gasolinera = new GasolineraAPI();
        gasolinera.setId("ES789");
        gasolinera.setPrecioGasolina95("1.50");
        when(mockFavoritos.esFavorita("ES789")).thenReturn(true);

        double puntuacion = puntuador.calcularPuntuacion(gasolinera);

        assertTrue(puntuacion > 0.3);
    }

    @Test
    public void testOrdenarPorPuntuacionDevuelveTodas() {
        GasolineraAPI gasolinera1 = new GasolineraAPI();
        gasolinera1.setId("ES001");
        gasolinera1.setPrecioGasolina95("1.30");
        GasolineraAPI gasolinera2 = new GasolineraAPI();
        gasolinera2.setId("ES002");
        gasolinera2.setPrecioGasolina95("1.60");
        List<GasolineraAPI> gasolineras = new ArrayList<>();
        gasolineras.add(gasolinera1);
        gasolineras.add(gasolinera2);
        when(mockFavoritos.esFavorita("ES001")).thenReturn(false);
        when(mockFavoritos.esFavorita("ES002")).thenReturn(false);

        List<PuntuadorGasolineras.GasolineraPuntuada> resultado =
                puntuador.ordenarPorPuntuacion(gasolineras);

        assertEquals(2, resultado.size());
    }

    @Test
    public void testOrdenarPorPuntuacionPrimeroTieneMayorPuntuacion() {
        GasolineraAPI gasolinera1 = new GasolineraAPI();
        gasolinera1.setId("ES001");
        gasolinera1.setPrecioGasolina95("1.30");
        GasolineraAPI gasolinera2 = new GasolineraAPI();
        gasolinera2.setId("ES002");
        gasolinera2.setPrecioGasolina95("1.60");
        List<GasolineraAPI> gasolineras = new ArrayList<>();
        gasolineras.add(gasolinera1);
        gasolineras.add(gasolinera2);
        when(mockFavoritos.esFavorita("ES001")).thenReturn(false);
        when(mockFavoritos.esFavorita("ES002")).thenReturn(false);

        List<PuntuadorGasolineras.GasolineraPuntuada> resultado =
                puntuador.ordenarPorPuntuacion(gasolineras);

        assertTrue(resultado.get(0).getPuntuacion() > resultado.get(1).getPuntuacion());
    }

    @Test
    public void testOrdenarPorPuntuacionPrimeroEsElMasBarato() {
        GasolineraAPI gasolinera1 = new GasolineraAPI();
        gasolinera1.setId("ES001");
        gasolinera1.setPrecioGasolina95("1.30");
        GasolineraAPI gasolinera2 = new GasolineraAPI();
        gasolinera2.setId("ES002");
        gasolinera2.setPrecioGasolina95("1.60");
        List<GasolineraAPI> gasolineras = new ArrayList<>();
        gasolineras.add(gasolinera1);
        gasolineras.add(gasolinera2);
        when(mockFavoritos.esFavorita("ES001")).thenReturn(false);
        when(mockFavoritos.esFavorita("ES002")).thenReturn(false);

        List<PuntuadorGasolineras.GasolineraPuntuada> resultado =
                puntuador.ordenarPorPuntuacion(gasolineras);

        assertEquals("1.30", resultado.get(0).getGasolinera().getPrecioGasolina95());
    }

    @Test
    public void testPesoPreciosConfigurable() {
        puntuador.setPesoPrecios(0.5);

        assertEquals(0.5, puntuador.getPesoPrecios(), 0.001);
    }

    @Test
    public void testPesoVariedadConfigurable() {
        puntuador.setPesoVariedad(0.3);

        assertEquals(0.3, puntuador.getPesoVariedad(), 0.001);
    }

    @Test
    public void testPesoFavoritosConfigurable() {
        puntuador.setPesoFavoritos(0.2);

        assertEquals(0.2, puntuador.getPesoFavoritos(), 0.001);
    }
}
