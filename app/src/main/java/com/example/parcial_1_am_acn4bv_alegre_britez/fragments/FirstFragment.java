package com.example.parcial_1_am_acn4bv_alegre_britez.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.parcial_1_am_acn4bv_alegre_britez.R;
import com.example.parcial_1_am_acn4bv_alegre_britez.dialogs.NuevaClaseBottomSheet;
import com.example.parcial_1_am_acn4bv_alegre_britez.dialogs.NuevoAlumnoDialog;
import com.example.parcial_1_am_acn4bv_alegre_britez.firebase.FirestoreManager;
import com.example.parcial_1_am_acn4bv_alegre_britez.models.Clase;
import com.example.parcial_1_am_acn4bv_alegre_britez.viewmodels.ClasesViewModel;
import com.example.parcial_1_am_acn4bv_alegre_britez.utils.FormatoMoneda;
import com.example.parcial_1_am_acn4bv_alegre_britez.utils.FechaClase;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class FirstFragment extends Fragment {

    private ClasesViewModel clasesViewModel;
    private FirestoreManager firestoreManager;

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_first, container, false);

        clasesViewModel = new ViewModelProvider(requireActivity()).get(ClasesViewModel.class);
        firestoreManager = new FirestoreManager();

        configurarEncabezado(view);
        configurarEventos(view);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        clasesViewModel.getClases().observe(
                getViewLifecycleOwner(),
                clases -> actualizarInicio(view)
        );

        cargarClasesDesdeFirestore();
    }

    @Override
    public void onResume() {
        super.onResume();

        if (getView() != null) {
            actualizarInicio(getView());
        }
    }

    private void cargarClasesDesdeFirestore() {

        if (!isAdded()) return;

        firestoreManager.obtenerClasesDelUsuarioActual(
                requireContext(),
                new FirestoreManager.OnClasesCargadasListener() {

                    @Override
                    public void onSuccess(List<Clase> clasesCargadas) {

                        if (!isAdded()) return;

                        clasesViewModel.cargarClases(clasesCargadas);
                    }

                    @Override
                    public void onFailure(Exception e) {
                        // FirestoreManager gestiona el error.
                    }
                }
        );
    }

    private String obtenerFechaHoy() {
        SimpleDateFormat formato = new SimpleDateFormat(
                "dd/MM/yyyy", Locale.forLanguageTag("es-AR")
        );
        formato.setTimeZone(FechaClase.obtenerZonaHoraria());
        return formato.format(new Date());
    }

    private void actualizarInicio(View view) {
        TextView tvCantidadAlumnos = view.findViewById(R.id.tvCantidadAlumnos);
        tvCantidadAlumnos.setText(String.valueOf(contarAlumnosHoy()));

        TextView tvCantidadClasesHoy = view.findViewById(R.id.tvCantidadClasesHoy);
        tvCantidadClasesHoy.setText(String.valueOf(contarClasesHoy()));

        TextView tvCantidadClasesPendientes = view.findViewById(R.id.tvCantidadClasesPendientes);
        tvCantidadClasesPendientes.setText(String.valueOf(contarClasesPendientes()));

        TextView tvIngresosHoy = view.findViewById(R.id.tvIngresosHoy);

        tvIngresosHoy.setText(
                FormatoMoneda.formatear(calcularIngresosHoy())
        );

        mostrarProximaClase(view);
    }

    private void configurarEncabezado(View view) {
        TextView tvSaludo = view.findViewById(R.id.tvSaludo);
        TextView tvFechaResumen = view.findViewById(R.id.tvFechaResumen);

        tvSaludo.setText(R.string.bienvenida);

        Calendar calendario = Calendar.getInstance(FechaClase.obtenerZonaHoraria());
        SimpleDateFormat formatoFecha = new SimpleDateFormat(
                "dd/MM/yyyy", Locale.forLanguageTag("es-AR")
        );
        formatoFecha.setTimeZone(FechaClase.obtenerZonaHoraria());
        tvFechaResumen.setText(formatoFecha.format(calendario.getTime()));
    }

    private void configurarEventos(View view) {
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
    }

    private ArrayList<Clase> obtenerClases() {

        ArrayList<Clase> lista = clasesViewModel.getClases().getValue();

        return lista != null ? lista : new ArrayList<>();
    }

    private int contarClasesHoy() {
        String fechaHoy = obtenerFechaHoy();
        int cantidad = 0;

        for (Clase clase : obtenerClases()) {
            if (fechaHoy.equals(clase.getFecha())) {
                cantidad++;
            }
        }
        return cantidad;
    }

    private long calcularIngresosHoy() {

        long total = 0;

        String fechaHoy = obtenerFechaHoy();

        SimpleDateFormat formato = new SimpleDateFormat(
                "dd/MM/yyyy", Locale.forLanguageTag("es-AR")
        );

        formato.setTimeZone(FechaClase.obtenerZonaHoraria());

        for (Clase clase : obtenerClases()) {

            if (!clase.isCobrado()
                    || clase.getImporte() == null
                    || clase.getFechaCobro() == null) {
                continue;
            }

            String fechaCobro = formato.format(
                    new Date(clase.getFechaCobro())
            );

            if (fechaHoy.equals(fechaCobro)) {
                total += clase.getImporte();
            }
        }

        return total;
    }

    private int contarAlumnosHoy() {
        String fechaHoy = obtenerFechaHoy();
        Set<String> alumnosHoy = new HashSet<>();

        for (Clase clase : obtenerClases()) {
            if (fechaHoy.equals(clase.getFecha()) && clase.getAlumno() != null) {
                alumnosHoy.add(clase.getAlumno().trim().toLowerCase(Locale.ROOT));
            }
        }
        return alumnosHoy.size();
    }

    private int contarClasesPendientes() {
        SimpleDateFormat formatoFecha = new SimpleDateFormat(
                "dd/MM/yyyy", Locale.forLanguageTag("es-AR")
        );
        formatoFecha.setTimeZone(FechaClase.obtenerZonaHoraria());
        String fechaHoy = formatoFecha.format(new Date());

        SimpleDateFormat formatoHora = new SimpleDateFormat(
                "HH:mm", Locale.forLanguageTag("es-AR")
        );
        formatoHora.setTimeZone(FechaClase.obtenerZonaHoraria());
        String horaActual = formatoHora.format(new Date());

        Log.d("HORARIO", "Hora actual: " + horaActual);

        int pendientes = 0;
        for (Clase clase : obtenerClases()) {
            if (fechaHoy.equals(clase.getFecha())
                    && clase.getHora() != null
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
        formato.setTimeZone(FechaClase.obtenerZonaHoraria());
        formato.setLenient(false);

        Date ahora = new Date();

        for (Clase clase : obtenerClases()) {
            try {
                Date fechaClase = formato.parse(
                        clase.getFecha() + " " + clase.getHora()
                );

                if (fechaClase != null && fechaClase.after(ahora)) {
                    if (fechaProxima == null || fechaClase.before(fechaProxima)) {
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

        actualizarVisibilidadProximaClase(view, proximaClase != null);

        if (proximaClase != null) {
            tvIniciales.setVisibility(View.VISIBLE);
            tvNombre.setText(proximaClase.getAlumno());
            tvTipo.setText(
                    getString(
                            R.string.formato_tipo_clase,
                            proximaClase.getTipoClase().toLowerCase(Locale.getDefault())
                    )
            );
            tvCancha.setText(proximaClase.getCancha());

            String horaInicio = proximaClase.getHora();
            tvIniciales.setText(obtenerIniciales(proximaClase.getAlumno()));

            try {
                String horaFin = calcularHoraFin(
                        horaInicio, proximaClase.getDuracion()
                );
                tvHorario.setText(getString(
                        R.string.formato_rango_horario, horaInicio, horaFin
                ));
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
        }
    }

    private String obtenerIniciales(String nombre) {
        if (nombre == null) return "";
        String[] partesNombre = nombre.trim().split("\\s+");
        String iniciales = "";

        if (partesNombre.length > 0 && !partesNombre[0].isEmpty()) {
            iniciales += partesNombre[0].substring(0, 1);
        }
        if (partesNombre.length > 1) {
            iniciales += partesNombre[partesNombre.length - 1].substring(0, 1);
        }
        return iniciales.toUpperCase(Locale.getDefault());
    }

    private String calcularHoraFin(String horaInicio, int duracion) throws ParseException {
        SimpleDateFormat formatoHora = new SimpleDateFormat(
                "HH:mm", Locale.getDefault()
        );

        formatoHora.setTimeZone(FechaClase.obtenerZonaHoraria());

        Date inicio = formatoHora.parse(horaInicio);

        if (inicio == null) {
            throw new ParseException("Hora de inicio inválida", 0);
        }

        Calendar calendario = Calendar.getInstance(FechaClase.obtenerZonaHoraria());
        calendario.setTime(inicio);
        calendario.add(Calendar.MINUTE, duracion);

        return formatoHora.format(calendario.getTime());
    }

    private void actualizarVisibilidadProximaClase(View view, boolean hayClase) {
        int visibilidad = hayClase ? View.VISIBLE : View.GONE;

        view.findViewById(R.id.tvInicialesAlumno).setVisibility(visibilidad);
        view.findViewById(R.id.ivIconoHorario).setVisibility(visibilidad);
        view.findViewById(R.id.ivIconoMarcador).setVisibility(visibilidad);
        view.findViewById(R.id.ivFlechaProximaClase).setVisibility(visibilidad);
    }
}