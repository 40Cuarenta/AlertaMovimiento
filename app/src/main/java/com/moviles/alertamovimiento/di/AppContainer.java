package com.moviles.alertamovimiento.di;

import android.content.Context;
import com.moviles.alertamovimiento.data.local.SharedPrefsEventoDataSource;
import com.moviles.alertamovimiento.data.repository.AcelerometroRepositoryImpl;
import com.moviles.alertamovimiento.data.repository.EventoRepositoryImpl;
import com.moviles.alertamovimiento.data.sensor.AndroidAcelerometroDataSource;
import com.moviles.alertamovimiento.domain.model.ConfiguracionUmbrales;
import com.moviles.alertamovimiento.domain.repository.AcelerometroRepository;
import com.moviles.alertamovimiento.domain.repository.EventoRepository;
import com.moviles.alertamovimiento.domain.usecase.EvaluarMovimientoUseCase;
import com.moviles.alertamovimiento.domain.usecase.LimpiarEventosUseCase;
import com.moviles.alertamovimiento.domain.usecase.ObtenerEventosUseCase;
import com.moviles.alertamovimiento.domain.usecase.RegistrarEventoUseCase;
import com.moviles.alertamovimiento.domain.usecase.VerificarSensorUseCase;


public final class AppContainer {

    private final ConfiguracionUmbrales configuracionUmbrales;
    private final AcelerometroRepository acelerometroRepository;
    private final EventoRepository eventoRepository;

    public AppContainer(Context context) {
        this.configuracionUmbrales = ConfiguracionUmbrales.porDefecto();

        AndroidAcelerometroDataSource sensorDataSource =
                new AndroidAcelerometroDataSource(context);
        SharedPrefsEventoDataSource localDataSource =
                new SharedPrefsEventoDataSource(context);

        this.acelerometroRepository = new AcelerometroRepositoryImpl(sensorDataSource);
        this.eventoRepository = new EventoRepositoryImpl(localDataSource);
    }

    public AcelerometroRepository getAcelerometroRepository() {
        return acelerometroRepository;
    }

    public VerificarSensorUseCase crearVerificarSensorUseCase() {
        return new VerificarSensorUseCase(acelerometroRepository);
    }

    public EvaluarMovimientoUseCase crearEvaluarMovimientoUseCase() {
        return new EvaluarMovimientoUseCase(configuracionUmbrales);
    }

    public ObtenerEventosUseCase crearObtenerEventosUseCase() {
        return new ObtenerEventosUseCase(eventoRepository);
    }

    public RegistrarEventoUseCase crearRegistrarEventoUseCase() {
        return new RegistrarEventoUseCase(eventoRepository);
    }

    public LimpiarEventosUseCase crearLimpiarEventosUseCase() {
        return new LimpiarEventosUseCase(eventoRepository);
    }
}
