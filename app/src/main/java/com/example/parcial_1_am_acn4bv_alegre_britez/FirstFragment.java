package com.example.parcial_1_am_acn4bv_alegre_britez;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class FirstFragment extends Fragment {

    private ClasesViewModel clasesViewModel;

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_first, container, false);

        clasesViewModel = new ViewModelProvider(requireActivity()).get(ClasesViewModel.class);

        TextView tvSaludo = view.findViewById(R.id.tvSaludo);
        TextView tvFechaResumen = view.findViewById(R.id.tvFechaResumen);

        tvSaludo.setText("¡Bienvenido!");

        Calendar calendario = Calendar.getInstance();

        SimpleDateFormat formatoFecha = new SimpleDateFormat(
                "EEEE d 'de' MMMM", new Locale("es", "AR")
        );

        tvFechaResumen.setText(formatoFecha.format(calendario.getTime()));

        TextView tvCantidadClasesHoy = view.findViewById(R.id.tvCantidadClasesHoy);

        tvCantidadClasesHoy.setText(String.valueOf(contarClasesHoy()));

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();

        TextView tvCantidadClasesHoy =
                requireView().findViewById(R.id.tvCantidadClasesHoy);

        tvCantidadClasesHoy.setText(
                String.valueOf(contarClasesHoy())
        );

        TextView tvCantidadClasesPendientes =
                requireView().findViewById(R.id.tvCantidadClasesPendientes);

        tvCantidadClasesPendientes.setText(
                String.valueOf(contarClasesPendientes())
        );

    }

    private int contarClasesHoy() {
        SimpleDateFormat formato = new SimpleDateFormat(
                "dd/MM/yyyy", new Locale("es", "AR")
        );

        formato.setTimeZone(
                java.util.TimeZone.getTimeZone("America/Argentina/Buenos_Aires")
        );

        String fechaHoy = formato.format(Calendar.getInstance().getTime());

        int cantidad = 0;

        for (Clase clase : clasesViewModel.getClases()) {
            if (clase.getFecha().equals(fechaHoy)) {
                cantidad++;
            }
        }

        return cantidad;
    }

    private int contarClasesPendientes() {
        SimpleDateFormat formato = new SimpleDateFormat(
                "dd/MM/yyyy", new Locale("es", "AR")
        );

        String fechaHoy = formato.format(Calendar.getInstance().getTime());

        SimpleDateFormat formatoHora = new SimpleDateFormat(
                "HH:mm", new Locale("es", "AR")
        );

        formatoHora.setTimeZone(
                java.util.TimeZone.getTimeZone("America/Argentina/Buenos_Aires")
        );

        String horaActual = formatoHora.format(Calendar.getInstance().getTime());

        android.util.Log.d("HORARIO", "Hora actual: " + horaActual);

        int pendientes = 0;

        for (Clase clase : clasesViewModel.getClases()) {

            if (clase.getFecha().equals(fechaHoy)
                    && clase.getHora().compareTo(horaActual) > 0) {

                pendientes++;
            }
        }

        return pendientes;
    }
}