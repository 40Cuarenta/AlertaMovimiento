package com.moviles.alertamovimiento.domain.usecase;

import com.moviles.alertamovimiento.domain.repository.AcelerometroRepository;
import java.util.Objects;

public final class VerificarSensorUseCase {

    private final AcelerometroRepository acelerometroRepository;

    public VerificarSensorUseCase(AcelerometroRepository acelerometroRepository) {
        this.acelerometroRepository =
                Objects.requireNonNull(acelerometroRepository, "acelerometroRepository");
    }

    public boolean tieneAcelerometro() {
        return acelerometroRepository.tieneAcelerometro();
    }

    public String obtenerNombreSensor() {
        return acelerometroRepository.obtenerNombreSensor();
    }
}
