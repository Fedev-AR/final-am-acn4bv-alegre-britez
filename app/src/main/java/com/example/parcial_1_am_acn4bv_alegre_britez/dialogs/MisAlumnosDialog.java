package com.example.parcial_1_am_acn4bv_alegre_britez.dialogs;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.parcial_1_am_acn4bv_alegre_britez.R;
import com.example.parcial_1_am_acn4bv_alegre_britez.firebase.FirestoreManager;
import com.example.parcial_1_am_acn4bv_alegre_britez.models.Alumno;
import com.example.parcial_1_am_acn4bv_alegre_britez.viewmodels.AlumnosViewModel;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class MisAlumnosDialog extends DialogFragment {

    private RecyclerView rvNombres;
    private TextView tvSubtitulo;
    private TextView tvSinAlumnos;
    private NombresAdapter adapter;

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        if (dialog.getWindow() != null) {
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }
        return dialog;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_mis_alumnos, container, false);

        rvNombres = view.findViewById(R.id.rvNombresAlumnos);
        tvSubtitulo = view.findViewById(R.id.tvSubtituloCantidadAlumnos);
        tvSinAlumnos = view.findViewById(R.id.tvSinAlumnos);

        rvNombres.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new NombresAdapter();
        rvNombres.setAdapter(adapter);

        view.findViewById(R.id.btnCerrarMisAlumnos).setOnClickListener(v -> dismiss());

        cargarAlumnos();
        return view;
    }

    @Override
    public void onStart() {
        super.onStart();
        if (getDialog() != null && getDialog().getWindow() != null) {
            int ancho = (int) (getResources().getDisplayMetrics().widthPixels * 0.90);
            getDialog().getWindow().setLayout(ancho, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private void cargarAlumnos() {
        AlumnosViewModel vm = new ViewModelProvider(requireActivity()).get(AlumnosViewModel.class);
        ArrayList<Alumno> actuales = vm.getAlumnos().getValue();

        if (actuales != null && !actuales.isEmpty()) {
            mostrarLista(extraerNombres(actuales));
            return;
        }

        new FirestoreManager().obtenerAlumnosDelUsuarioActual(
                requireContext(),
                new FirestoreManager.OnAlumnosCargadosListener() {
                    @Override
                    public void onSuccess(List<Alumno> alumnos) {
                        if (!isAdded()) return;
                        mostrarLista(extraerNombres(alumnos));
                    }

                    @Override
                    public void onFailure(Exception e) {
                        if (!isAdded()) return;
                        mostrarLista(new ArrayList<>());
                    }
                }
        );
    }

    private void mostrarLista(List<String> nombres) {
        int cantidad = nombres.size();
        tvSubtitulo.setText(
                getResources().getQuantityString(R.plurals.cantidad_alumnos, cantidad, cantidad)
        );
        boolean vacio = nombres.isEmpty();
        tvSinAlumnos.setVisibility(vacio ? View.VISIBLE : View.GONE);
        rvNombres.setVisibility(vacio ? View.GONE : View.VISIBLE);
        adapter.setItems(nombres);
    }

    private List<String> extraerNombres(List<Alumno> alumnos) {
        Set<String> vistos = new HashSet<>();
        List<String> nombres = new ArrayList<>();
        if (alumnos != null) {
            for (Alumno a : alumnos) {
                if (a == null || a.getNombre() == null) continue;
                String limpio = a.getNombre().trim();
                if (!limpio.isEmpty() && vistos.add(limpio.toLowerCase(Locale.ROOT))) {
                    nombres.add(limpio);
                }
            }
        }
        Collator collator = Collator.getInstance(Locale.forLanguageTag("es-AR"));
        collator.setStrength(Collator.PRIMARY);
        Collections.sort(nombres, collator);
        return nombres;
    }

    private static class NombresAdapter extends RecyclerView.Adapter<NombresAdapter.Holder> {
        private final List<String> items = new ArrayList<>();

        void setItems(List<String> nuevos) {
            items.clear();
            if (nuevos != null) items.addAll(nuevos);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_alumno_nombre, parent, false);
            v.setClickable(false);
            v.setFocusable(false);
            return new Holder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull Holder holder, int position) {
            holder.tvNombre.setText(items.get(position));
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class Holder extends RecyclerView.ViewHolder {
            final TextView tvNombre;
            Holder(@NonNull View itemView) {
                super(itemView);
                tvNombre = itemView.findViewById(R.id.tvNombreAlumno);
            }
        }
    }
}