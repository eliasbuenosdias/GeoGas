package com.eliasbuenosdias.geogas.utils;

/**
 * Utilidad de comprobación de cadenas.
 * <p>
 * Centraliza la comprobación de "cadena presente" (no {@code null} y no vacía)
 * que se repetía en los consumidores de la API y de la UI.
 * </p>
 */
public final class StringUtil {

    private StringUtil() {
    }

    /**
     * Verifica si una cadena tiene contenido.
     *
     * @param s la cadena a verificar
     * @return {@code true} si no es {@code null} y no está vacía
     */
    public static boolean tieneContenido(String s) {
        return s != null && !s.isEmpty();
    }
}