package com.eliasbuenosdias.geogas;

import com.eliasbuenosdias.geogas.models.GasolineraAPI;
import com.eliasbuenosdias.geogas.utils.Favoritos;
import com.eliasbuenosdias.geogas.utils.Filtros;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

/**
 * PRUEBAS UNITARIAS PARA: Filtros
 *
 * Cubre el sistema de filtrado de gasolineras: ubicación, combustible,
 * servicios 24 horas, precio máximo y combinación de filtros.
 * Cada prueba contiene una única aserción (ch09).
 */
@RunWith(MockitoJUnitRunner.class)
public class FiltrosTest {

    private Filtros filtros;

    @Mock
    private Favoritos mockFavoritos;

    @Before
    public void setUp() {
        filtros = new Filtros();
    }

    @Test
    public void testFiltrarPorProvinciaConservaSoloLaSeleccionada() {
        filtros.setProvincia("Madrid");
        List<GasolineraAPI> lista = new ArrayList<>();
        lista.add(gasolinera("ES123", provincia("Madrid")));
        lista.add(gasolinera("ES456", provincia("Barcelona")));

        List<GasolineraAPI> resultado = filtros.aplicarFiltros(lista, mockFavoritos);

        assertEquals(1, resultado.size());
    }

    @Test
    public void testFiltrarPorProvinciaDevuelveLaProvinciaSeleccionada() {
        filtros.setProvincia("Madrid");
        List<GasolineraAPI> lista = new ArrayList<>();
        lista.add(gasolinera("ES123", provincia("Madrid")));
        lista.add(gasolinera("ES456", provincia("Barcelona")));

        List<GasolineraAPI> resultado = filtros.aplicarFiltros(lista, mockFavoritos);

        assertEquals("Madrid", resultado.get(0).getProvincia());
    }

    @Test
    public void testFiltrarPorMunicipioConservaSoloElSeleccionado() {
        filtros.setMunicipio("Alcobendas");
        List<GasolineraAPI> lista = new ArrayList<>();
        lista.add(gasolinera("ES123", municipio("Alcobendas")));
        lista.add(gasolinera("ES456", municipio("San Sebastián de los Reyes")));

        List<GasolineraAPI> resultado = filtros.aplicarFiltros(lista, mockFavoritos);

        assertEquals(1, resultado.size());
    }

    @Test
    public void testFiltrarPorMunicipioDevuelveElMunicipioSeleccionado() {
        filtros.setMunicipio("Alcobendas");
        List<GasolineraAPI> lista = new ArrayList<>();
        lista.add(gasolinera("ES123", municipio("Alcobendas")));
        lista.add(gasolinera("ES456", municipio("San Sebastián de los Reyes")));

        List<GasolineraAPI> resultado = filtros.aplicarFiltros(lista, mockFavoritos);

        assertEquals("Alcobendas", resultado.get(0).getMunicipio());
    }

    @Test
    public void testFiltrarPorGasolineraConservaSoloLaCoincidente() {
        filtros.setGasolinera("Repsol");
        List<GasolineraAPI> lista = new ArrayList<>();
        lista.add(gasolinera("ES123", rotulo("Repsol Alcobendas")));
        lista.add(gasolinera("ES456", rotulo("Cepsa Madrid")));

        List<GasolineraAPI> resultado = filtros.aplicarFiltros(lista, mockFavoritos);

        assertEquals(1, resultado.size());
    }

    @Test
    public void testFiltrarPorGasolineraDevuelveElRotuloCoincidente() {
        filtros.setGasolinera("Repsol");
        List<GasolineraAPI> lista = new ArrayList<>();
        lista.add(gasolinera("ES123", rotulo("Repsol Alcobendas")));
        lista.add(gasolinera("ES456", rotulo("Cepsa Madrid")));

        List<GasolineraAPI> resultado = filtros.aplicarFiltros(lista, mockFavoritos);

        assertTrue(resultado.get(0).getRotulo().contains("Repsol"));
    }

    @Test
    public void testFiltrarPorGasolina95ConservaSoloLasConPrecio() {
        filtros.setSoloGasolina95(true);
        List<GasolineraAPI> lista = new ArrayList<>();
        lista.add(gasolinera("ES123", precioGasolina95("1.45")));
        lista.add(gasolinera("ES456", precioGasolina95(null)));

        List<GasolineraAPI> resultado = filtros.aplicarFiltros(lista, mockFavoritos);

        assertEquals(1, resultado.size());
    }

    @Test
    public void testFiltrarPorGasolina95DevuelveElPrecioConservado() {
        filtros.setSoloGasolina95(true);
        List<GasolineraAPI> lista = new ArrayList<>();
        lista.add(gasolinera("ES123", precioGasolina95("1.45")));
        lista.add(gasolinera("ES456", precioGasolina95(null)));

        List<GasolineraAPI> resultado = filtros.aplicarFiltros(lista, mockFavoritos);

        assertEquals("1.45", resultado.get(0).getPrecioGasolina95());
    }

    @Test
    public void testFiltrarPor24HorasConservaSoloLasConHorario24H() {
        filtros.setSolo24Horas(true);
        List<GasolineraAPI> lista = new ArrayList<>();
        lista.add(gasolinera("ES123", horario("24H")));
        lista.add(gasolinera("ES456", horario("L-V: 8:00-22:00")));

        List<GasolineraAPI> resultado = filtros.aplicarFiltros(lista, mockFavoritos);

        assertEquals(1, resultado.size());
    }

    @Test
    public void testFiltrarPor24HorasDevuelveElHorarioConservado() {
        filtros.setSolo24Horas(true);
        List<GasolineraAPI> lista = new ArrayList<>();
        lista.add(gasolinera("ES123", horario("24H")));
        lista.add(gasolinera("ES456", horario("L-V: 8:00-22:00")));

        List<GasolineraAPI> resultado = filtros.aplicarFiltros(lista, mockFavoritos);

        assertEquals("24H", resultado.get(0).getHorario());
    }

    @Test
    public void testFiltrarPorPrecioMaximoConservaSoloLasBajoElLimite() {
        filtros.setPrecioMaxGasolina95(1.50);
        List<GasolineraAPI> lista = new ArrayList<>();
        lista.add(gasolinera("ES123", precioGasolina95("1.45")));
        lista.add(gasolinera("ES456", precioGasolina95("1.55")));

        List<GasolineraAPI> resultado = filtros.aplicarFiltros(lista, mockFavoritos);

        assertEquals(1, resultado.size());
    }

    @Test
    public void testFiltrarPorPrecioMaximoDevuelveElPrecioConservado() {
        filtros.setPrecioMaxGasolina95(1.50);
        List<GasolineraAPI> lista = new ArrayList<>();
        lista.add(gasolinera("ES123", precioGasolina95("1.45")));
        lista.add(gasolinera("ES456", precioGasolina95("1.55")));

        List<GasolineraAPI> resultado = filtros.aplicarFiltros(lista, mockFavoritos);

        assertEquals("1.45", resultado.get(0).getPrecioGasolina95());
    }

    @Test
    public void testSinFiltrosNoHayActivos() {
        assertFalse(filtros.tieneFiltrosActivos());
    }

    @Test
    public void testConFiltrosSiHayActivos() {
        filtros.setProvincia("Madrid");
        filtros.setSoloGasolina95(true);

        assertTrue(filtros.tieneFiltrosActivos());
    }

    @Test
    public void testFiltrosCombinadosRequierenTodosLosCriterios() {
        filtros.setProvincia("Madrid");
        filtros.setSoloGasolina95(true);
        List<GasolineraAPI> lista = new ArrayList<>();
        lista.add(gasolinera("ES123", provincia("Madrid"), precioGasolina95("1.45")));
        lista.add(gasolinera("ES456", provincia("Madrid"), precioGasolina95(null)));
        lista.add(gasolinera("ES789", provincia("Barcelona"), precioGasolina95("1.45")));

        List<GasolineraAPI> resultado = filtros.aplicarFiltros(lista, mockFavoritos);

        assertEquals(1, resultado.size());
    }

    @Test
    public void testFiltrarPorFavoritasConservaSoloLasFavoritas() {
        filtros.setSoloFavoritas(true);
        when(mockFavoritos.esFavorita("ES123")).thenReturn(true);
        when(mockFavoritos.esFavorita("ES456")).thenReturn(false);
        List<GasolineraAPI> lista = new ArrayList<>();
        lista.add(gasolinera("ES123", provincia("Madrid")));
        lista.add(gasolinera("ES456", provincia("Madrid")));

        List<GasolineraAPI> resultado = filtros.aplicarFiltros(lista, mockFavoritos);

        assertEquals(1, resultado.size());
    }

    @Test
    public void testFiltrarPorPrecioMaximoDieselConservaSoloBajoElLimite() {
        filtros.setPrecioMaxDiesel(1.40);
        List<GasolineraAPI> lista = new ArrayList<>();
        lista.add(gasolinera("ES123", precioGasoleoA("1.35")));
        lista.add(gasolinera("ES456", precioGasoleoA("1.45")));

        List<GasolineraAPI> resultado = filtros.aplicarFiltros(lista, mockFavoritos);

        assertEquals(1, resultado.size());
    }

    @Test
    public void testFiltrarPorPrecioMaximoDieselDevuelveElPrecioConservado() {
        filtros.setPrecioMaxDiesel(1.40);
        List<GasolineraAPI> lista = new ArrayList<>();
        lista.add(gasolinera("ES123", precioGasoleoA("1.35")));
        lista.add(gasolinera("ES456", precioGasoleoA("1.45")));

        List<GasolineraAPI> resultado = filtros.aplicarFiltros(lista, mockFavoritos);

        assertEquals("1.35", resultado.get(0).getPrecioGasoleoA());
    }

    private GasolineraAPI gasolinera(String id, GasolineraAPI... bases) {
        GasolineraAPI g = new GasolineraAPI();
        g.setId(id);
        for (GasolineraAPI base : bases) {
            copiarCampos(base, g);
        }
        return g;
    }

    private void copiarCampos(GasolineraAPI origen, GasolineraAPI destino) {
        if (origen.getProvincia() != null) destino.setProvincia(origen.getProvincia());
        if (origen.getMunicipio() != null) destino.setMunicipio(origen.getMunicipio());
        if (origen.getRotulo() != null) destino.setRotulo(origen.getRotulo());
        if (origen.getHorario() != null) destino.setHorario(origen.getHorario());
        if (origen.getPrecioGasolina95() != null) destino.setPrecioGasolina95(origen.getPrecioGasolina95());
        if (origen.getPrecioGasoleoA() != null) destino.setPrecioGasoleoA(origen.getPrecioGasoleoA());
    }

    private GasolineraAPI provincia(String provincia) {
        GasolineraAPI g = new GasolineraAPI();
        g.setProvincia(provincia);
        return g;
    }

    private GasolineraAPI municipio(String municipio) {
        GasolineraAPI g = new GasolineraAPI();
        g.setMunicipio(municipio);
        return g;
    }

    private GasolineraAPI rotulo(String rotulo) {
        GasolineraAPI g = new GasolineraAPI();
        g.setRotulo(rotulo);
        return g;
    }

    private GasolineraAPI precioGasolina95(String precio) {
        GasolineraAPI g = new GasolineraAPI();
        g.setPrecioGasolina95(precio);
        return g;
    }

    private GasolineraAPI precioGasoleoA(String precio) {
        GasolineraAPI g = new GasolineraAPI();
        g.setPrecioGasoleoA(precio);
        return g;
    }

    private GasolineraAPI horario(String horario) {
        GasolineraAPI g = new GasolineraAPI();
        g.setHorario(horario);
        return g;
    }
}
