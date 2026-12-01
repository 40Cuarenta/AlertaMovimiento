package com.moviles.alertamovimiento.presentation.eventos;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.moviles.alertamovimiento.R;
import com.moviles.alertamovimiento.domain.model.EventoMovimiento;
import com.moviles.alertamovimiento.domain.model.NivelMovimiento;
import com.moviles.alertamovimiento.presentation.common.DotMatrixTextView;
import java.util.Locale;

public final class EventoAdapter extends ListAdapter<EventoMovimiento, EventoAdapter.EventoViewHolder> {

    private static final DiffUtil.ItemCallback<EventoMovimiento> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<EventoMovimiento>() {
                @Override
                public boolean areItemsTheSame(
                        @NonNull EventoMovimiento oldItem, @NonNull EventoMovimiento newItem) {
                    return oldItem.getId().equals(newItem.getId());
                }

                @Override
                public boolean areContentsTheSame(
                        @NonNull EventoMovimiento oldItem, @NonNull EventoMovimiento newItem) {
                    return oldItem.equals(newItem);
                }
            };

    public EventoAdapter() {
        super(DIFF_CALLBACK);
    }

    @NonNull
    @Override
    public EventoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view =
                LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.item_evento, parent, false);
        return new EventoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EventoViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static final class EventoViewHolder extends RecyclerView.ViewHolder {

        private final View dotNivel;
        private final TextView tvNivel;
        private final DotMatrixTextView dmIntensidad;
        private final TextView tvFechaHora;
        private final TextView tvEjes;

        EventoViewHolder(@NonNull View itemView) {
            super(itemView);
            dotNivel = itemView.findViewById(R.id.dot_item_nivel);
            tvNivel = itemView.findViewById(R.id.tv_item_nivel);
            dmIntensidad = itemView.findViewById(R.id.dm_item_intensidad);
            tvFechaHora = itemView.findViewById(R.id.tv_item_fecha_hora);
            tvEjes = itemView.findViewById(R.id.tv_item_ejes);
        }

        void bind(EventoMovimiento evento) {
            Context context = itemView.getContext();
            NivelMovimiento nivel = evento.getNivel();
            boolean esCaida = nivel == NivelMovimiento.POSIBLE_CAIDA;

            int colorRes = esCaida ? R.color.status_caida : R.color.status_fuerte;
            dotNivel.setBackgroundTintList(
                    ColorStateList.valueOf(ContextCompat.getColor(context, colorRes)));

            tvNivel.setText(nivel.getEtiqueta());
            dmIntensidad.setText(String.format(Locale.US, "%.2f", evento.getIntensidad()));
            tvFechaHora.setText(
                    String.format(Locale.US, "%s · %s", evento.getFecha(), evento.getHora()));
            tvEjes.setText(
                    String.format(
                            Locale.US,
                            "X %.1f  Y %.1f  Z %.1f",
                            evento.getX(),
                            evento.getY(),
                            evento.getZ()));
        }
    }
}
