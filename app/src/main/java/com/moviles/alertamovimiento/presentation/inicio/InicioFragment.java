package com.moviles.alertamovimiento.presentation.inicio;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.button.MaterialButton;
import com.moviles.alertamovimiento.R;
import com.moviles.alertamovimiento.domain.model.ConfiguracionUmbrales;
import com.moviles.alertamovimiento.domain.model.EventoMovimiento;
import com.moviles.alertamovimiento.domain.model.NivelMovimiento;
import com.moviles.alertamovimiento.presentation.common.DotMatrixTextView;
import com.moviles.alertamovimiento.presentation.main.MainActivity;
import com.moviles.alertamovimiento.presentation.main.MonitoreoViewModel;
import java.util.Locale;

public final class InicioFragment extends Fragment {

    private DotMatrixTextView dmTotalEventos;
    private DotMatrixTextView dmTotalCaidas;
    private DotMatrixTextView dmEstadoMonitoreo;
    private DotMatrixTextView dmHardwareStatus;
    private SageOrbView sageOrbView;
    private TextView tvEstadoSensor;
    private TextView tvNombreSensor;
    private View dotHardware;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_inicio, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        float fuerte = ConfiguracionUmbrales.UMBRAL_MOVIMIENTO_FUERTE_DEFAULT;
        float caida = ConfiguracionUmbrales.UMBRAL_POSIBLE_CAIDA_DEFAULT;
        DotMatrixTextView normal = view.findViewById(R.id.dm_umbral_normal);
        DotMatrixTextView umbralFuerte = view.findViewById(R.id.dm_umbral_fuerte);
        DotMatrixTextView umbralCaida = view.findViewById(R.id.dm_umbral_caida);
        String limiteNormal = String.format(Locale.US, "%.1f", fuerte);
        normal.setText(limiteNormal);
        umbralFuerte.setText(limiteNormal + "+");
        umbralCaida.setText(String.format(Locale.US, "%.0f+", caida));

        dmTotalEventos = view.findViewById(R.id.dm_inicio_total_eventos);
        dmTotalCaidas = view.findViewById(R.id.dm_inicio_total_caidas);
        dmEstadoMonitoreo = view.findViewById(R.id.dm_inicio_estado_monitoreo);
        dmHardwareStatus = view.findViewById(R.id.dm_inicio_hardware_status);
        sageOrbView = view.findViewById(R.id.sage_orb_view);
        tvEstadoSensor = view.findViewById(R.id.tv_inicio_estado_sensor);
        tvNombreSensor = view.findViewById(R.id.tv_inicio_nombre_sensor);
        dotHardware = view.findViewById(R.id.dot_inicio_hardware);

        MaterialButton btnPillSensor = view.findViewById(R.id.btn_inicio_pill_sensor);
        MaterialButton btnIrSensor = view.findViewById(R.id.btn_inicio_ir_sensor);
        View orbContainer = view.findViewById(R.id.orb_inicio_container);

        MonitoreoViewModel viewModel =
                new ViewModelProvider(requireActivity()).get(MonitoreoViewModel.class);

        View.OnClickListener irASensorListener =
                v -> {
                    if (getActivity() instanceof MainActivity) {
                        ((MainActivity) getActivity()).navegarASensor();
                    }
                };
        btnPillSensor.setOnClickListener(irASensorListener);
        btnIrSensor.setOnClickListener(irASensorListener);
        orbContainer.setOnClickListener(irASensorListener);

        viewModel
                .getSensorDisponible()
                .observe(
                        getViewLifecycleOwner(),
                        disponible -> actualizarEstadoOrbYHardware(viewModel));

        viewModel
                .getMonitoreoActivo()
                .observe(
                        getViewLifecycleOwner(),
                        activo -> {
                            boolean enCurso = Boolean.TRUE.equals(activo);
                            dmEstadoMonitoreo.setText(enCurso ? "ON" : "OFF");
                            actualizarEstadoOrbYHardware(viewModel);
                        });

        viewModel.getNombreSensor().observe(getViewLifecycleOwner(), tvNombreSensor::setText);

        viewModel
                .getEventos()
                .observe(
                        getViewLifecycleOwner(),
                        lista -> {
                            int total = lista != null ? lista.size() : 0;
                            int caidas = 0;
                            if (lista != null) {
                                for (EventoMovimiento evento : lista) {
                                    if (evento.getNivel() == NivelMovimiento.POSIBLE_CAIDA) {
                                        caidas++;
                                    }
                                }
                            }
                            dmTotalEventos.setText(String.valueOf(total));
                            dmTotalCaidas.setText(String.valueOf(caidas));
                        });
    }

    private void actualizarEstadoOrbYHardware(MonitoreoViewModel viewModel) {
        boolean disponible = Boolean.TRUE.equals(viewModel.getSensorDisponible().getValue());
        boolean activo = Boolean.TRUE.equals(viewModel.getMonitoreoActivo().getValue());

        sageOrbView.setEstado(disponible, activo);
        dmHardwareStatus.setText(disponible ? (activo ? "ON" : "OK") : "NO");
        tvEstadoSensor.setText(
                disponible
                        ? R.string.inicio_sensor_disponible
                        : R.string.inicio_sensor_no_disponible);

        int dotColor =
                disponible
                        ? 0xFFE6FFF2
                        : ContextCompat.getColor(requireContext(), R.color.status_caida);
        dotHardware.setBackgroundTintList(ColorStateList.valueOf(dotColor));
    }
}
