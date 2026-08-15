package com.eliasbuenosdias.geogas.ui.fragments;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.ImageButton;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.eliasbuenosdias.geogas.R;
import com.eliasbuenosdias.geogas.models.GasolineraAPI;
import com.eliasbuenosdias.geogas.ui.helpers.InsetsHelper;
import com.eliasbuenosdias.geogas.utils.Favoritos;
import com.eliasbuenosdias.geogas.utils.NumericoUtil;
import com.eliasbuenosdias.geogas.utils.StringUtil;

/**
 * Fragmento que gestiona el panel de detalles de una gasolinera.
 * Encapsula la lógica de visualización de precios y datos adicionales.
 */
public class DetailsPanelFragment extends Fragment {

    private static final double PRECIO_BAJO = 1.55;
    private static final double PRECIO_ALTO = 1.75;
    private static final int FAVORITE_ANIMATION_DURATION_MS = 250;
    private static final int CELL_PADDING_DP = 8;

    private TextView tvStationName, tvStationAddress, tvLocation, tvHorario;
    private View horarioContainer;
    private ImageButton btnFavorite, btnClose;
    private TableLayout tableGasolina, tableDiesel, tableAlternativos, tableAdicional;
    private TextView tvMainPrice, tvPriceBadge, tvFeaturedPriceFuel;
    private int favoriteColor = -1;

    private Favoritos favoritos;
    private DetailsListener listener;
    private GasolineraAPI gasolinera;

    private enum PriceClass {
        CHEAP(R.color.price_cheap, R.color.price_cheap_bg, R.string.price_class_cheap),
        MEDIUM(R.color.price_medium, R.color.price_medium_bg, R.string.price_class_medium),
        EXPENSIVE(R.color.price_expensive, R.color.price_expensive_bg, R.string.price_class_expensive);

        final int textColor;
        final int bgColor;
        final int label;

        PriceClass(int textColor, int bgColor, int label) {
            this.textColor = textColor;
            this.bgColor = bgColor;
            this.label = label;
        }

        static PriceClass from(double precio) {
            if (precio <= PRECIO_BAJO)
                return CHEAP;
            if (precio <= PRECIO_ALTO)
                return MEDIUM;
            return EXPENSIVE;
        }
    }

    /**
     * Combustible que se muestra como precio destacado, con su nombre y su precio.
     * Unifica la cadena de prioridad para que el héroe siempre indique qué
     * combustible está destacando.
     */
    private enum CombustibleDestacado {
        GASOLINA_95(R.string.fuel_gasoline_95_e5),
        DIESEL_A(R.string.fuel_diesel_standard),
        GASOLINA_98(R.string.fuel_gasoline_98_e5),
        DIESEL_PREMIUM(R.string.fuel_diesel_premium),
        GLP(R.string.filters_glp);

        final int nombreRes;

        CombustibleDestacado(int nombreRes) {
            this.nombreRes = nombreRes;
        }

        static CombustibleDestacado desde(GasolineraAPI gasolinera) {
            if (StringUtil.tieneContenido(gasolinera.getPrecioGasolina95()))
                return GASOLINA_95;
            if (StringUtil.tieneContenido(gasolinera.getPrecioGasoleoA()))
                return DIESEL_A;
            if (StringUtil.tieneContenido(gasolinera.getPrecioGasolina98()))
                return GASOLINA_98;
            if (StringUtil.tieneContenido(gasolinera.getPrecioGasoleoPremium()))
                return DIESEL_PREMIUM;
            if (StringUtil.tieneContenido(gasolinera.getPrecioGLP()))
                return GLP;
            return null;
        }

        String precio(GasolineraAPI gasolinera) {
            switch (this) {
                case GASOLINA_95:
                    return gasolinera.getPrecioGasolina95();
                case DIESEL_A:
                    return gasolinera.getPrecioGasoleoA();
                case GASOLINA_98:
                    return gasolinera.getPrecioGasolina98();
                case DIESEL_PREMIUM:
                    return gasolinera.getPrecioGasoleoPremium();
                default:
                    return gasolinera.getPrecioGLP();
            }
        }
    }

    public interface DetailsListener {
        void onCloseDetails();

        void onFavoriteToggled(GasolineraAPI gasolinera);
    }

    public void setDetailsListener(DetailsListener listener) {
        this.listener = listener;
    }

    public void setFavoritos(Favoritos favoritos) {
        this.favoritos = favoritos;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.panel_detalles_gasolinera, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initializeViews(view);
    }

    private void initializeViews(View view) {
        tvStationName = view.findViewById(R.id.tv_station_name);
        tvStationAddress = view.findViewById(R.id.tv_station_address);
        tvLocation = view.findViewById(R.id.tv_location);
        tvHorario = view.findViewById(R.id.tv_horario);
        horarioContainer = view.findViewById(R.id.horario_container);
        btnFavorite = view.findViewById(R.id.btn_favorite);
        btnClose = view.findViewById(R.id.btn_close_panel);
        tvMainPrice = view.findViewById(R.id.tv_main_price);
        tvPriceBadge = view.findViewById(R.id.tv_price_badge);
        tvFeaturedPriceFuel = view.findViewById(R.id.tv_featured_price_fuel);

        tableGasolina = view.findViewById(R.id.table_gasolina);
        tableDiesel = view.findViewById(R.id.table_diesel);
        tableAlternativos = view.findViewById(R.id.table_alternativos);
        tableAdicional = view.findViewById(R.id.table_adicional);

        View header = view.findViewById(R.id.header);
        InsetsHelper.applyTopSystemBarPadding(header);

        if (btnClose != null) {
            btnClose.setOnClickListener(v -> {
                if (listener != null)
                    listener.onCloseDetails();
            });
        }

        if (btnFavorite != null) {
            btnFavorite.setOnClickListener(v -> {
                if (gasolinera != null && listener != null) {
                    listener.onFavoriteToggled(gasolinera);
                    updateFavoriteIcon();
                }
            });
        }
    }

    public void setGasolinera(GasolineraAPI gasolinera) {
        this.gasolinera = gasolinera;
        if (getView() == null)
            return;

        tvStationName.setText(gasolinera.getRotulo());
        tvStationAddress.setText(gasolinera.getDireccion());
        tvLocation.setText(getString(R.string.details_location_format, gasolinera.getMunicipio(), gasolinera.getProvincia()));

        if (StringUtil.tieneContenido(gasolinera.getHorario())) {
            tvHorario.setText(gasolinera.getHorario());
            horarioContainer.setVisibility(View.VISIBLE);
        } else {
            horarioContainer.setVisibility(View.GONE);
        }

        updateFavoriteIcon();
        updateHeroPrice();
        fillTables();
    }

    private void updateFavoriteIcon() {
        if (gasolinera == null || favoritos == null || btnFavorite == null)
            return;

        boolean isFav = favoritos.esFavorita(gasolinera.getId());
        int targetColor = ContextCompat.getColor(getContext(),
                isFav ? R.color.price_medium : R.color.textColorSecondary);
        btnFavorite.setImageResource(isFav ? R.drawable.ic_star_filled : R.drawable.ic_star_outline);

        int fromColor = (favoriteColor >= 0) ? favoriteColor : targetColor;
        if (fromColor != targetColor) {
            ValueAnimator colorAnim = ValueAnimator.ofObject(new ArgbEvaluator(), fromColor, targetColor);
            colorAnim.setDuration(FAVORITE_ANIMATION_DURATION_MS);
            colorAnim.addUpdateListener(a -> btnFavorite.setColorFilter((Integer) a.getAnimatedValue()));
            colorAnim.start();
        } else {
            btnFavorite.setColorFilter(targetColor);
        }
        favoriteColor = targetColor;

        btnFavorite.startAnimation(AnimationUtils.loadAnimation(getContext(), R.anim.star_pop));
    }

    private void updateHeroPrice() {
        if (gasolinera == null || tvMainPrice == null || tvPriceBadge == null)
            return;

        CombustibleDestacado combustible = CombustibleDestacado.desde(gasolinera);
        if (combustible == null) {
            tvMainPrice.setText(getString(R.string.price_placeholder));
            tvMainPrice.setTextColor(ContextCompat.getColor(getContext(), R.color.textColorSecondary));
            tvPriceBadge.setVisibility(View.GONE);
            tvFeaturedPriceFuel.setVisibility(View.GONE);
            return;
        }

        String precioStr = combustible.precio(gasolinera);
        double precio = NumericoUtil.parsear(precioStr);
        PriceClass priceClass = PriceClass.from(precio);

        tvMainPrice.setText(getString(R.string.details_price_per_liter, precioStr));
        tvMainPrice.setTextColor(ContextCompat.getColor(getContext(), priceClass.textColor));
        tvPriceBadge.setText(getString(priceClass.label));
        tvPriceBadge.setTextColor(ContextCompat.getColor(getContext(), priceClass.textColor));
        tvPriceBadge.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(getContext(), priceClass.bgColor)));
        tvPriceBadge.setVisibility(View.VISIBLE);
        tvFeaturedPriceFuel.setText(getString(combustible.nombreRes));
        tvFeaturedPriceFuel.setVisibility(View.VISIBLE);
    }

    private void fillTables() {
        tableGasolina.removeAllViews();
        tableDiesel.removeAllViews();
        tableAlternativos.removeAllViews();
        tableAdicional.removeAllViews();

        // Gasolina
        addFilaPrecioSiExiste(tableGasolina, getString(R.string.fuel_gasoline_95_e5), gasolinera.getPrecioGasolina95());
        addFilaPrecioSiExiste(tableGasolina, getString(R.string.fuel_gasoline_95_e10),
                gasolinera.getPrecioGasolina95E10());
        addFilaPrecioSiExiste(tableGasolina, getString(R.string.fuel_gasoline_98_e5), gasolinera.getPrecioGasolina98());
        addFilaPrecioSiExiste(tableGasolina, getString(R.string.fuel_gasoline_98_e10),
                gasolinera.getPrecioGasolina98E10());

        // Diesel
        addFilaPrecioSiExiste(tableDiesel, getString(R.string.fuel_diesel_standard), gasolinera.getPrecioGasoleoA());
        addFilaPrecioSiExiste(tableDiesel, getString(R.string.fuel_diesel_premium),
                gasolinera.getPrecioGasoleoPremium());
        addFilaPrecioSiExiste(tableDiesel, getString(R.string.fuel_diesel_agro), gasolinera.getPrecioGasoleoB());

        // Alternativos
        addFilaPrecioSiExiste(tableAlternativos, getString(R.string.filters_glp), gasolinera.getPrecioGLP());
        addFilaPrecioSiExiste(tableAlternativos, getString(R.string.fuel_gnc), gasolinera.getPrecioGNC());
        addFilaPrecioSiExiste(tableAlternativos, getString(R.string.fuel_gnl), gasolinera.getPrecioGNL());
        addFilaPrecioSiExiste(tableAlternativos, getString(R.string.fuel_hydrogen), gasolinera.getPrecioHidrogeno());

        // Adicional
        addFilaInfoSiExiste(tableAdicional, getString(R.string.info_sale_type), gasolinera.getTipoVenta());
        addFilaInfoSiExiste(tableAdicional, getString(R.string.info_margin), gasolinera.getMargen());
        addFilaInfoSiExiste(tableAdicional, getString(R.string.info_updated), gasolinera.getFecha());
    }

    private void addFilaPrecioSiExiste(TableLayout table, String nombre, String precio) {
        if (StringUtil.tieneContenido(precio)) {
            addFilaPrecio(table, nombre,
                    getString(R.string.details_price_per_liter, precio),
                    NumericoUtil.parsear(precio));
        }
    }

    private void addFilaInfoSiExiste(TableLayout table, String nombre, String valor) {
        if (StringUtil.tieneContenido(valor)) {
            addFilaInfo(table, nombre, valor);
        }
    }

    private void addFilaPrecio(TableLayout table, String nombre, String precio, double valor) {
        TableRow row = new TableRow(getContext());
        TextView tvNombre = createTextView(nombre, R.color.textColorSecondary, false);
        TextView tvPrecio = createTextView(precio, R.color.textColorPrimary, true);
        tvPrecio.setTextColor(ContextCompat.getColor(getContext(), PriceClass.from(valor).textColor));
        tvPrecio.setGravity(Gravity.END);

        row.addView(tvNombre);
        row.addView(tvPrecio);
        table.addView(row);
    }

    private void addFilaInfo(TableLayout table, String nombre, String valor) {
        TableRow row = new TableRow(getContext());
        TextView tvNombre = createTextView(nombre, R.color.textColorSecondary, false);
        TextView tvValor = createTextView(valor, R.color.textColorPrimary, false);
        tvValor.setGravity(Gravity.END);

        row.addView(tvNombre);
        row.addView(tvValor);
        table.addView(row);
    }

    private TextView createTextView(String text, int colorRes, boolean bold) {
        TextView tv = new TextView(getContext());
        tv.setText(text);
        tv.setTextColor(ContextCompat.getColor(getContext(), colorRes));
        int paddingPx = Math.round(CELL_PADDING_DP * getResources().getDisplayMetrics().density);
        tv.setPadding(paddingPx, paddingPx, paddingPx, paddingPx);
        if (bold)
            tv.setTypeface(null, Typeface.BOLD);
        return tv;
    }

}