package com.moviles.alertamovimiento.domain.usecase;

import static org.junit.Assert.assertEquals;

import com.moviles.alertamovimiento.domain.model.EventoMovimiento;
import com.moviles.alertamovimiento.domain.model.NivelMovimiento;
import com.moviles.alertamovimiento.domain.repository.EventoRepository;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

public class RegistrarEventoUseCaseTest {

    private static final class FakeEventoRepository implements EventoRepository {
        private final List<EventoMovimiento> items = new ArrayList<>();

        @Override
        public List<EventoMovimiento> obtenerEventos() {
            return Collections.unmodifiableList(items);
        }

        @Override
        public void guardarEvento(EventoMovimiento evento) {
            items.add(0, evento);
        }

        @Override
        public void limpiarEventos() {
            items.clear();
        }
    }

    @Test
    public void guardaEventoCuandoNivelRequiereRegistro() {
        FakeEventoRepository repo = new FakeEventoRepository();
        RegistrarEventoUseCase useCase = new RegistrarEventoUseCase(repo);

        EventoMovimiento evento =
                new EventoMovimiento(
                        "1", "26/11/2026", "20:00:00", 1_000L, 1f, 2f, 18f, 8.3f, NivelMovimiento.MOVIMIENTO_FUERTE);

        useCase.ejecutar(evento);

        assertEquals(1, repo.obtenerEventos().size());
        assertEquals(evento, repo.obtenerEventos().get(0));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rechazaEventoNormal() {
        FakeEventoRepository repo = new FakeEventoRepository();
        RegistrarEventoUseCase useCase = new RegistrarEventoUseCase(repo);

        EventoMovimiento normal =
                new EventoMovimiento(
                        "2", "26/11/2026", "20:00:00", 1_000L, 0f, 0f, 9.81f, 0.0f, NivelMovimiento.NORMAL);

        useCase.ejecutar(normal);
    }
}
