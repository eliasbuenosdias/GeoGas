package com.eliasbuenosdias.geogas.utils;

import android.content.Context;
import android.content.SharedPreferences;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import java.util.HashSet;
import java.util.Set;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * PRUEBAS UNITARIAS PARA: Favoritos
 *
 * Cubre la gestión de gasolineras favoritas, incluyendo:
 * - Añadir/eliminar favoritos (toggle)
 * - Verificar si una gasolinera es favorita
 * - Persistencia en SharedPreferences
 *
 * Cada prueba contiene una única aserción (ch09).
 */
@RunWith(MockitoJUnitRunner.class)
public class FavoritosTest {

    @Mock
    private Context mockContext;

    @Mock
    private SharedPreferences mockSharedPreferences;

    @Mock
    private SharedPreferences.Editor mockEditor;

    private Favoritos favoritos;

    @Before
    public void setUp() {
        when(mockContext.getSharedPreferences(eq("GeoGasFavoritos"), anyInt()))
                .thenReturn(mockSharedPreferences);
        when(mockSharedPreferences.edit()).thenReturn(mockEditor);
        when(mockEditor.putStringSet(anyString(), any(Set.class))).thenReturn(mockEditor);
        favoritos = new Favoritos(mockContext);
    }

    @Test
    public void testToggleFavoritoAñadirGuardaElConjunto() {
        String gasolineraId = "ES12345";
        when(mockSharedPreferences.getStringSet(eq("favoritos"), any(Set.class)))
                .thenReturn(new HashSet<>());

        favoritos.toggleFavorito(gasolineraId);

        verify(mockEditor).putStringSet(eq("favoritos"), argThat(set ->
                set.contains(gasolineraId) && set.size() == 1));
    }

    @Test
    public void testToggleFavoritoAñadirAplicaCambios() {
        String gasolineraId = "ES12345";
        when(mockSharedPreferences.getStringSet(eq("favoritos"), any(Set.class)))
                .thenReturn(new HashSet<>());

        favoritos.toggleFavorito(gasolineraId);

        verify(mockEditor).apply();
    }

    @Test
    public void testToggleFavoritoEliminarGuardaConjuntoVacio() {
        String gasolineraId = "ES12345";
        Set<String> favoritosConElemento = new HashSet<>();
        favoritosConElemento.add(gasolineraId);
        when(mockSharedPreferences.getStringSet(eq("favoritos"), any(Set.class)))
                .thenReturn(favoritosConElemento);

        favoritos.toggleFavorito(gasolineraId);

        verify(mockEditor).putStringSet(eq("favoritos"), argThat(set ->
                !set.contains(gasolineraId) && set.isEmpty()));
    }

    @Test
    public void testToggleFavoritoEliminarAplicaCambios() {
        String gasolineraId = "ES12345";
        Set<String> favoritosConElemento = new HashSet<>();
        favoritosConElemento.add(gasolineraId);
        when(mockSharedPreferences.getStringSet(eq("favoritos"), any(Set.class)))
                .thenReturn(favoritosConElemento);

        favoritos.toggleFavorito(gasolineraId);

        verify(mockEditor).apply();
    }

    @Test
    public void testEsFavoritaDevuelveTrueCuandoExiste() {
        String gasolineraId = "ES12345";
        Set<String> favoritosGuardados = new HashSet<>();
        favoritosGuardados.add(gasolineraId);
        when(mockSharedPreferences.getStringSet(eq("favoritos"), any(Set.class)))
                .thenReturn(favoritosGuardados);

        boolean resultado = favoritos.esFavorita(gasolineraId);

        assertTrue(resultado);
    }

    @Test
    public void testEsFavoritaDevuelveFalseCuandoNoExiste() {
        String gasolineraId = "ES12345";
        Set<String> favoritosGuardados = new HashSet<>();
        favoritosGuardados.add("OTRA_ID");
        when(mockSharedPreferences.getStringSet(eq("favoritos"), any(Set.class)))
                .thenReturn(favoritosGuardados);

        boolean resultado = favoritos.esFavorita(gasolineraId);

        assertFalse(resultado);
    }

    @Test
    public void testGetFavoritosDevuelveTodos() {
        Set<String> favoritosEsperados = new HashSet<>();
        favoritosEsperados.add("ES12345");
        favoritosEsperados.add("ES67890");
        when(mockSharedPreferences.getStringSet(eq("favoritos"), any(Set.class)))
                .thenReturn(favoritosEsperados);

        Set<String> resultado = favoritos.getFavoritos();

        assertEquals(2, resultado.size());
    }

    @Test
    public void testGetFavoritosContieneElPrimero() {
        Set<String> favoritosEsperados = new HashSet<>();
        favoritosEsperados.add("ES12345");
        favoritosEsperados.add("ES67890");
        when(mockSharedPreferences.getStringSet(eq("favoritos"), any(Set.class)))
                .thenReturn(favoritosEsperados);

        Set<String> resultado = favoritos.getFavoritos();

        assertTrue(resultado.contains("ES12345"));
    }

    @Test
    public void testGetFavoritosContieneElSegundo() {
        Set<String> favoritosEsperados = new HashSet<>();
        favoritosEsperados.add("ES12345");
        favoritosEsperados.add("ES67890");
        when(mockSharedPreferences.getStringSet(eq("favoritos"), any(Set.class)))
                .thenReturn(favoritosEsperados);

        Set<String> resultado = favoritos.getFavoritos();

        assertTrue(resultado.contains("ES67890"));
    }

    @Test
    public void testLimpiarFavoritosGuardaConjuntoVacio() {
        favoritos.limpiarFavoritos();

        verify(mockEditor).putStringSet(eq("favoritos"), argThat(Set::isEmpty));
    }

    @Test
    public void testLimpiarFavoritosAplicaCambios() {
        favoritos.limpiarFavoritos();

        verify(mockEditor).apply();
    }
}
