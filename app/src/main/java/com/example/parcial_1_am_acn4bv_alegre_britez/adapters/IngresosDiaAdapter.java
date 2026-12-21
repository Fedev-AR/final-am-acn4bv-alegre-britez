package com.example.parcial_1_am_acn4bv_alegre_britez.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.parcial_1_am_acn4bv_alegre_britez.R;
import com.example.parcial_1_am_acn4bv_alegre_britez.models.Clase;
import com.example.parcial_1_am_acn4bv_alegre_britez.utils.FormatoMoneda;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class IngresosDiaAdapter extends RecyclerView.Adapter<IngresosDiaAdapter.IngresoViewHolder> {
    private final List<Clase> clases;

    public IngresosDiaAdapter(List<Clase> clases) {
        this.clases = new ArrayList<>(clases);
    }

    @NonNull
    @Override
    public IngresoViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_ingreso_dia, parent, false);

        return new IngresoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull IngresoViewHolder holder, int position) {

        Clase clase = clases.get(position);

        holder.tvTipoClase.setText(
                holder.itemView.getContext().getString(
                        R.string.formato_tipo_clase,
                        clase.getTipoClase().toLowerCase(
                                Locale.forLanguageTag("es-AR")
                        )
                )
        );

        holder.tvDuracion.setText(
                holder.itemView.getContext().getString(
                        R.string.formato_duracion_minutos,
                        clase.getDuracion()
                )
        );

        holder.tvImporte.setText(
                clase.getImporte() != null
                        ? FormatoMoneda.formatear(clase.getImporte())
                        : holder.itemView.getContext().getString(
                        R.string.importe_no_disponible
                )
        );
    }

    @Override
    public int getItemCount() {
        return clases.size();
    }

    static class IngresoViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvTipoClase;
        private final TextView tvDuracion;
        private final TextView tvImporte;

        public IngresoViewHolder(@NonNull View itemView) {
            super(itemView);

            tvTipoClase = itemView.findViewById(
                    R.id.tvTipoClaseIngreso
            );

            tvDuracion = itemView.findViewById(
                    R.id.tvDuracionClaseIngreso
            );

            tvImporte = itemView.findViewById(
                    R.id.tvImporteClaseIngreso
            );
        }
    }


}
