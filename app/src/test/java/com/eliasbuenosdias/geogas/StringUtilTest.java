package com.eliasbuenosdias.geogas;

import com.eliasbuenosdias.geogas.utils.StringUtil;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * PRUEBAS UNITARIAS PARA: StringUtil
 *
 * Cubre la comprobación de "cadena presente" (no nula y no vacía).
 */
public class StringUtilTest {

    @Test
    public void testNullEsFalso() {
        assertFalse(StringUtil.tieneContenido(null));
    }

    @Test
    public void testVaciaEsFalso() {
        assertFalse(StringUtil.tieneContenido(""));
    }

    @Test
    public void testConContenidoEsVerdadero() {
        assertTrue(StringUtil.tieneContenido("Repsol"));
    }

    @Test
    public void testSoloEspaciosEsVerdadero() {
        assertTrue(StringUtil.tieneContenido("   "));
    }
}