package com.eliasbuenosdias.geogas;

import com.eliasbuenosdias.geogas.api.GasolinerasParser;
import com.eliasbuenosdias.geogas.models.GasolineraAPI;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * PRUEBAS UNITARIAS PARA: GasolinerasParser
 *
 * Cubre la conversión del JSON de la API a la lista de gasolineras, manejando
 * los distintos formatos: array directo, objeto con envoltura
 * ({@code ListaEESSPrecio}, {@code listaEESSPrecio}, {@code data}) y entradas
 * no reconocidas o nulas. Cada prueba contiene una única aserción (ch09).
 */
public class GasolinerasParserTest {

    @Test
    public void testArrayDirectoCuentaLasEntradas() {
        String json = "[{\"IDEESS\":\"ES001\",\"Rótulo\":\"Repsol\",\"Precio Gasolina 95 E5\":\"1,45\"}]";

        List<GasolineraAPI> lista = GasolinerasParser.parsear(new JsonParser().parse(json));

        assertEquals(1, lista.size());
    }

    @Test
    public void testArrayDirectoLeeElId() {
        String json = "[{\"IDEESS\":\"ES001\",\"Rótulo\":\"Repsol\",\"Precio Gasolina 95 E5\":\"1,45\"}]";

        List<GasolineraAPI> lista = GasolinerasParser.parsear(new JsonParser().parse(json));

        assertEquals("ES001", lista.get(0).getId());
    }

    @Test
    public void testArrayDirectoLeeElRotulo() {
        String json = "[{\"IDEESS\":\"ES001\",\"Rótulo\":\"Repsol\",\"Precio Gasolina 95 E5\":\"1,45\"}]";

        List<GasolineraAPI> lista = GasolinerasParser.parsear(new JsonParser().parse(json));

        assertEquals("Repsol", lista.get(0).getRotulo());
    }

    @Test
    public void testArrayDirectoLeeElPrecio() {
        String json = "[{\"IDEESS\":\"ES001\",\"Rótulo\":\"Repsol\",\"Precio Gasolina 95 E5\":\"1,45\"}]";

        List<GasolineraAPI> lista = GasolinerasParser.parsear(new JsonParser().parse(json));

        assertEquals("1,45", lista.get(0).getPrecioGasolina95());
    }

    @Test
    public void testObjetoConListaEESSPrecioCuentaLasEntradas() {
        String json = "{\"ListaEESSPrecio\":[{\"IDEESS\":\"ES001\"}],\"Fecha\":\"2026-01-01\"}";

        List<GasolineraAPI> lista = GasolinerasParser.parsear(new JsonParser().parse(json));

        assertEquals(1, lista.size());
    }

    @Test
    public void testObjetoConListaEESSPrecioLeeElId() {
        String json = "{\"ListaEESSPrecio\":[{\"IDEESS\":\"ES001\"}],\"Fecha\":\"2026-01-01\"}";

        List<GasolineraAPI> lista = GasolinerasParser.parsear(new JsonParser().parse(json));

        assertEquals("ES001", lista.get(0).getId());
    }

    @Test
    public void testObjetoConListaLowercaseLeeElId() {
        String json = "{\"listaEESSPrecio\":[{\"IDEESS\":\"ES002\"}]}";

        List<GasolineraAPI> lista = GasolinerasParser.parsear(new JsonParser().parse(json));

        assertEquals("ES002", lista.get(0).getId());
    }

    @Test
    public void testObjetoConCampoDataLeeElId() {
        String json = "{\"data\":[{\"IDEESS\":\"ES003\"}]}";

        List<GasolineraAPI> lista = GasolinerasParser.parsear(new JsonParser().parse(json));

        assertEquals("ES003", lista.get(0).getId());
    }

    @Test
    public void testArrayVacioDevuelveListaVacia() {
        List<GasolineraAPI> lista = GasolinerasParser.parsear(new JsonParser().parse("[]"));

        assertTrue(lista.isEmpty());
    }

    @Test
    public void testNullDevuelveListaVacia() {
        assertTrue(GasolinerasParser.parsear(null).isEmpty());
    }

    @Test
    public void testEstructuraNoReconocidaDevuelveListaVacia() {
        JsonElement json = new JsonParser().parse("{\"foo\":42}");

        assertTrue(GasolinerasParser.parsear(json).isEmpty());
    }
}
