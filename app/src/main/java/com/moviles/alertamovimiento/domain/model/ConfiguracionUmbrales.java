package com.moviles.alertamovimiento.domain.model;


public final class ConfiguracionUmbrales {

    public static final float GRAVEDAD_TERRESTRE = 9.80665f;
    public static final float UMBRAL_MOVIMIENTO_FUERTE_DEFAULT = 6.0f;
    public static final float UMBRAL_POSIBLE_CAIDA_DEFAULT = 14.0f;
    public static final long VENTANA_ENFRIAMIENTO_DEFAULT_MS = 1500L;

    private final float umbralMovimientoFuerte;
    private final float umbralPosibleCaida;
    private final long ventanaEnfriamientoMs;

    public ConfiguracionUmbrales(
            float umbralMovimientoFuerte,
            float umbralPosibleCaida,
            long ventanaEnfriamientoMs) {
        if (umbralMovimientoFuerte <= 0f) {
            throw new IllegalArgumentException("El umbral de movimiento fuerte debe ser positivo.");
        }
        if (umbralPosibleCaida <= umbralMovimientoFuerte) {
            throw new IllegalArgumentException(
                    "El umbral de posible caída debe ser mayor al de movimiento fuerte.");
        }
        if (ventanaEnfriamientoMs < 0L) {
            throw new IllegalArgumentException("La ventana de enfriamiento no puede ser negativa.");
        }
        this.umbralMovimientoFuerte = umbralMovimientoFuerte;
        this.umbralPosibleCaida = umbralPosibleCaida;
        this.ventanaEnfriamientoMs = ventanaEnfriamientoMs;
    }

    public static ConfiguracionUmbrales porDefecto() {
        return new ConfiguracionUmbrales(
                UMBRAL_MOVIMIENTO_FUERTE_DEFAULT,
                UMBRAL_POSIBLE_CAIDA_DEFAULT,
                VENTANA_ENFRIAMIENTO_DEFAULT_MS);
    }

    public float getUmbralMovimientoFuerte() {
        return umbralMovimientoFuerte;
    }

    public float getUmbralPosibleCaida() {
        return umbralPosibleCaida;
    }

    public long getVentanaEnfriamientoMs() {
        return ventanaEnfriamientoMs;
    }
}
