package com.moviles.alertamovimiento.domain.model;

public final class LecturaAcelerometro {

    private final float x;
    private final float y;
    private final float z;
    private final long timestampMs;

    public LecturaAcelerometro(float x, float y, float z, long timestampMs) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.timestampMs = timestampMs;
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

    public long getTimestampMs() {
        return timestampMs;
    }
}
