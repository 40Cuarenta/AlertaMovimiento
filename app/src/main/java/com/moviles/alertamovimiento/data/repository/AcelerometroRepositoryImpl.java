package com.moviles.alertamovimiento.data.repository;

import com.moviles.alertamovimiento.data.sensor.AndroidAcelerometroDataSource;
import com.moviles.alertamovimiento.domain.repository.AcelerometroRepository;
import java.util.Objects;


public final class AcelerometroRepositoryImpl implements AcelerometroRepository {

    private final AndroidAcelerometroDataSource dataSource;

    public AcelerometroRepositoryImpl(AndroidAcelerometroDataSource dataSource) {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource");
    }

    @Override
    public boolean tieneAcelerometro() {
        return dataSource.tieneAcelerometro();
    }

    @Override
    public String obtenerNombreSensor() {
        return dataSource.obtenerNombreSensor();
    }

    @Override
    public void iniciarMonitoreo(Listener listener) {
        dataSource.iniciar(listener);
    }

    @Override
    public void detenerMonitoreo() {
        dataSource.detener();
    }
}
