package com.eliasbuenosdias.geogas;

import android.util.Log;
import org.junit.Test;
import org.mockito.MockedStatic;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockStatic;

import com.eliasbuenosdias.geogas.api.ApiClient;

/**
 * PRUEBAS UNITARIAS PARA: ApiClient
 *
 * Cubre el cliente HTTP singleton (Retrofit).
 * Cada prueba contiene una única aserción (ch09).
 */
public class ApiClientTest {

    @Test
    public void testGetClientNoRetornaNull() {
        try (MockedStatic<Log> mockedLog = mockStatic(Log.class)) {
            mockedLog.when(() -> Log.d(anyString(), anyString())).thenReturn(0);

            Retrofit retrofit = ApiClient.getClient();

            assertNotNull(retrofit);
        }
    }

    @Test
    public void testGetClientEsSingleton() {
        try (MockedStatic<Log> mockedLog = mockStatic(Log.class)) {
            mockedLog.when(() -> Log.d(anyString(), anyString())).thenReturn(0);

            Retrofit retrofit1 = ApiClient.getClient();
            Retrofit retrofit2 = ApiClient.getClient();

            assertSame(retrofit1, retrofit2);
        }
    }

    @Test
    public void testGetClientUsaGsonConverter() {
        try (MockedStatic<Log> mockedLog = mockStatic(Log.class)) {
            mockedLog.when(() -> Log.d(anyString(), anyString())).thenReturn(0);

            Retrofit retrofit = ApiClient.getClient();

            boolean tieneGsonConverter = false;
            for (retrofit2.Converter.Factory factory : retrofit.converterFactories()) {
                if (factory instanceof GsonConverterFactory) {
                    tieneGsonConverter = true;
                    break;
                }
            }

            assertTrue(tieneGsonConverter);
        }
    }

    @Test
    public void testGetClientTieneBaseUrl() {
        try (MockedStatic<Log> mockedLog = mockStatic(Log.class)) {
            mockedLog.when(() -> Log.d(anyString(), anyString())).thenReturn(0);

            Retrofit retrofit = ApiClient.getClient();

            assertNotNull(retrofit.baseUrl());
        }
    }

    @Test
    public void testBaseUrlTerminaEnBarra() {
        try (MockedStatic<Log> mockedLog = mockStatic(Log.class)) {
            mockedLog.when(() -> Log.d(anyString(), anyString())).thenReturn(0);

            Retrofit retrofit = ApiClient.getClient();

            assertTrue(retrofit.baseUrl().toString().endsWith("/"));
        }
    }

    @Test
    public void testBaseUrlContieneElDominioDelMinisterio() {
        try (MockedStatic<Log> mockedLog = mockStatic(Log.class)) {
            mockedLog.when(() -> Log.d(anyString(), anyString())).thenReturn(0);

            Retrofit retrofit = ApiClient.getClient();

            assertTrue(retrofit.baseUrl().toString().contains("serviciosmin.gob.es"));
        }
    }
}
