package com.eliasbuenosdias.geogas;

import com.eliasbuenosdias.geogas.viewmodels.LoadState;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * PRUEBAS UNITARIAS PARA: LoadState
 *
 * Cubre el significado del estado de carga y sus getters.
 * Cada prueba contiene una única aserción (ch09).
 */
public class LoadStateTest {

    @Test
    public void testIsLoadedDevuelveTrueConEstadoCargado() {
        assertTrue(new LoadState(LoadState.Status.LOADED, 100, "clave").isLoaded());
    }

    @Test
    public void testIsLoadedDevuelveFalseConEstadoCargando() {
        assertFalse(new LoadState(LoadState.Status.LOADING, 50, "clave").isLoaded());
    }

    @Test
    public void testIsLoadedDevuelveFalseConEstadoError() {
        assertFalse(new LoadState(LoadState.Status.ERROR, 0, "clave").isLoaded());
    }

    @Test
    public void testGetStatusDevuelveElEstadoConfigurado() {
        assertEquals(LoadState.Status.ERROR,
                new LoadState(LoadState.Status.ERROR, 0, "clave").getStatus());
    }

    @Test
    public void testGetProgressDevuelveElValorConfigurado() {
        assertEquals(75, new LoadState(LoadState.Status.LOADING, 75, "clave").getProgress());
    }

    @Test
    public void testGetStatusKeyDevuelveLaClaveConfigurada() {
        assertEquals("estado.error", new LoadState(LoadState.Status.ERROR, 0, "estado.error").getStatusKey());
    }
}
