package com.moviles.alertamovimiento.data.repository;

import com.moviles.alertamovimiento.data.local.SharedPrefsEventoDataSource;
import com.moviles.alertamovimiento.domain.model.EventoMovimiento;
import com.moviles.alertamovimiento.domain.repository.EventoRepository;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;


public final class EventoRepositoryImpl implements EventoRepository {

    private final SharedPrefsEventoDataSource localDataSource;
    private final List<EventoMovimiento> cacheEventos;

    public EventoRepositoryImpl(SharedPrefsEventoDataSource localDataSource) {
        this.localDataSource = Objects.requireNonNull(localDataSource, "localDataSource");
        this.cacheEventos = new ArrayList<>(localDataSource.cargarEventos());
    }

    @Override
    public synchronized List<EventoMovimiento> obtenerEventos() {
        return Collections.unmodifiableList(new ArrayList<>(cacheEventos));
    }

    @Override
    public synchronized void guardarEvento(EventoMovimiento evento) {
        Objects.requireNonNull(evento, "evento");
        cacheEventos.add(0, evento);
        localDataSource.guardarEventos(cacheEventos);
    }

    @Override
    public synchronized void limpiarEventos() {
        cacheEventos.clear();
        localDataSource.limpiar();
    }
}
