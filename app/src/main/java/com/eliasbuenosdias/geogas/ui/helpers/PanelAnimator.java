package com.eliasbuenosdias.geogas.ui.helpers;

import android.view.View;

/**
 * Anima los paneles laterales deslizables de la aplicación.
 * <p>
 * Encapsula la animación de entrada y salida con deslizamiento horizontal,
 * incluyendo el cálculo del ancho de reserva cuando el panel aún no está medido.
 * </p>
 */
public final class PanelAnimator {

    private static final int FALLBACK_PANEL_WIDTH_DP = 360;
    private static final int ANIMATION_DURATION_MS = 300;

    private PanelAnimator() {
    }

    /**
     * Muestra el panel deslizándolo desde el borde.
     *
     * @param panel el panel a mostrar, o {@code null} para no hacer nada
     */
    public static void show(View panel) {
        if (panel == null) {
            return;
        }
        panel.setVisibility(View.VISIBLE);
        panel.setTranslationX(-resolverAnchoPx(panel));
        panel.animate().translationX(0).setDuration(ANIMATION_DURATION_MS).start();
    }

    /**
     * Oculta el panel deslizándolo fuera del borde.
     *
     * @param panel el panel a ocultar, o {@code null} para no hacer nada
     */
    public static void hide(View panel) {
        if (panel == null) {
            return;
        }
        panel.animate().translationX(-resolverAnchoPx(panel)).setDuration(ANIMATION_DURATION_MS)
                .withEndAction(() -> panel.setVisibility(View.GONE)).start();
    }

    /**
     * Resuelve el ancho del panel en píxeles.
     * <p>
     * Usa el ancho medido o, si aún no está medido, un ancho de reserva en DP
     * convertido con la densidad de pantalla.
     * </p>
     *
     * @param panel el panel a medir
     * @return el ancho en píxeles
     */
    private static int resolverAnchoPx(View panel) {
        int width = panel.getWidth();
        if (width <= 0) {
            float densidad = panel.getResources().getDisplayMetrics().density;
            width = Math.round(FALLBACK_PANEL_WIDTH_DP * densidad);
        }
        return width;
    }
}
