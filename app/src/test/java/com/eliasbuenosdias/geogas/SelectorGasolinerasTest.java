package com.eliasbuenosdias.geogas;

import com.eliasbuenosdias.geogas.models.GasolineraAPI;
import com.eliasbuenosdias.geogas.utils.Favoritos;
import com.eliasbuenosdias.geogas.utils.PuntuadorGasolineras;
import com.eliasbuenosdias.geogas.utils.SelectorGasolineras;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.osmdroid.util.BoundingBox;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * PRUEBAS UNITARIAS PARA: SelectorGasolineras
 *
 * Cubre la selección de gasolineras visibles: filtrado por viewport, recorte
 * por puntuación y tolerancia a coordenadas inválidas. Cada prueba contiene
 * una única aserción (ch09).
 */
@RunWith(MockitoJUnitRunner.class)
public class SelectorGasolinerasTest {

    @Mock
    private Favoritos mockFavoritos;

    private SelectorGasolineras selector;
    private BoundingBox viewportMadrid;

    @Before
    public void setUp() {
        selector = new SelectorGasolineras(new PuntuadorGasolineras(mockFavoritos));
        viewportMadrid = new BoundingBox(40.5, -3.5, 40.3, -4.0);
    }

    @Test
    public void testSinViewportDevuelveTodasLasCandidatas() {
        List<GasolineraAPI> candidatas = new ArrayList<>();
        candidatas.add(gasolinera("ES001", "40.4168", "-3.7038"));
        candidatas.add(gasolinera("ES002", "40.4168", "-3.7038"));

        List<GasolineraAPI> resultado = selector.seleccionar(candidatas, null);

        assertEquals(2, resultado.size());
    }

    @Test
    public void testViewportFiltraLasFueraDelArea() {
        List<GasolineraAPI> candidatas = new ArrayList<>();
        candidatas.add(gasolinera("ES001", "40.4168", "-3.7038"));
        candidatas.add(gasolinera("ES002", "41.0", "2.0"));

        List<GasolineraAPI> resultado = selector.seleccionar(candidatas, viewportMadrid);

        assertEquals(1, resultado.size());
    }

    @Test
    public void testViewportConservaLaGasolineraDentro() {
        List<GasolineraAPI> candidatas = new ArrayList<>();
        candidatas.add(gasolinera("ES001", "40.4168", "-3.7038"));
        candidatas.add(gasolinera("ES002", "41.0", "2.0"));

        List<GasolineraAPI> resultado = selector.seleccionar(candidatas, viewportMadrid);

        assertEquals("ES001", resultado.get(0).getId());
    }

    @Test
    public void testConMaxVisiblesRecortaElTamano() {
        selector = new SelectorGasolineras(new PuntuadorGasolineras(mockFavoritos), 1);
        GasolineraAPI barata = gasolinera("ES001", "40.4168", "-3.7038");
        barata.setPrecioGasolina95("1.30");
        GasolineraAPI cara = gasolinera("ES002", "40.4168", "-3.7038");
        cara.setPrecioGasolina95("1.60");
        List<GasolineraAPI> candidatas = new ArrayList<>();
        candidatas.add(barata);
        candidatas.add(cara);

        List<GasolineraAPI> resultado = selector.seleccionar(candidatas, viewportMadrid);

        assertEquals(1, resultado.size());
    }

    @Test
    public void testConMaxVisiblesConservaLaMasRelevante() {
        selector = new SelectorGasolineras(new PuntuadorGasolineras(mockFavoritos), 1);
        GasolineraAPI barata = gasolinera("ES001", "40.4168", "-3.7038");
        barata.setPrecioGasolina95("1.30");
        GasolineraAPI cara = gasolinera("ES002", "40.4168", "-3.7038");
        cara.setPrecioGasolina95("1.60");
        List<GasolineraAPI> candidatas = new ArrayList<>();
        candidatas.add(barata);
        candidatas.add(cara);

        List<GasolineraAPI> resultado = selector.seleccionar(candidatas, viewportMadrid);

        assertEquals("1.30", resultado.get(0).getPrecioGasolina95());
    }

    @Test
    public void testCoordenadasInvalidasSeDescartan() {
        List<GasolineraAPI> candidatas = new ArrayList<>();
        candidatas.add(gasolinera("ES001", "40.4168", "-3.7038"));
        candidatas.add(gasolinera("ES002", "abc", "def"));

        List<GasolineraAPI> resultado = selector.seleccionar(candidatas, viewportMadrid);

        assertEquals(1, resultado.size());
    }

    @Test
    public void testCoordenadasInvalidasConservaLasValidas() {
        List<GasolineraAPI> candidatas = new ArrayList<>();
        candidatas.add(gasolinera("ES001", "40.4168", "-3.7038"));
        candidatas.add(gasolinera("ES002", "abc", "def"));

        List<GasolineraAPI> resultado = selector.seleccionar(candidatas, viewportMadrid);

        assertEquals("ES001", resultado.get(0).getId());
    }

    private GasolineraAPI gasolinera(String id, String lat, String lon) {
        GasolineraAPI g = new GasolineraAPI();
        g.setId(id);
        g.setLatitud(lat);
        g.setLongitud(lon);
        return g;
    }
}
