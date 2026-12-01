package com.moviles.alertamovimiento.domain.usecase;

import com.moviles.alertamovimiento.domain.model.EventoMovimiento;
import com.moviles.alertamovimiento.domain.repository.EventoRepository;
import java.util.List;
import java.util.Objects;

public final class ObtenerEventosUseCase {

    private final EventoRepository eventoRepository;

    public ObtenerEventosUseCase(EventoRepository eventoRepository) {
        this.eventoRepository = Objects.requireNonNull(eventoRepository, "eventoRepository");
    }

    public List<EventoMovimiento> ejecutar() {
        return eventoRepository.obtenerEventos();
    }
}
