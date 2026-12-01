package com.moviles.alertamovimiento.presentation.main;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.snackbar.Snackbar;
import com.moviles.alertamovimiento.AlertaMovimientoApp;
import com.moviles.alertamovimiento.R;
import com.moviles.alertamovimiento.di.AppContainer;
import com.moviles.alertamovimiento.presentation.eventos.EventosFragment;
import com.moviles.alertamovimiento.presentation.inicio.InicioFragment;
import com.moviles.alertamovimiento.presentation.sensor.SensorFragment;

public final class MainActivity extends AppCompatActivity {

    private static final String TAG_INICIO = "tab_inicio";
    private static final String TAG_SENSOR = "tab_sensor";
    private static final String TAG_EVENTOS = "tab_eventos";
    private static final String KEY_TAB_ACTUAL = "tab_actual";

    private BottomNavigationView bottomNavigationView;
    private TextView tvHeaderTitle;
    private ImageView ivHeaderStatus;
    private Fragment inicioFragment;
    private Fragment sensorFragment;
    private Fragment eventosFragment;
    private String tagActual = TAG_INICIO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        AppContainer container = ((AlertaMovimientoApp) getApplication()).getAppContainer();
        MonitoreoViewModel viewModel =
                new ViewModelProvider(this, new MonitoreoViewModelFactory(container))
                        .get(MonitoreoViewModel.class);

        tvHeaderTitle = findViewById(R.id.tv_header_title);
        ivHeaderStatus = findViewById(R.id.iv_header_status);
        View btnHeaderStatus = findViewById(R.id.btn_header_status);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        inicializarFragments(savedInstanceState);

        btnHeaderStatus.setOnClickListener(v -> navegarASensor());

        bottomNavigationView.setOnItemSelectedListener(
                item -> {
                    int id = item.getItemId();
                    if (id == R.id.nav_inicio) {
                        mostrarFragment(TAG_INICIO);
                        return true;
                    } else if (id == R.id.nav_sensor) {
                        mostrarFragment(TAG_SENSOR);
                        return true;
                    } else if (id == R.id.nav_eventos) {
                        mostrarFragment(TAG_EVENTOS);
                        return true;
                    }
                    return false;
                });

        viewModel
                .getMonitoreoActivo()
                .observe(
                        this,
                        activo -> {
                            boolean enCurso = Boolean.TRUE.equals(activo);
                            int tintRes = enCurso ? R.color.status_normal : R.color.text_primary;
                            ivHeaderStatus.setColorFilter(
                                    ContextCompat.getColor(this, tintRes));
                        });

        viewModel
                .getMensajeUi()
                .observe(
                        this,
                        mensaje -> {
                            if (mensaje == null || mensaje.isEmpty()) {
                                return;
                            }
                            Snackbar.make(bottomNavigationView, mensaje, Snackbar.LENGTH_SHORT)
                                    .setAnchorView(bottomNavigationView)
                                    .show();
                            viewModel.consumirMensajeUi();
                        });
    }

    public void navegarASensor() {
        bottomNavigationView.setSelectedItemId(R.id.nav_sensor);
    }

    private void inicializarFragments(Bundle savedInstanceState) {
        FragmentManager fm = getSupportFragmentManager();
        if (savedInstanceState == null) {
            inicioFragment = new InicioFragment();
            sensorFragment = new SensorFragment();
            eventosFragment = new EventosFragment();

            fm.beginTransaction()
                    .add(R.id.fragment_container, eventosFragment, TAG_EVENTOS)
                    .hide(eventosFragment)
                    .add(R.id.fragment_container, sensorFragment, TAG_SENSOR)
                    .hide(sensorFragment)
                    .add(R.id.fragment_container, inicioFragment, TAG_INICIO)
                    .commit();
            tagActual = TAG_INICIO;
            actualizarTituloCabecera(TAG_INICIO);
        } else {
            tagActual = savedInstanceState.getString(KEY_TAB_ACTUAL, TAG_INICIO);
            inicioFragment = fm.findFragmentByTag(TAG_INICIO);
            sensorFragment = fm.findFragmentByTag(TAG_SENSOR);
            eventosFragment = fm.findFragmentByTag(TAG_EVENTOS);
            mostrarFragment(tagActual);
        }
    }

    private void mostrarFragment(String tagDestino) {
        FragmentManager fm = getSupportFragmentManager();
        FragmentTransaction tx = fm.beginTransaction();

        ocultarSiExiste(tx, inicioFragment);
        ocultarSiExiste(tx, sensorFragment);
        ocultarSiExiste(tx, eventosFragment);

        if (TAG_INICIO.equals(tagDestino) && inicioFragment != null) {
            tx.show(inicioFragment);
        } else if (TAG_SENSOR.equals(tagDestino) && sensorFragment != null) {
            tx.show(sensorFragment);
        } else if (TAG_EVENTOS.equals(tagDestino) && eventosFragment != null) {
            tx.show(eventosFragment);
        }
        tx.commit();
        tagActual = tagDestino;
        actualizarTituloCabecera(tagDestino);
    }

    private void actualizarTituloCabecera(String tag) {
        if (tvHeaderTitle == null) {
            return;
        }
        if (TAG_SENSOR.equals(tag)) {
            tvHeaderTitle.setText(R.string.header_sensor);
        } else if (TAG_EVENTOS.equals(tag)) {
            tvHeaderTitle.setText(R.string.header_eventos);
        } else {
            tvHeaderTitle.setText(R.string.header_inicio);
        }
    }

    private void ocultarSiExiste(FragmentTransaction tx, Fragment fragment) {
        if (fragment != null) {
            tx.hide(fragment);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_TAB_ACTUAL, tagActual);
    }
}
