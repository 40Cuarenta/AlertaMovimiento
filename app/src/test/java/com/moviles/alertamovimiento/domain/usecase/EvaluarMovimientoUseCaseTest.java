package com.moviles.alertamovimiento.domain.usecase;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.moviles.alertamovimiento.domain.model.ConfiguracionUmbrales;
import com.moviles.alertamovimiento.domain.model.EventoMovimiento;
import com.moviles.alertamovimiento.domain.model.LecturaAcelerometro;
import com.moviles.alertamovimiento.domain.model.NivelMovimiento;
import com.moviles.alertamovimiento.domain.model.ResultadoEvaluacion;
import org.junit.Before;
import org.junit.Test;

public class EvaluarMovimientoUseCaseTest {

    private EvaluarMovimientoUseCase useCase;

    @Before
    public void setUp() {
        useCase = new EvaluarMovimientoUseCase(ConfiguracionUmbrales.porDefecto());
    }

    @Test
    public void lecturaEnReposoEsNormalYNoRegistraEvento() {
        LecturaAcelerometro lectura = new LecturaAcelerometro(0f, 0f, 9.81f, 1_000L);

        ResultadoEvaluacion resultado = useCase.ejecutar(lectura);

        assertEquals(NivelMovimiento.NORMAL, resultado.getNivel());
        assertFalse(resultado.debeRegistrarEvento());
        assertNull(resultado.getEventoGenerado());
        assertTrue(resultado.getIntensidad() < 0.1f);
    }

    @Test
    public void lecturaBajoUmbralSeIgnora() {
        // Magnitud ~13.0 -> intensidad neta ~3.19 < 6.0
        LecturaAcelerometro lectura = new LecturaAcelerometro(0f, 0f, 13.0f, 2_000L);

        ResultadoEvaluacion resultado = useCase.ejecutar(lectura);

        assertEquals(NivelMovimiento.NORMAL, resultado.getNivel());
        assertFalse(resultado.debeRegistrarEvento());
    }

    @Test
    public void movimientoFuerteRegistraEventoConFechaHoraYEjes() {
        // Magnitud = 18.0 -> intensidad neta = 8.19 (>= 6.0 y < 14.0)
        LecturaAcelerometro lectura = new LecturaAcelerometro(0f, 0f, 18.0f, 1_700_000_000_000L);

        ResultadoEvaluacion resultado = useCase.ejecutar(lectura);

        assertEquals(NivelMovimiento.MOVIMIENTO_FUERTE, resultado.getNivel());
        assertTrue(resultado.debeRegistrarEvento());
        EventoMovimiento evento = resultado.getEventoGenerado();
        assertNotNull(evento);
        assertFalse(evento.getFecha().isEmpty());
        assertFalse(evento.getHora().isEmpty());
        assertEquals(0f, evento.getX(), 0.001f);
        assertEquals(0f, evento.getY(), 0.001f);
        assertEquals(18.0f, evento.getZ(), 0.001f);
    }

    @Test
    public void intensidadSobreSegundoUmbralClasificaComoPosibleCaida() {
        // Magnitud = 26.0 -> intensidad neta = 16.19 (>= 14.0)
        LecturaAcelerometro lectura = new LecturaAcelerometro(0f, 26.0f, 0f, 5_000L);

        ResultadoEvaluacion resultado = useCase.ejecutar(lectura);

        assertEquals(NivelMovimiento.POSIBLE_CAIDA, resultado.getNivel());
        assertTrue(resultado.debeRegistrarEvento());
        assertEquals(NivelMovimiento.POSIBLE_CAIDA, resultado.getEventoGenerado().getNivel());
    }

    @Test
    public void noRegistraMultiplesEventosConsecutivosDelMismoMovimiento() {
        ResultadoEvaluacion primero =
                useCase.ejecutar(new LecturaAcelerometro(0f, 0f, 18.0f, 1_000L));
        ResultadoEvaluacion segundoMismoPico =
                useCase.ejecutar(new LecturaAcelerometro(0f, 0f, 19.0f, 1_060L));
        ResultadoEvaluacion terceroMismoPico =
                useCase.ejecutar(new LecturaAcelerometro(0f, 0f, 25.0f, 3_000L));

        assertTrue(primero.debeRegistrarEvento());
        assertFalse(segundoMismoPico.debeRegistrarEvento());
        assertFalse(terceroMismoPico.debeRegistrarEvento());
    }

    @Test
    public void respetaVentanaEnfriamientoYPermiteNuevoEventoTrasVolverANormal() {
        assertTrue(useCase.ejecutar(new LecturaAcelerometro(0f, 0f, 18.0f, 1_000L)).debeRegistrarEvento());
        // Regresa a normal en t=1200
        assertFalse(useCase.ejecutar(new LecturaAcelerometro(0f, 0f, 9.81f, 1_200L)).debeRegistrarEvento());
        // Nuevo pico dentro de la ventana de enfriamiento (< 1500 ms desde t=1000) -> ignorado
        assertFalse(useCase.ejecutar(new LecturaAcelerometro(0f, 0f, 18.0f, 2_000L)).debeRegistrarEvento());
        // Regresa a normal en t=2200
        assertFalse(useCase.ejecutar(new LecturaAcelerometro(0f, 0f, 9.81f, 2_200L)).debeRegistrarEvento());
        // Nuevo movimiento tras superar ventana de enfriamiento (t=2600 >= 1000+1500) -> registrado
        assertTrue(useCase.ejecutar(new LecturaAcelerometro(0f, 0f, 18.0f, 2_600L)).debeRegistrarEvento());
    }

    @Test
    public void reiniciarEstadoPermiteDetectarDeInmediato() {
        assertTrue(useCase.ejecutar(new LecturaAcelerometro(0f, 0f, 18.0f, 1_000L)).debeRegistrarEvento());
        useCase.reiniciarEstado();
        assertTrue(useCase.ejecutar(new LecturaAcelerometro(0f, 0f, 18.0f, 1_100L)).debeRegistrarEvento());
    }
}
