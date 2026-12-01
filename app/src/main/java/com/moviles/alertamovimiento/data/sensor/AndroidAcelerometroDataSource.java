package com.moviles.alertamovimiento.data.sensor;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import com.moviles.alertamovimiento.domain.model.LecturaAcelerometro;
import com.moviles.alertamovimiento.domain.repository.AcelerometroRepository;


public final class AndroidAcelerometroDataSource {

    private final SensorManager sensorManager;
    private final Sensor acelerometro;
    private SensorEventListener activeListener;

    public AndroidAcelerometroDataSource(Context context) {
        Context appContext = context.getApplicationContext();
        this.sensorManager = (SensorManager) appContext.getSystemService(Context.SENSOR_SERVICE);
        this.acelerometro =
                sensorManager != null
                        ? sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
                        : null;
    }

    public boolean tieneAcelerometro() {
        return sensorManager != null && acelerometro != null;
    }

    public String obtenerNombreSensor() {
        if (!tieneAcelerometro()) {
            return "Acelerómetro no disponible";
        }
        return acelerometro.getName();
    }

    public synchronized void iniciar(AcelerometroRepository.Listener listener) {
        if (!tieneAcelerometro() || listener == null) {
            return;
        }
        detener();

        activeListener =
                new SensorEventListener() {
                    @Override
                    public void onSensorChanged(SensorEvent event) {
                        if (event.values == null || event.values.length < 3) {
                            return;
                        }
                        LecturaAcelerometro lectura =
                                new LecturaAcelerometro(
                                        event.values[0],
                                        event.values[1],
                                        event.values[2],
                                        System.currentTimeMillis());
                        listener.onLectura(lectura);
                    }

                    @Override
                    public void onAccuracyChanged(Sensor sensor, int accuracy) {                        
                    }
                };

        sensorManager.registerListener(activeListener, acelerometro, SensorManager.SENSOR_DELAY_UI);
    }

    public synchronized void detener() {
        if (sensorManager != null && activeListener != null) {
            sensorManager.unregisterListener(activeListener);
            activeListener = null;
        }
    }
}
