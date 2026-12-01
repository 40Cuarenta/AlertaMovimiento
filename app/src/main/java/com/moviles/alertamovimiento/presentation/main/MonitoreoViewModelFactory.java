package com.moviles.alertamovimiento.presentation.main;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.moviles.alertamovimiento.di.AppContainer;
import java.util.Objects;

public final class MonitoreoViewModelFactory implements ViewModelProvider.Factory {

    private final AppContainer appContainer;

    public MonitoreoViewModelFactory(AppContainer appContainer) {
        this.appContainer = Objects.requireNonNull(appContainer, "appContainer");
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(MonitoreoViewModel.class)) {
            return (T)
                    new MonitoreoViewModel(
                            appContainer.getAcelerometroRepository(),
                            appContainer.crearVerificarSensorUseCase(),
                            appContainer.crearEvaluarMovimientoUseCase(),
                            appContainer.crearObtenerEventosUseCase(),
                            appContainer.crearRegistrarEventoUseCase(),
                            appContainer.crearLimpiarEventosUseCase());
        }
        throw new IllegalArgumentException("ViewModel desconocido: " + modelClass.getName());
    }
}
