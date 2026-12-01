package com.moviles.alertamovimiento.domain.usecase;

import com.moviles.alertamovimiento.domain.model.ConfiguracionUmbrales;
import com.moviles.alertamovimiento.domain.model.EventoMovimiento;
import com.moviles.alertamovimiento.domain.model.LecturaAcelerometro;
import com.moviles.alertamovimiento.domain.model.NivelMovimiento;
import com.moviles.alertamovimiento.domain.model.ResultadoEvaluacion;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public final class EvaluarMovimientoUseCase {

    private static final long SIN_EVENTO_PREVIO = -1L;

    private final ConfiguracionUmbrales configuracion;
    private boolean enMovimientoBrusco = false;
    private long ultimoEventoTimestampMs = SIN_EVENTO_PREVIO;

    public EvaluarMovimientoUseCase(ConfiguracionUmbrales configuracion) {
        this.configuracion = Objects.requireNonNull(configuracion, "configuracion");
    }

    public synchronized ResultadoEvaluacion ejecutar(LecturaAcelerometro lectura) {
        Objects.requireNonNull(lectura, "lectura");

        float intensidad = calcularIntensidad(lectura);
        NivelMovimiento nivel = clasificarIntensidad(intensidad);

        if (!nivel.requiereRegistro()) {
            // Solo rearmamos la detección cuando el dispositivo regresa a movimiento normal.
            enMovimientoBrusco = false;
            return new ResultadoEvaluacion(lectura, intensidad, nivel, null);
        }

        if (enMovimientoBrusco || !cooldownCumplido(lectura.getTimestampMs())) {
            return new ResultadoEvaluacion(lectura, intensidad, nivel, null);
        }

        enMovimientoBrusco = true;
        ultimoEventoTimestampMs = lectura.getTimestampMs();
        EventoMovimiento evento = crearEvento(lectura, intensidad, nivel);
        return new ResultadoEvaluacion(lectura, intensidad, nivel, evento);
    }

    public synchronized void reiniciarEstado() {
        enMovimientoBrusco = false;
        ultimoEventoTimestampMs = SIN_EVENTO_PREVIO;
    }

    public float calcularIntensidad(LecturaAcelerometro lectura) {
        double x = lectura.getX();
        double y = lectura.getY();
        double z = lectura.getZ();
        double magnitudTotal = Math.sqrt((x * x) + (y * y) + (z * z));
        return (float) Math.abs(magnitudTotal - ConfiguracionUmbrales.GRAVEDAD_TERRESTRE);
    }

    public NivelMovimiento clasificarIntensidad(float intensidad) {
        if (intensidad >= configuracion.getUmbralPosibleCaida()) {
            return NivelMovimiento.POSIBLE_CAIDA;
        }
        if (intensidad >= configuracion.getUmbralMovimientoFuerte()) {
            return NivelMovimiento.MOVIMIENTO_FUERTE;
        }
        return NivelMovimiento.NORMAL;
    }

    private boolean cooldownCumplido(long timestampActualMs) {
        if (ultimoEventoTimestampMs == SIN_EVENTO_PREVIO) {
            return true;
        }
        return (timestampActualMs - ultimoEventoTimestampMs) >= configuracion.getVentanaEnfriamientoMs();
    }

    private EventoMovimiento crearEvento(
            LecturaAcelerometro lectura, float intensidad, NivelMovimiento nivel) {
        Date instante = new Date(lectura.getTimestampMs());
        SimpleDateFormat formatoFecha = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        SimpleDateFormat formatoHora = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());

        return new EventoMovimiento(
                UUID.randomUUID().toString(),
                formatoFecha.format(instante),
                formatoHora.format(instante),
                lectura.getTimestampMs(),
                lectura.getX(),
                lectura.getY(),
                lectura.getZ(),
                intensidad,
                nivel);
    }
}
