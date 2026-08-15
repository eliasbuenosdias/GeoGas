package com.eliasbuenosdias.geogas.ui.helpers;

import android.view.View;

import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Aplica los insets de las barras del sistema a las vistas.
 * <p>
 * Centraliza el padding superior basado en las barras del sistema, que se
 * duplicaba en la actividad y los fragmentos de paneles.
 * </p>
 */
public final class InsetsHelper {

    private InsetsHelper() {
    }

    /**
     * Aplica el padding superior de las barras del sistema a una vista.
     *
     * @param view la vista a ajustar, o {@code null} para no hacer nada
     */
    public static void applyTopSystemBarPadding(View view) {
        if (view == null) {
            return;
        }
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            int top = insets.getInsets(WindowInsetsCompat.Type.systemBars()).top;
            v.setPadding(v.getPaddingLeft(), top, v.getPaddingRight(), v.getPaddingBottom());
            return insets;
        });
    }
}