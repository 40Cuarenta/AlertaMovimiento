package com.moviles.alertamovimiento.domain.model;

public enum NivelMovimiento {
    NORMAL("Movimiento normal", false),
    MOVIMIENTO_FUERTE("Movimiento fuerte", true),
    POSIBLE_CAIDA("Posible caída", true);

    private final String etiqueta;
    private final boolean requiereRegistro;

    NivelMovimiento(String etiqueta, boolean requiereRegistro) {
        this.etiqueta = etiqueta;
        this.requiereRegistro = requiereRegistro;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean requiereRegistro() {
        return requiereRegistro;
    }
}
