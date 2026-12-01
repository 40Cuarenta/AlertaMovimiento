package com.moviles.alertamovimiento.domain.repository;

import com.moviles.alertamovimiento.domain.model.LecturaAcelerometro;

public interface AcelerometroRepository {

    interface Listener {
        void onLectura(LecturaAcelerometro lectura);
    }

    boolean tieneAcelerometro();

    String obtenerNombreSensor();

    void iniciarMonitoreo(Listener listener);

    void detenerMonitoreo();
}
