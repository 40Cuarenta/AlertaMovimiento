package com.moviles.alertamovimiento.domain.model;

public final class ResultadoEvaluacion {

    private final LecturaAcelerometro lectura;
    private final float intensidad;
    private final NivelMovimiento nivel;
    private final EventoMovimiento eventoGenerado;

    public ResultadoEvaluacion(
            LecturaAcelerometro lectura,
            float intensidad,
            NivelMovimiento nivel,
            EventoMovimiento eventoGenerado) {
        this.lectura = lectura;
        this.intensidad = intensidad;
        this.nivel = nivel;
        this.eventoGenerado = eventoGenerado;
    }

    public LecturaAcelerometro getLectura() {
        return lectura;
    }

    public float getIntensidad() {
        return intensidad;
    }

    public NivelMovimiento getNivel() {
        return nivel;
    }

    public boolean debeRegistrarEvento() {
        return eventoGenerado != null;
    }

    public EventoMovimiento getEventoGenerado() {
        return eventoGenerado;
    }
}
