package com.moviles.alertamovimiento.domain.model;

import java.util.Objects;


public final class EventoMovimiento {

    private final String id;
    private final String fecha;
    private final String hora;
    private final long timestampMs;
    private final float x;
    private final float y;
    private final float z;
    private final float intensidad;
    private final NivelMovimiento nivel;

    public EventoMovimiento(
            String id,
            String fecha,
            String hora,
            long timestampMs,
            float x,
            float y,
            float z,
            float intensidad,
            NivelMovimiento nivel) {
        this.id = Objects.requireNonNull(id, "id");
        this.fecha = Objects.requireNonNull(fecha, "fecha");
        this.hora = Objects.requireNonNull(hora, "hora");
        this.timestampMs = timestampMs;
        this.x = x;
        this.y = y;
        this.z = z;
        this.intensidad = intensidad;
        this.nivel = Objects.requireNonNull(nivel, "nivel");
    }

    public String getId() {
        return id;
    }

    public String getFecha() {
        return fecha;
    }

    public String getHora() {
        return hora;
    }

    public long getTimestampMs() {
        return timestampMs;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getZ() {
        return z;
    }

    public float getIntensidad() {
        return intensidad;
    }

    public NivelMovimiento getNivel() {
        return nivel;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EventoMovimiento)) return false;
        EventoMovimiento that = (EventoMovimiento) o;
        return timestampMs == that.timestampMs
                && Float.compare(that.x, x) == 0
                && Float.compare(that.y, y) == 0
                && Float.compare(that.z, z) == 0
                && Float.compare(that.intensidad, intensidad) == 0
                && id.equals(that.id)
                && fecha.equals(that.fecha)
                && hora.equals(that.hora)
                && nivel == that.nivel;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, fecha, hora, timestampMs, x, y, z, intensidad, nivel);
    }
}
