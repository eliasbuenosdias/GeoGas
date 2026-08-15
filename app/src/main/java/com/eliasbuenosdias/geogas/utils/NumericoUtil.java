package com.eliasbuenosdias.geogas.utils;

/**
 * Utilidad de conversión numérica para los datos de la API.
 * <p>
 * La API de Miteco devuelve los valores numéricos (precios, coordenadas) como
 * cadenas en formato español, con coma como separador decimal. Este helper
 * centraliza la conversión para evitar duplicar el normalizado en cada consumidor.
 * </p>
 */
public final class NumericoUtil {

    private NumericoUtil() {
    }

    /**
     * Convierte una cadena en formato español (coma decimal) a {@code double}.
     *
     * @param raw la cadena a convertir, por ejemplo {@code "1,499"}
     * @return el valor numérico, por ejemplo {@code 1.499}
     * @throws NumberFormatException si {@code raw} no es un número válido
     */
    public static double parsear(String raw) {
        return Double.parseDouble(raw.replace(",", ".").trim());
    }

    /**
     * Convierte un precio introducido por el usuario a {@code Double}.
     * <p>
     * Devuelve {@code null} cuando el texto está vacío o no es un número válido,
     * en lugar de lanzar una excepción, para poder usarse directamente en filtros
     * opcionales. Acepta el separador decimal español (coma).
     * </p>
     *
     * @param raw el texto del precio, por ejemplo {@code "1,50"} o {@code ""}
     * @return el precio como {@code Double}, o {@code null} si está vacío o es inválido
     */
    public static Double parsearPrecio(String raw) {
        if (raw == null || raw.trim().isEmpty())
            return null;
        try {
            return Double.parseDouble(raw.replace(",", ".").trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}