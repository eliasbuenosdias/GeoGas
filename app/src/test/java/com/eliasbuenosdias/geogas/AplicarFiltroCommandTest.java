package com.eliasbuenosdias.geogas;

import com.eliasbuenosdias.geogas.utils.Filtros;
import com.eliasbuenosdias.geogas.utils.FiltrosEstado;
import com.eliasbuenosdias.geogas.utils.command.AplicarFiltroCommand;

import org.junit.Test;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * PRUEBAS UNITARIAS PARA: AplicarFiltroCommand
 *
 * Cubre el patrón Command: aplicar estado nuevo, deshacer al estado previo
 * (snapshot capturado en construcción) y el callback {@code alCambiar}.
 * Cada prueba contiene una única aserción (ch09).
 */
public class AplicarFiltroCommandTest {

    @Test
    public void testExecuteAplicaElEstadoNuevo() {
        Filtros filtros = new Filtros();
        FiltrosEstado estadoNuevo = new FiltrosEstado.Builder().provincia("Madrid").build();

        new AplicarFiltroCommand(filtros, estadoNuevo, null).execute();

        assertEquals(estadoNuevo, filtros.snapshot());
    }

    @Test
    public void testUndoRestauraElEstadoAnterior() {
        Filtros filtros = new Filtros();
        FiltrosEstado estadoInicial = filtros.snapshot();
        AplicarFiltroCommand comando =
                new AplicarFiltroCommand(filtros, new FiltrosEstado.Builder().provincia("Madrid").build(), null);

        comando.execute();
        comando.undo();

        assertEquals(estadoInicial, filtros.snapshot());
    }

    @Test
    public void testSnapshotSeCapturaEnLaConstruccion() {
        Filtros filtros = new Filtros();
        FiltrosEstado estadoInicial = filtros.snapshot();
        AplicarFiltroCommand comando =
                new AplicarFiltroCommand(filtros, new FiltrosEstado.Builder().provincia("Madrid").build(), null);

        filtros.restore(new FiltrosEstado.Builder().municipio("Alcorcón").build());
        comando.undo();

        assertEquals(estadoInicial, filtros.snapshot());
    }

    @Test
    public void testUndoSinEjecutarMantieneElEstado() {
        Filtros filtros = new Filtros();
        FiltrosEstado estadoInicial = filtros.snapshot();
        AplicarFiltroCommand comando =
                new AplicarFiltroCommand(filtros, new FiltrosEstado.Builder().provincia("Madrid").build(), null);

        comando.undo();

        assertEquals(estadoInicial, filtros.snapshot());
    }

    @Test
    public void testCallbackSeInvocaAlEjecutar() {
        AtomicBoolean invocado = new AtomicBoolean(false);
        Filtros filtros = new Filtros();

        new AplicarFiltroCommand(filtros, new FiltrosEstado.Builder().build(),
                () -> invocado.set(true)).execute();

        assertTrue(invocado.get());
    }

    @Test
    public void testCallbackSeInvocaAlDeshacer() {
        AtomicBoolean invocado = new AtomicBoolean(false);
        Filtros filtros = new Filtros();
        AplicarFiltroCommand comando = new AplicarFiltroCommand(
                filtros, new FiltrosEstado.Builder().provincia("Madrid").build(),
                () -> invocado.set(true));

        comando.execute();
        comando.undo();

        assertTrue(invocado.get());
    }

    @Test
    public void testCallbackSeInvocaUnaVezPorOperacion() {
        AtomicInteger invocaciones = new AtomicInteger(0);
        Filtros filtros = new Filtros();
        AplicarFiltroCommand comando = new AplicarFiltroCommand(
                filtros, new FiltrosEstado.Builder().build(), invocaciones::incrementAndGet);

        comando.execute();
        comando.undo();

        assertEquals(2, invocaciones.get());
    }

    @Test
    public void testCallbackNuloNoImpideAplicarElEstado() {
        Filtros filtros = new Filtros();
        FiltrosEstado estadoNuevo = new FiltrosEstado.Builder().provincia("Madrid").build();

        new AplicarFiltroCommand(filtros, estadoNuevo, null).execute();

        assertEquals(estadoNuevo, filtros.snapshot());
    }
}
