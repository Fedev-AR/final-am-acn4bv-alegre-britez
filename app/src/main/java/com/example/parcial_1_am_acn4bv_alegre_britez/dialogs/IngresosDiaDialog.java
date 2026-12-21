package com.example.parcial_1_am_acn4bv_alegre_britez.dialogs;

import android.app.Dialog;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.parcial_1_am_acn4bv_alegre_britez.R;
import com.example.parcial_1_am_acn4bv_alegre_britez.adapters.IngresosDiaAdapter;
import com.example.parcial_1_am_acn4bv_alegre_britez.models.Clase;
import com.example.parcial_1_am_acn4bv_alegre_britez.utils.FechaClase;
import com.example.parcial_1_am_acn4bv_alegre_britez.utils.FormatoMoneda;
import com.example.parcial_1_am_acn4bv_alegre_britez.viewmodels.ClasesViewModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

import com.example.parcial_1_am_acn4bv_alegre_britez.utils.CobrosDia;

public class IngresosDiaDialog extends DialogFragment {

    private ClasesViewModel clasesViewModel;

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {

        View view = getLayoutInflater().inflate(
                R.layout.dialog_ingresos_dia, null
        );

        clasesViewModel = new ViewModelProvider(requireActivity())
                .get(ClasesViewModel.class);

        configurarFecha(view);
        configurarListado(view);
        configurarEventos(view);

        return new AlertDialog.Builder(requireContext())
                .setView(view)
                .create();
    }

    @Override
    public void onStart() {
        super.onStart();

        Dialog dialog = getDialog();

        if (dialog == null) return;

        Window window = dialog.getWindow();

        if (window == null) return;

        GradientDrawable fondo = new GradientDrawable();

        fondo.setColor(
                ContextCompat.getColor(requireContext(), R.color.white)
        );

        fondo.setCornerRadius(
                getResources().getDimension(R.dimen.radio_borde_normal)
        );

        window.setBackgroundDrawable(fondo);

        int margen = getResources().getDimensionPixelSize(
                R.dimen.espacio_grande
        );

        int ancho = getResources().getDisplayMetrics().widthPixels
                - margen * 2;

        window.setLayout(
                ancho,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
    }

    private void configurarFecha(View view) {

        TextView tvFecha = view.findViewById(
                R.id.tvFechaIngresosDia
        );

        SimpleDateFormat formato = new SimpleDateFormat(
                "EEEE d 'de' MMMM",
                Locale.forLanguageTag("es-AR")
        );

        formato.setTimeZone(FechaClase.obtenerZonaHoraria());

        tvFecha.setText(formato.format(new Date()));
    }

    private void configurarListado(View view) {

        RecyclerView recyclerView = view.findViewById(
                R.id.rvIngresosDia
        );

        TextView tvSinCobros = view.findViewById(
                R.id.tvSinCobrosHoy
        );

        TextView tvCantidad = view.findViewById(
                R.id.tvCantidadCobrosDia
        );

        TextView tvTotal = view.findViewById(
                R.id.tvTotalCobradoDia
        );

        ArrayList<Clase> cobrosHoy = CobrosDia.obtenerCobrosHoy(
                clasesViewModel.getClases().getValue()
        );

        recyclerView.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        recyclerView.setAdapter(
                new IngresosDiaAdapter(cobrosHoy)
        );

        recyclerView.setVisibility(
                cobrosHoy.isEmpty() ? View.GONE : View.VISIBLE
        );

        tvSinCobros.setVisibility(
                cobrosHoy.isEmpty() ? View.VISIBLE : View.GONE
        );

        tvCantidad.setText(String.valueOf(cobrosHoy.size()));

        long total = CobrosDia.calcularTotal(cobrosHoy);

        tvTotal.setText(FormatoMoneda.formatear(total));

        limitarAlturaListado(recyclerView);
    }

    private void limitarAlturaListado(RecyclerView recyclerView) {

        recyclerView.post(() -> {

            int alturaMaxima = getResources().getDimensionPixelSize(
                    R.dimen.espacio_extragrandeM
            );

            if (recyclerView.getHeight() > alturaMaxima) {

                ViewGroup.LayoutParams params =
                        recyclerView.getLayoutParams();

                params.height = alturaMaxima;

                recyclerView.setLayoutParams(params);
            }
        });
    }

    private void configurarEventos(View view) {

        view.findViewById(R.id.btnCerrarIngresosDia)
                .setOnClickListener(v -> dismiss());
    }
}
