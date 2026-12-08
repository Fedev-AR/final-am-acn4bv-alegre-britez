package com.example.parcial_1_am_acn4bv_alegre_britez.fragments;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.parcial_1_am_acn4bv_alegre_britez.R;
import com.example.parcial_1_am_acn4bv_alegre_britez.dialogs.NuevaClaseBottomSheet;
import com.example.parcial_1_am_acn4bv_alegre_britez.dialogs.NuevoAlumnoDialog;
import com.example.parcial_1_am_acn4bv_alegre_britez.models.Clase;
import com.example.parcial_1_am_acn4bv_alegre_britez.viewmodels.ClasesViewModel;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class FirstFragment extends Fragment {

    private ClasesViewModel clasesViewModel;

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_first, container, false);

        clasesViewModel = new ViewModelProvider(requireActivity()).get(ClasesViewModel.class);

        TextView tvCantidadAlumnos = view.findViewById(R.id.tvCantidadAlumnos);
        TextView tvSaludo = view.findViewById(R.id.tvSaludo);
        TextView tvFechaResumen = view.findViewById(R.id.tvFechaResumen);

        tvSaludo.setText(R.string.bienvenida);

        Calendar calendario = Calendar.getInstance();

        SimpleDateFormat formatoFecha = new SimpleDateFormat(
                "EEEE d 'de' MMMM", new Locale("es", "AR")
        );

        tvFechaResumen.setText(formatoFecha.format(calendario.getTime()));

        View accesoNuevaClase = view.findViewById(R.id.accesoNuevaClase);

        accesoNuevaClase.setOnClickListener(v -> {
            NuevaClaseBottomSheet modal = new NuevaClaseBottomSheet();
            modal.show(getParentFragmentManager(), "NuevaClaseBottomSheet");
        });

        View accesoAgregarAlumno = view.findViewById(R.id.accesoAgregarAlumno);

        accesoAgregarAlumno.setOnClickListener(v -> {
            NuevoAlumnoDialog dialog = new NuevoAlumnoDialog(
                    requireActivity(),
                    null
            );
            dialog.mostrar();
        });

        return view;
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        clasesViewModel.getClases().observe(getViewLifecycleOwner(), lista -> {
            actualizarInicio(view);
        });
    }

    @Override
    public void onResume() {
        super.onResume();

        actualizarInicio(requireView());
    }

    private void actualizarInicio(View view) {

        TextView tvCantidadAlumnos =
                view.findViewById(R.id.tvCantidadAlumnos);

        tvCantidadAlumnos.setText(
                String.valueOf(contarAlumnosHoy())
        );

        TextView tvCantidadClasesHoy =
                view.findViewById(R.id.tvCantidadClasesHoy);

        tvCantidadClasesHoy.setText(
                String.valueOf(contarClasesHoy())
        );

        TextView tvCantidadClasesPendientes =
                view.findViewById(R.id.tvCantidadClasesPendientes);

        tvCantidadClasesPendientes.setText(
                String.valueOf(contarClasesPendientes())
        );

        mostrarProximaClase(view);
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

        for (Clase clase : clasesViewModel.getClases().getValue()) {
            if (clase.getFecha().equals(fechaHoy)) {
                cantidad++;
            }
        }

        return cantidad;
    }

    private int contarAlumnosHoy() {

        SimpleDateFormat formato = new SimpleDateFormat(
                "dd/MM/yyyy", new Locale("es", "AR")
        );

        formato.setTimeZone(
                TimeZone.getTimeZone("America/Argentina/Buenos_Aires")
        );

        String fechaHoy = formato.format(new Date());

        java.util.Set<String> alumnosHoy = new java.util.HashSet<>();

        for (Clase clase : clasesViewModel.getClases().getValue()) {

            if (clase.getFecha().equals(fechaHoy)) {
                alumnosHoy.add(clase.getAlumno().trim().toLowerCase(Locale.ROOT));
            }
        }

        return alumnosHoy.size();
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

        for (Clase clase : clasesViewModel.getClases().getValue()) {

            if (clase.getFecha().equals(fechaHoy)
                    && clase.getHora().compareTo(horaActual) > 0) {

                pendientes++;
            }
        }

        return pendientes;
    }

    private Clase obtenerProximaClase() {
        Clase proximaClase = null;
        Date fechaProxima = null;

        SimpleDateFormat formato = new SimpleDateFormat(
                "dd/MM/yyyy HH:mm", Locale.getDefault()
        );

        formato.setTimeZone(
                TimeZone.getTimeZone("America/Argentina/Buenos_Aires")
        );

        formato.setLenient(false);

        Date ahora = new Date();

        for (Clase clase : clasesViewModel.getClases().getValue()) {

            try {
                Date fechaClase = formato.parse(
                        clase.getFecha() + " " + clase.getHora()
                );

                if (fechaClase != null && fechaClase.after(ahora)) {

                    if (fechaProxima == null ||
                            fechaClase.before(fechaProxima)) {

                        fechaProxima = fechaClase;
                        proximaClase = clase;
                    }
                }
            } catch (ParseException e) {
                Log.e("FirstFragment", "Fecha de clase inválida", e);
            }
        }
        return proximaClase;
    }

    private void mostrarProximaClase(View view) {

        Clase proximaClase = obtenerProximaClase();

        TextView tvNombre = view.findViewById(R.id.tvNombreProximaClase);
        TextView tvTipo = view.findViewById(R.id.tipoProximaClase);
        TextView tvHorario = view.findViewById(R.id.tvHorarioProximaClase);
        TextView tvCancha = view.findViewById(R.id.tvCanchaProximaClase);
        TextView tvIniciales = view.findViewById(R.id.tvInicialesAlumno);

        ImageView ivIconoHorario = view.findViewById(R.id.ivIconoHorario);
        ImageView ivIconoCancha = view.findViewById(R.id.ivIconoMarcador);
        ImageView ivFlecha = view.findViewById(R.id.ivFlechaProximaClase);


        if (proximaClase != null) {

            tvIniciales.setVisibility(View.VISIBLE);
            ivIconoHorario.setVisibility(View.VISIBLE);
            ivIconoCancha.setVisibility(View.VISIBLE);
            ivFlecha.setVisibility(View.VISIBLE);

            tvNombre.setText(proximaClase.getAlumno());
            tvTipo.setText(
                    getString(
                            R.string.formato_tipo_clase,
                            proximaClase.getTipoClase().toLowerCase(Locale.getDefault())
                    )
            );
            tvCancha.setText(proximaClase.getCancha());

            String horaInicio = proximaClase.getHora();

            SimpleDateFormat formatoHora = new SimpleDateFormat(
                    "HH:mm", Locale.getDefault()
            );

            String nombreAlumno = proximaClase.getAlumno().trim();

            String[] partesNombre = nombreAlumno.split("\\s+");

            String iniciales = "";

            if (partesNombre.length > 0 && !partesNombre[0].isEmpty()) {
                iniciales += partesNombre[0].substring(0, 1);
            }

            if (partesNombre.length > 1) {
                iniciales += partesNombre[partesNombre.length - 1].substring(0, 1);
            }

            tvIniciales.setText(iniciales.toUpperCase(Locale.getDefault()));

            try {
                Date inicio = formatoHora.parse(horaInicio);

                Calendar calendario = Calendar.getInstance();
                calendario.setTime(inicio);
                calendario.add(Calendar.MINUTE, proximaClase.getDuracion());

                String horaFin = formatoHora.format(calendario.getTime());

                tvHorario.setText(getString(R.string.formato_rango_horario, horaInicio, horaFin));
            } catch (ParseException e) {
                Log.e("FirstFragment", "Error al calcular horario", e);
                tvHorario.setText("");
            }
        } else {
            tvNombre.setText(R.string.sin_proximas_clases);
            tvTipo.setText("");
            tvHorario.setText("");
            tvCancha.setText("");
            tvIniciales.setText("");

            tvIniciales.setVisibility(View.GONE);
            ivIconoHorario.setVisibility(View.GONE);
            ivIconoCancha.setVisibility(View.GONE);
            ivFlecha.setVisibility(View.GONE);
        }
    }

}