package com.moviles.alertamovimiento.domain.usecase;

import com.moviles.alertamovimiento.domain.repository.EventoRepository;
import java.util.Objects;

public final class LimpiarEventosUseCase {

    private final EventoRepository eventoRepository;

    public LimpiarEventosUseCase(EventoRepository eventoRepository) {
        this.eventoRepository = Objects.requireNonNull(eventoRepository, "eventoRepository");
    }

    public void ejecutar() {
        eventoRepository.limpiarEventos();
    }
}
