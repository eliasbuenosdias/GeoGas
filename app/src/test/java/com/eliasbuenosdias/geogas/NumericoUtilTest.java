package com.eliasbuenosdias.geogas;

import com.eliasbuenosdias.geogas.utils.NumericoUtil;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;

/**
 * PRUEBAS UNITARIAS PARA: NumericoUtil
 *
 * Cubre la conversión de cadenas en formato español (coma decimal) a double.
 */
public class NumericoUtilTest {

    @Test
    public void testComaDecimal() {
        assertEquals(1.499, NumericoUtil.parsear("1,499"), 0.0001);
    }

    @Test
    public void testPuntoDecimal() {
        assertEquals(1.45, NumericoUtil.parsear("1.45"), 0.0001);
    }

    @Test
    public void testConEspacios() {
        assertEquals(1.45, NumericoUtil.parsear(" 1,45 "), 0.0001);
    }

    @Test
    public void testEntero() {
        assertEquals(40.0, NumericoUtil.parsear("40"), 0.0001);
    }

    @Test
    public void testNegativo() {
        assertEquals(-3.7038, NumericoUtil.parsear("-3,7038"), 0.0001);
    }

    @Test
    public void testNoNumericoLanzaExcepcion() {
        assertThrows(NumberFormatException.class, () -> NumericoUtil.parsear("abc"));
    }

    @Test
    public void testVacioLanzaExcepcion() {
        assertThrows(NumberFormatException.class, () -> NumericoUtil.parsear(""));
    }

    @Test
    public void testParsearPrecioNullDevuelveNull() {
        assertNull(NumericoUtil.parsearPrecio(null));
    }

    @Test
    public void testParsearPrecioVacioDevuelveNull() {
        assertNull(NumericoUtil.parsearPrecio("  "));
    }

    @Test
    public void testParsearPrecioConComaDecimal() {
        assertEquals(1.5, NumericoUtil.parsearPrecio("1,50"), 0.0001);
    }

    @Test
    public void testParsearPrecioInvalidoDevuelveNull() {
        assertNull(NumericoUtil.parsearPrecio("abc"));
    }
}