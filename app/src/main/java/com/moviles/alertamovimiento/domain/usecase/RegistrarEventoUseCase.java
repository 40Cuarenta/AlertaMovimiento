package com.moviles.alertamovimiento.domain.usecase;

import com.moviles.alertamovimiento.domain.model.EventoMovimiento;
import com.moviles.alertamovimiento.domain.repository.EventoRepository;
import java.util.Objects;

public final class RegistrarEventoUseCase {

    private final EventoRepository eventoRepository;

    public RegistrarEventoUseCase(EventoRepository eventoRepository) {
        this.eventoRepository = Objects.requireNonNull(eventoRepository, "eventoRepository");
    }

    public void ejecutar(EventoMovimiento evento) {
        Objects.requireNonNull(evento, "evento");
        if (!evento.getNivel().requiereRegistro()) {
            throw new IllegalArgumentException(
                    "Los movimientos normales no deben registrarse como eventos.");
        }
        eventoRepository.guardarEvento(evento);
    }
}
