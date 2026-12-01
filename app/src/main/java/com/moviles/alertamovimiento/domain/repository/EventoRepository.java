package com.moviles.alertamovimiento.domain.repository;

import com.moviles.alertamovimiento.domain.model.EventoMovimiento;
import java.util.List;

public interface EventoRepository {

    List<EventoMovimiento> obtenerEventos();

    void guardarEvento(EventoMovimiento evento);

    void limpiarEventos();
}
