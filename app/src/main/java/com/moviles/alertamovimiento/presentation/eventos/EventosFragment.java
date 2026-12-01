package com.moviles.alertamovimiento.presentation.eventos;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.moviles.alertamovimiento.R;
import com.moviles.alertamovimiento.presentation.common.DotMatrixTextView;
import com.moviles.alertamovimiento.presentation.main.MonitoreoViewModel;

public final class EventosFragment extends Fragment {

    private DotMatrixTextView dmTotal;
    private TextView tvContador;
    private TextView tvVacio;
    private RecyclerView rvEventos;
    private MaterialButton btnLimpiar;
    private EventoAdapter adapter;
    private MonitoreoViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_eventos, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dmTotal = view.findViewById(R.id.dm_eventos_total);
        tvContador = view.findViewById(R.id.tv_eventos_contador);
        tvVacio = view.findViewById(R.id.tv_eventos_vacio);
        rvEventos = view.findViewById(R.id.rv_eventos);
        btnLimpiar = view.findViewById(R.id.btn_limpiar_eventos);

        adapter = new EventoAdapter();
        rvEventos.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvEventos.setAdapter(adapter);

        viewModel = new ViewModelProvider(requireActivity()).get(MonitoreoViewModel.class);

        btnLimpiar.setOnClickListener(v -> confirmarLimpieza());

        viewModel
                .getEventos()
                .observe(
                        getViewLifecycleOwner(),
                        lista -> {
                            int total = lista != null ? lista.size() : 0;
                            dmTotal.setText(String.valueOf(total));
                            tvContador.setText(
                                    total == 1 ? "evento registrado" : "eventos registrados");
                            btnLimpiar.setEnabled(total > 0);
                            btnLimpiar.setAlpha(total > 0 ? 1.0f : 0.45f);
                            tvVacio.setVisibility(total == 0 ? View.VISIBLE : View.GONE);
                            rvEventos.setVisibility(total == 0 ? View.GONE : View.VISIBLE);
                            adapter.submitList(lista);
                        });
    }

    private void confirmarLimpieza() {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.eventos_confirmar_limpiar_titulo)
                .setMessage(R.string.eventos_confirmar_limpiar_msg)
                .setNegativeButton(R.string.accion_cancelar, null)
                .setPositiveButton(
                        R.string.accion_eliminar,
                        (dialog, which) -> viewModel.limpiarEventos())
                .show();
    }
}
