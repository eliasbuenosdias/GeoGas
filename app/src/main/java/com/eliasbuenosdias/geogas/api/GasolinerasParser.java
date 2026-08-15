package com.eliasbuenosdias.geogas.api;

import com.eliasbuenosdias.geogas.models.GasolineraAPI;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

/**
 * Parser de la respuesta JSON de la API de Miteco.
 * <p>
 * Encapsula la conversión del {@link JsonElement} recibido por Retrofit a la
 * lista de {@link GasolineraAPI}, manejando los distintos formatos de la API
 * (array directo o envoltura en campos tipo {@code ListaEESSPrecio}).
 * </p>
 */
public final class GasolinerasParser {

    private static final String[] CAMPOS_LISTA = { "ListaEESSPrecio", "listaEESSPrecio", "data" };

    private GasolinerasParser() {
    }

    /**
     * Convierte el JSON de la API en una lista de gasolineras.
     * <p>
     * Acepta tanto un array JSON directo como un objeto que contenga la lista
     * en alguno de los campos habituales. Si la estructura no es reconocida,
     * devuelve una lista vacía.
     * </p>
     *
     * @param json el elemento JSON recibido de la API
     * @return la lista de gasolineras (nunca {@code null})
     */
    public static List<GasolineraAPI> parsear(JsonElement json) {
        if (json == null) {
            return new ArrayList<>();
        }

        Type listType = new TypeToken<List<GasolineraAPI>>() {
        }.getType();
        Gson gson = new Gson();

        if (json.isJsonArray()) {
            return listaOValida(gson.fromJson(json, listType));
        }

        if (json.isJsonObject()) {
            JsonObject obj = json.getAsJsonObject();
            for (String campo : CAMPOS_LISTA) {
                if (obj.has(campo) && obj.get(campo).isJsonArray()) {
                    return listaOValida(gson.fromJson(obj.get(campo), listType));
                }
            }
        }

        return new ArrayList<>();
    }

    private static List<GasolineraAPI> listaOValida(List<GasolineraAPI> lista) {
        return lista != null ? lista : new ArrayList<>();
    }
}