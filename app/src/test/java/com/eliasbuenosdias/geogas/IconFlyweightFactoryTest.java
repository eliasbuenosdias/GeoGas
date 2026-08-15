package com.eliasbuenosdias.geogas;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;

import com.eliasbuenosdias.geogas.R;
import com.eliasbuenosdias.geogas.utils.IconFlyweightFactory;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertSame;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * PRUEBAS UNITARIAS PARA: IconFlyweightFactory
 *
 * Cubre la caché del patrón Flyweight: misma instancia para un mismo recurso
 * y distintas instancias para recursos distintos.
 * Cada prueba usa recursos distintos para aislar la caché estática (ch09).
 */
@RunWith(MockitoJUnitRunner.class)
public class IconFlyweightFactoryTest {

    private static final int ICONO_REUTILIZADO = R.drawable.ic_gas_station;
    private static final int ICONO_CARGA_UNICA = R.drawable.ic_star;
    private static final int ICONO_DISTINTO_A = R.drawable.ic_gas_station_tiny;
    private static final int ICONO_DISTINTO_B = R.drawable.ic_star_tiny;

    @Mock
    private Context context;

    @Mock
    private Resources resources;

    @Mock
    private Drawable drawableA;

    @Mock
    private Drawable drawableB;

    @Test
    public void testDevuelveElMismoDrawableParaElMismoRecurso() {
        when(context.getResources()).thenReturn(resources);
        when(resources.getDrawable(anyInt())).thenReturn(drawableA);

        Drawable primera = IconFlyweightFactory.get(context, ICONO_REUTILIZADO);
        Drawable segunda = IconFlyweightFactory.get(context, ICONO_REUTILIZADO);

        assertSame(primera, segunda);
    }

    @Test
    public void testSoloCargaElRecursoUnaVez() {
        when(context.getResources()).thenReturn(resources);
        when(resources.getDrawable(anyInt())).thenReturn(drawableA);

        IconFlyweightFactory.get(context, ICONO_CARGA_UNICA);
        IconFlyweightFactory.get(context, ICONO_CARGA_UNICA);

        verify(resources, times(1)).getDrawable(ICONO_CARGA_UNICA);
    }

    @Test
    public void testDevuelveDistintosDrawablesParaDistintosRecursos() {
        when(context.getResources()).thenReturn(resources);
        when(resources.getDrawable(ICONO_DISTINTO_A)).thenReturn(drawableA);
        when(resources.getDrawable(ICONO_DISTINTO_B)).thenReturn(drawableB);

        Drawable deA = IconFlyweightFactory.get(context, ICONO_DISTINTO_A);
        Drawable deB = IconFlyweightFactory.get(context, ICONO_DISTINTO_B);

        assertNotSame(deA, deB);
    }
}
