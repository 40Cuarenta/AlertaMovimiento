package com.moviles.alertamovimiento.data.local;

import android.content.Context;
import android.content.SharedPreferences;
import com.moviles.alertamovimiento.domain.model.EventoMovimiento;
import com.moviles.alertamovimiento.domain.model.NivelMovimiento;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;


public final class SharedPrefsEventoDataSource {

    private static final String PREFS_NAME = "alerta_movimiento_prefs";
    private static final String KEY_EVENTOS = "eventos_json";

    private final SharedPreferences preferences;

    public SharedPrefsEventoDataSource(Context context) {
        this.preferences =
                context.getApplicationContext()
                        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public List<EventoMovimiento> cargarEventos() {
        String rawJson = preferences.getString(KEY_EVENTOS, "[]");
        List<EventoMovimiento> resultado = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(rawJson);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                NivelMovimiento nivel = NivelMovimiento.valueOf(obj.getString("nivel"));
                resultado.add(
                        new EventoMovimiento(
                                obj.getString("id"),
                                obj.getString("fecha"),
                                obj.getString("hora"),
                                obj.getLong("timestampMs"),
                                (float) obj.getDouble("x"),
                                (float) obj.getDouble("y"),
                                (float) obj.getDouble("z"),
                                (float) obj.getDouble("intensidad"),
                                nivel));
            }
        } catch (JSONException | IllegalArgumentException ignored) {            
            return new ArrayList<>();
        }
        return resultado;
    }

    public void guardarEventos(List<EventoMovimiento> eventos) {
        JSONArray array = new JSONArray();
        for (EventoMovimiento evento : eventos) {
            try {
                JSONObject obj = new JSONObject();
                obj.put("id", evento.getId());
                obj.put("fecha", evento.getFecha());
                obj.put("hora", evento.getHora());
                obj.put("timestampMs", evento.getTimestampMs());
                obj.put("x", evento.getX());
                obj.put("y", evento.getY());
                obj.put("z", evento.getZ());
                obj.put("intensidad", evento.getIntensidad());
                obj.put("nivel", evento.getNivel().name());
                array.put(obj);
            } catch (JSONException ignored) {
                // Ignoramos entradas no serializables sin interrumpir el resto del historial.
            }
        }
        preferences.edit().putString(KEY_EVENTOS, array.toString()).apply();
    }

    public void limpiar() {
        preferences.edit().remove(KEY_EVENTOS).apply();
    }
}
