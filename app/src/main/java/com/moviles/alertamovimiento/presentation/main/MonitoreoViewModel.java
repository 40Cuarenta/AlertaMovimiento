package com.moviles.alertamovimiento.presentation.main;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.moviles.alertamovimiento.domain.model.EventoMovimiento;
import com.moviles.alertamovimiento.domain.model.LecturaAcelerometro;
import com.moviles.alertamovimiento.domain.model.NivelMovimiento;
import com.moviles.alertamovimiento.domain.model.ResultadoEvaluacion;
import com.moviles.alertamovimiento.domain.repository.AcelerometroRepository;
import com.moviles.alertamovimiento.domain.usecase.EvaluarMovimientoUseCase;
import com.moviles.alertamovimiento.domain.usecase.LimpiarEventosUseCase;
import com.moviles.alertamovimiento.domain.usecase.ObtenerEventosUseCase;
import com.moviles.alertamovimiento.domain.usecase.RegistrarEventoUseCase;
import com.moviles.alertamovimiento.domain.usecase.VerificarSensorUseCase;
import java.util.List;
import java.util.Objects;

public final class MonitoreoViewModel extends ViewModel {

    private final AcelerometroRepository acelerometroRepository;
    private final VerificarSensorUseCase verificarSensorUseCase;
    private final EvaluarMovimientoUseCase evaluarMovimientoUseCase;
    private final ObtenerEventosUseCase obtenerEventosUseCase;
    private final RegistrarEventoUseCase registrarEventoUseCase;
    private final LimpiarEventosUseCase limpiarEventosUseCase;

    private final MutableLiveData<Boolean> sensorDisponible = new MutableLiveData<>();
    private final MutableLiveData<String> nombreSensor = new MutableLiveData<>();
    private final MutableLiveData<Boolean> monitoreoActivo = new MutableLiveData<>(false);
    private final MutableLiveData<ResultadoEvaluacion> lecturaActual = new MutableLiveData<>();
    private final MutableLiveData<List<EventoMovimiento>> eventos = new MutableLiveData<>();
    private final MutableLiveData<String> mensajeUi = new MutableLiveData<>();

    public MonitoreoViewModel(
            AcelerometroRepository acelerometroRepository,
            VerificarSensorUseCase verificarSensorUseCase,
            EvaluarMovimientoUseCase evaluarMovimientoUseCase,
            ObtenerEventosUseCase obtenerEventosUseCase,
            RegistrarEventoUseCase registrarEventoUseCase,
            LimpiarEventosUseCase limpiarEventosUseCase) {
        this.acelerometroRepository =
                Objects.requireNonNull(acelerometroRepository, "acelerometroRepository");
        this.verificarSensorUseCase =
                Objects.requireNonNull(verificarSensorUseCase, "verificarSensorUseCase");
        this.evaluarMovimientoUseCase =
                Objects.requireNonNull(evaluarMovimientoUseCase, "evaluarMovimientoUseCase");
        this.obtenerEventosUseCase =
                Objects.requireNonNull(obtenerEventosUseCase, "obtenerEventosUseCase");
        this.registrarEventoUseCase =
                Objects.requireNonNull(registrarEventoUseCase, "registrarEventoUseCase");
        this.limpiarEventosUseCase =
                Objects.requireNonNull(limpiarEventosUseCase, "limpiarEventosUseCase");

        cargarEstadoInicial();
    }

    private void cargarEstadoInicial() {
        sensorDisponible.setValue(verificarSensorUseCase.tieneAcelerometro());
        nombreSensor.setValue(verificarSensorUseCase.obtenerNombreSensor());
        lecturaActual.setValue(
                new ResultadoEvaluacion(
                        new LecturaAcelerometro(0f, 0f, 0f, 0L),
                        0f,
                        NivelMovimiento.NORMAL,
                        null));
        eventos.setValue(obtenerEventosUseCase.ejecutar());
    }

    public LiveData<Boolean> getSensorDisponible() {
        return sensorDisponible;
    }

    public LiveData<String> getNombreSensor() {
        return nombreSensor;
    }

    public LiveData<Boolean> getMonitoreoActivo() {
        return monitoreoActivo;
    }

    public LiveData<ResultadoEvaluacion> getLecturaActual() {
        return lecturaActual;
    }

    public LiveData<List<EventoMovimiento>> getEventos() {
        return eventos;
    }

    public LiveData<String> getMensajeUi() {
        return mensajeUi;
    }

    public void consumirMensajeUi() {
        mensajeUi.setValue(null);
    }

    public void iniciarMonitoreo() {
        if (!verificarSensorUseCase.tieneAcelerometro()) {
            sensorDisponible.setValue(false);
            mensajeUi.setValue("No se encontró acelerómetro en el dispositivo.");
            return;
        }
        if (Boolean.TRUE.equals(monitoreoActivo.getValue())) {
            return;
        }

        evaluarMovimientoUseCase.reiniciarEstado();
        monitoreoActivo.setValue(true);
        acelerometroRepository.iniciarMonitoreo(this::procesarLectura);
        mensajeUi.setValue("Monitoreo iniciado");
    }

    public void detenerMonitoreo() {
        if (!Boolean.TRUE.equals(monitoreoActivo.getValue())) {
            return;
        }
        acelerometroRepository.detenerMonitoreo();
        evaluarMovimientoUseCase.reiniciarEstado();
        monitoreoActivo.setValue(false);
        mensajeUi.setValue("Monitoreo detenido");
    }

    public void limpiarEventos() {
        limpiarEventosUseCase.ejecutar();
        eventos.setValue(obtenerEventosUseCase.ejecutar());
        mensajeUi.setValue("Historial de eventos limpiado");
    }

    private void procesarLectura(LecturaAcelerometro lectura) {
        if (!Boolean.TRUE.equals(monitoreoActivo.getValue())) {
            return;
        }
        ResultadoEvaluacion resultado = evaluarMovimientoUseCase.ejecutar(lectura);
        lecturaActual.postValue(resultado);

        if (resultado.debeRegistrarEvento()) {
            EventoMovimiento evento = resultado.getEventoGenerado();
            registrarEventoUseCase.ejecutar(evento);
            eventos.postValue(obtenerEventosUseCase.ejecutar());
            String prefijo =
                    evento.getNivel() == NivelMovimiento.POSIBLE_CAIDA
                            ? "¡ALERTA CRÍTICA: Posible caída detectada!"
                            : "Alerta: Movimiento fuerte detectado";
            mensajeUi.postValue(prefijo);
        }
    }

    @Override
    protected void onCleared() {
        acelerometroRepository.detenerMonitoreo();
        super.onCleared();
    }
}
