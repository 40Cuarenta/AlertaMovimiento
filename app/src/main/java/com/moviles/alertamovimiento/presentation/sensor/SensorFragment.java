package com.moviles.alertamovimiento.presentation.sensor;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.button.MaterialButton;
import com.moviles.alertamovimiento.R;
import com.moviles.alertamovimiento.domain.model.ConfiguracionUmbrales;
import com.moviles.alertamovimiento.domain.model.LecturaAcelerometro;
import com.moviles.alertamovimiento.domain.model.NivelMovimiento;
import com.moviles.alertamovimiento.domain.model.ResultadoEvaluacion;
import com.moviles.alertamovimiento.presentation.common.DotMatrixTextView;
import com.moviles.alertamovimiento.presentation.main.MonitoreoViewModel;
import java.util.Locale;

public final class SensorFragment extends Fragment {

    private TextView tvAvisoHardware;
    private TextView tvEstadoMonitoreo;
    private TextView tvNivelBadge;
    private View dotSensorNivel;
    private DotMatrixTextView dmEjeX;
    private DotMatrixTextView dmEjeY;
    private DotMatrixTextView dmEjeZ;
    private DotMatrixTextView dmIntensidad;
    private RgbActivityOrbView rgbOrbView;
    private IntensidadChartView chartIntensidad;
    private MaterialButton btnIniciar;
    private MaterialButton btnDetener;

    private MonitoreoViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_sensor, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TextView umbrales = view.findViewById(R.id.tv_sensor_umbrales);
        umbrales.setText(getString(
                R.string.sensor_umbrales,
                Float.toString(ConfiguracionUmbrales.UMBRAL_MOVIMIENTO_FUERTE_DEFAULT),
                Float.toString(ConfiguracionUmbrales.UMBRAL_POSIBLE_CAIDA_DEFAULT)));

        tvAvisoHardware = view.findViewById(R.id.tv_sensor_aviso_hardware);
        tvEstadoMonitoreo = view.findViewById(R.id.tv_sensor_estado_monitoreo);
        tvNivelBadge = view.findViewById(R.id.tv_sensor_nivel_badge);
        dotSensorNivel = view.findViewById(R.id.dot_sensor_nivel);
        dmEjeX = view.findViewById(R.id.dm_eje_x);
        dmEjeY = view.findViewById(R.id.dm_eje_y);
        dmEjeZ = view.findViewById(R.id.dm_eje_z);
        dmIntensidad = view.findViewById(R.id.dm_sensor_intensidad);
        rgbOrbView = view.findViewById(R.id.rgb_orb_view);
        chartIntensidad = view.findViewById(R.id.chart_intensidad);
        btnIniciar = view.findViewById(R.id.btn_iniciar);
        btnDetener = view.findViewById(R.id.btn_detener);

        viewModel = new ViewModelProvider(requireActivity()).get(MonitoreoViewModel.class);

        btnIniciar.setOnClickListener(v -> viewModel.iniciarMonitoreo());
        btnDetener.setOnClickListener(v -> viewModel.detenerMonitoreo());

        viewModel
                .getSensorDisponible()
                .observe(getViewLifecycleOwner(), disponible -> actualizarControles());

        viewModel
                .getMonitoreoActivo()
                .observe(
                        getViewLifecycleOwner(),
                        activo -> {
                            boolean enCurso = Boolean.TRUE.equals(activo);
                            tvEstadoMonitoreo.setText(
                                    enCurso
                                            ? R.string.sensor_estado_activo
                                            : R.string.sensor_estado_detenido);
                            chartIntensidad.setActivo(enCurso);
                            if (!enCurso) {
                                rgbOrbView.setEstado(false, 0f);
                                tvNivelBadge.setText(R.string.sensor_estado_detenido);
                                dotSensorNivel.setBackgroundTintList(
                                        ColorStateList.valueOf(0xFF9AA9A1));
                            } else {
                                ResultadoEvaluacion actual = viewModel.getLecturaActual().getValue();
                                float intensidadActual =
                                        actual != null ? actual.getIntensidad() : 0f;
                                rgbOrbView.setEstado(true, intensidadActual);
                            }
                            actualizarControles();
                        });

        viewModel
                .getLecturaActual()
                .observe(getViewLifecycleOwner(), this::renderizarLectura);
    }

    private void actualizarControles() {
        boolean disponible = Boolean.TRUE.equals(viewModel.getSensorDisponible().getValue());
        boolean activo = Boolean.TRUE.equals(viewModel.getMonitoreoActivo().getValue());

        tvAvisoHardware.setVisibility(disponible ? View.GONE : View.VISIBLE);
        btnIniciar.setEnabled(disponible && !activo);
        btnIniciar.setAlpha(btnIniciar.isEnabled() ? 1.0f : 0.45f);
        btnDetener.setEnabled(activo);
        btnDetener.setAlpha(btnDetener.isEnabled() ? 1.0f : 0.45f);
    }

    private void renderizarLectura(ResultadoEvaluacion resultado) {
        if (resultado == null) {
            return;
        }
        LecturaAcelerometro lectura = resultado.getLectura();
        dmEjeX.setText(String.format(Locale.US, "%.2f", lectura.getX()));
        dmEjeY.setText(String.format(Locale.US, "%.2f", lectura.getY()));
        dmEjeZ.setText(String.format(Locale.US, "%.2f", lectura.getZ()));

        float intensidad = resultado.getIntensidad();
        dmIntensidad.setText(String.format(Locale.US, "%.2f", intensidad));

        if (!Boolean.TRUE.equals(viewModel.getMonitoreoActivo().getValue())) {
            return;
        }

        rgbOrbView.setEstado(true, intensidad);
        chartIntensidad.agregarMuestra(intensidad);

        NivelMovimiento nivel = resultado.getNivel();
        tvNivelBadge.setText(nivel.getEtiqueta());
        int dotColor;
        if (nivel == NivelMovimiento.POSIBLE_CAIDA) {
            dotColor = 0xFFFB7185;
        } else if (nivel == NivelMovimiento.MOVIMIENTO_FUERTE) {
            dotColor = 0xFFF59E0B;
        } else {
            dotColor = 0xFF6EE7B7;
        }
        dotSensorNivel.setBackgroundTintList(ColorStateList.valueOf(dotColor));
    }
}
