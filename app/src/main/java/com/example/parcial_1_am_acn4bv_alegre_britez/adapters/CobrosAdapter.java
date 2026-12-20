package com.example.parcial_1_am_acn4bv_alegre_britez.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.parcial_1_am_acn4bv_alegre_britez.R;
import com.example.parcial_1_am_acn4bv_alegre_britez.models.Clase;
import com.example.parcial_1_am_acn4bv_alegre_britez.utils.FechaClase;
import com.example.parcial_1_am_acn4bv_alegre_britez.utils.FormatoMoneda;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

import android.content.Context;

import androidx.core.content.ContextCompat;

import android.content.res.ColorStateList;

import com.example.parcial_1_am_acn4bv_alegre_britez.models.Alumno;
import com.example.parcial_1_am_acn4bv_alegre_britez.utils.AvatarAlumno;

import java.util.HashMap;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;


public class CobrosAdapter extends RecyclerView.Adapter<CobrosAdapter.CobroViewHolder> {

    private final List<Clase> clases = new ArrayList<>();
    private final Map<String, String> coloresAlumnos = new HashMap<>();
    private final Set<String> cobrosEnProceso = new HashSet<>();
    private final OnCobroClickListener listener;

    public interface OnCobroClickListener {
        void onRegistrarCobro(Clase clase);
    }

    public CobrosAdapter(OnCobroClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public CobroViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cobro, parent, false);

        return new CobroViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull CobroViewHolder holder, int position) {

        Clase clase = clases.get(position);
        Context context = holder.itemView.getContext();

        holder.tvAvatarCobro.setText(
                AvatarAlumno.obtenerIniciales(
                        context,
                        clase.getAlumno()
                )
        );

        String colorHex = coloresAlumnos.get(clase.getAlumno());

        holder.tvAvatarCobro.setBackgroundTintList(
                ColorStateList.valueOf(
                        AvatarAlumno.obtenerColor(context, colorHex)
                )
        );

        holder.tvAvatarCobro.setTextColor(
                ContextCompat.getColor(context, R.color.white)
        );

        holder.tvNombreAlumnoCobro.setText(clase.getAlumno());

        if (clase.getImporte() != null) {

            holder.tvImporteCobro.setText(
                    FormatoMoneda.formatear(clase.getImporte())
            );

        } else {

            holder.tvImporteCobro.setText(R.string.importe_no_disponible);
        }

        holder.tvDetalleClaseCobro.setText(
                context.getString(
                        R.string.formato_detalle_cobro,
                        clase.getHora(),
                        FechaClase.formatearFechaCorta(clase),
                        clase.getTipoClase()
                )
        );

        if (clase.isCobrado()) {

            holder.tvEstadoCobro.setText(R.string.estado_cobro_cobrado);

            holder.tvEstadoCobro.setTextColor(ContextCompat.getColor(context, R.color.fondo_chip_activo));

            holder.btnRegistrarCobro.setVisibility(View.GONE);

        } else {

            holder.tvEstadoCobro.setText(R.string.estado_cobro_pendiente);

            holder.tvEstadoCobro.setTextColor(ContextCompat.getColor(context, R.color.acceso_ver_ingresos));

            holder.btnRegistrarCobro.setVisibility(View.VISIBLE);
        }

        holder.btnRegistrarCobro.setEnabled(
                clase.getId() != null
                        && !clase.isCobrado()
                        && clase.getImporte() != null
                        && clase.getImporte() > 0
                        && !cobrosEnProceso.contains(clase.getId())
        );

        holder.btnRegistrarCobro.setOnClickListener(
                v -> listener.onRegistrarCobro(clase)
        );
    }

    @Override
    public int getItemCount() {
        return clases.size();
    }

    public void actualizarClases(List<Clase> nuevasClases) {

        clases.clear();

        if (nuevasClases != null) {
            clases.addAll(nuevasClases);
        }

        notifyDataSetChanged();
    }

    public void actualizarAlumnos(List<Alumno> alumnos) {

        coloresAlumnos.clear();

        if (alumnos != null) {
            for (Alumno alumno : alumnos) {
                coloresAlumnos.put(
                        alumno.getNombre(),
                        alumno.getColorAvatar()
                );
            }
        }

        notifyDataSetChanged();
    }

    public void establecerCobroEnProceso(String idClase, boolean enProceso) {

        if (enProceso) {
            cobrosEnProceso.add(idClase);
        } else {
            cobrosEnProceso.remove(idClase);
        }

        for (int i = 0; i < clases.size(); i++) {

            if (idClase.equals(clases.get(i).getId())) {

                notifyItemChanged(i);

                break;
            }
        }
    }

    public static class CobroViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvAvatarCobro;
        private final TextView tvNombreAlumnoCobro;
        private final TextView tvImporteCobro;
        private final TextView tvDetalleClaseCobro;
        private final TextView tvEstadoCobro;
        private final MaterialButton btnRegistrarCobro;

        public CobroViewHolder(@NonNull View itemView) {
            super(itemView);

            tvAvatarCobro = itemView.findViewById(R.id.tvAvatarCobro);
            tvNombreAlumnoCobro = itemView.findViewById(R.id.tvNombreAlumnoCobro);
            tvImporteCobro = itemView.findViewById(R.id.tvImporteCobro);
            tvDetalleClaseCobro = itemView.findViewById(R.id.tvDetalleClaseCobro);
            tvEstadoCobro = itemView.findViewById(R.id.tvEstadoCobro);
            btnRegistrarCobro = itemView.findViewById(R.id.btnRegistrarCobro);
        }
    }

}
