package com.eliasbuenosdias.geogas.viewmodels;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.eliasbuenosdias.geogas.api.GasolinerasParser;
import com.eliasbuenosdias.geogas.api.MitecoApiService;
import com.eliasbuenosdias.geogas.models.GasolineraAPI;
import com.eliasbuenosdias.geogas.utils.Favoritos;
import com.eliasbuenosdias.geogas.utils.FiltrosEstado;
import com.eliasbuenosdias.geogas.utils.Filtros;
import com.eliasbuenosdias.geogas.utils.SelectorGasolineras;
import com.eliasbuenosdias.geogas.utils.StringUtil;
import com.eliasbuenosdias.geogas.utils.command.AplicarFiltroCommand;
import com.google.gson.JsonElement;

import org.osmdroid.util.BoundingBox;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * ViewModel que gestiona el estado de las gasolineras y filtros.
 * Sigue el principio de Clean Code de separar la lógica de negocio de la UI.
 */
public class GasStationViewModel extends ViewModel {

    private static final int MAX_HISTORIAL_UNDO = 10;

    private final MutableLiveData<List<GasolineraAPI>> todasLasGasolineras = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<GasolineraAPI>> gasolinerasVisibles = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<LoadState> loadState = new MutableLiveData<>(new LoadState(LoadState.Status.LOADING, 0, ""));

    private List<GasolineraAPI> masterList = new ArrayList<>();
    private List<GasolineraAPI> filteredList = new ArrayList<>();
    private final MutableLiveData<List<String>> provincias = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<String>> municipios = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<String>> marcas = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<BoundingBox> currentViewport = new MutableLiveData<>();
    private SelectorGasolineras selector;
    private Filtros filtros;
    private final Deque<AplicarFiltroCommand> historialUndo = new ArrayDeque<>();
    private int currentProgress = 0;

    public void setFiltros(Filtros filtros) {
        this.filtros = filtros;
    }

    public Filtros getFiltros() {
        return filtros;
    }

    public LiveData<List<GasolineraAPI>> getGasolinerasVisibles() {
        return gasolinerasVisibles;
    }

    public LiveData<LoadState> getLoadState() {
        return loadState;
    }

    public LiveData<List<String>> getProvincias() {
        return provincias;
    }

    public LiveData<List<String>> getMunicipios() {
        return municipios;
    }

    public LiveData<List<String>> getMarcas() {
        return marcas;
    }

    public void setSelector(SelectorGasolineras selector) {
        this.selector = selector;
    }

    public void setViewport(BoundingBox viewport) {
        currentViewport.setValue(viewport);
        updateVisibleGasStations();
    }

    public void loadData(MitecoApiService apiService) {
        updateState(LoadState.Status.LOADING, 10, "status_loading");

        apiService.obtenerGasolineras().enqueue(new Callback<JsonElement>() {
            @Override
            public void onResponse(Call<JsonElement> call, Response<JsonElement> response) {
                if (response.isSuccessful() && response.body() != null) {
                    updateState(LoadState.Status.LOADING, 50, "status_processing");
                    parseJson(response.body());
                    updateState(LoadState.Status.LOADED, 100, "");
                } else {
                    updateState(LoadState.Status.ERROR, "status_error_server");
                }
            }

            @Override
            public void onFailure(Call<JsonElement> call, Throwable t) {
                updateState(LoadState.Status.ERROR, "status_error_connection");
            }
        });
    }

    private void parseJson(JsonElement json) {
        try {
            List<GasolineraAPI> lista = GasolinerasParser.parsear(json);
            masterList = new ArrayList<>(lista);
            filteredList = new ArrayList<>(lista);
            updateVisibleGasStations();
            actualizarListasAutocompletado(lista);
        } catch (Exception e) {
            Log.w("GeoGas", "Error parseando la respuesta de la API", e);
            updateState(LoadState.Status.ERROR, "status_error_parsing");
        }
    }

    private void updateVisibleGasStations() {
        List<GasolineraAPI> dataToFilter = filteredList;
        if (dataToFilter == null)
            return;
        gasolinerasVisibles.postValue(selector != null
                ? selector.seleccionar(dataToFilter, currentViewport.getValue())
                : dataToFilter);
    }

    private void actualizarListasAutocompletado(List<GasolineraAPI> lista) {
        Set<String> setProvincias = new HashSet<>();
        Set<String> setMunicipios = new HashSet<>();
        Set<String> setMarcas = new HashSet<>();

        for (GasolineraAPI g : lista) {
            if (StringUtil.tieneContenido(g.getProvincia()))
                setProvincias.add(g.getProvincia());
            if (StringUtil.tieneContenido(g.getMunicipio()))
                setMunicipios.add(g.getMunicipio());
            if (StringUtil.tieneContenido(g.getRotulo()))
                setMarcas.add(g.getRotulo());
        }

        List<String> listaProvincias = new ArrayList<>(setProvincias);
        List<String> listaMunicipios = new ArrayList<>(setMunicipios);
        List<String> listaMarcas = new ArrayList<>(setMarcas);

        Collections.sort(listaProvincias);
        Collections.sort(listaMunicipios);
        Collections.sort(listaMarcas);

        provincias.postValue(listaProvincias);
        municipios.postValue(listaMunicipios);
        marcas.postValue(listaMarcas);
    }

    public void reaplicarFiltros(Favoritos favoritos) {
        refiltrar(favoritos);
    }

    public void aplicarFiltros(FiltrosEstado estadoNuevo, Favoritos favoritos) {
        if (filtros == null)
            return;
        AplicarFiltroCommand comando = new AplicarFiltroCommand(filtros, estadoNuevo,
                () -> refiltrar(favoritos));
        comando.execute();
        historialUndo.push(comando);
        if (historialUndo.size() > MAX_HISTORIAL_UNDO) {
            historialUndo.removeLast();
        }
    }

    public boolean deshacerUltimoFiltro(Favoritos favoritos) {
        AplicarFiltroCommand comando = historialUndo.poll();
        if (comando == null)
            return false;
        comando.undo();
        return true;
    }

    public boolean puedeDeshacer() {
        return !historialUndo.isEmpty();
    }

    private void refiltrar(Favoritos favoritos) {
        if (filtros == null || !filtros.tieneFiltrosActivos()) {
            filteredList = new ArrayList<>(masterList);
        } else {
            filteredList = filtros.aplicarFiltros(masterList, favoritos);
        }
        updateVisibleGasStations();
    }

    private void updateState(LoadState.Status status, String statusKey) {
        updateState(status, currentProgress, statusKey);
    }

    private void updateState(LoadState.Status status, int progress, String statusKey) {
        currentProgress = progress;
        loadState.setValue(new LoadState(status, progress, statusKey));
    }
}