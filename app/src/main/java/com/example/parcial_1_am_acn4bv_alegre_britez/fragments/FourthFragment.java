package com.example.parcial_1_am_acn4bv_alegre_britez.fragments;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import com.example.parcial_1_am_acn4bv_alegre_britez.R;
import com.example.parcial_1_am_acn4bv_alegre_britez.adapters.CobrosAdapter;
import com.example.parcial_1_am_acn4bv_alegre_britez.firebase.FirestoreManager;
import com.example.parcial_1_am_acn4bv_alegre_britez.models.Alumno;
import com.example.parcial_1_am_acn4bv_alegre_britez.models.Clase;
import com.example.parcial_1_am_acn4bv_alegre_britez.utils.FormatoMoneda;
import com.example.parcial_1_am_acn4bv_alegre_britez.viewmodels.AlumnosViewModel;
import com.example.parcial_1_am_acn4bv_alegre_britez.viewmodels.ClasesViewModel;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import android.app.DatePickerDialog;

import java.util.Date;
import com.example.parcial_1_am_acn4bv_alegre_britez.utils.FechaClase;

import android.widget.Toast;

import java.util.HashSet;
import java.util.Set;

public class FourthFragment extends Fragment {

    private static final String FORMATO_PERIODO = "MMMM yyyy";

    private final Calendar periodoSeleccionado = Calendar.getInstance(FechaClase.obtenerZonaHoraria());

    private ImageButton btnCalendario;
    private ImageButton btnMesAnterior;
    private ImageButton btnMesSiguiente;

    private TextView tvPeriodoIngresos;
    private TextView tvMontoTotalCobrado;
    private TextView tvCantidadClasesCobradas;
    private TextView tvMontoPendienteCobro;
    private TextView tvCantidadClasesPendientes;

    private ChipGroup grupoFiltrosCobros;
    private RecyclerView rvRegistroCobros;
    private CobrosAdapter cobrosAdapter;
    private ClasesViewModel clasesViewModel;
    private AlumnosViewModel alumnosViewModel;
    private FirestoreManager firestoreManager;
    private List<Clase> listaCompletaClases = new ArrayList<>();
    private final Set<String> cobrosEnProceso = new HashSet<>();

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_fourth, container, false
        );

        inicializarVistas(view);
        inicializarViewModels();

        firestoreManager = new FirestoreManager();

        configurarRecyclerView();
        actualizarPeriodo();
        configurarEventos();

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        observarViewModels();
        cargarAlumnosDesdeFirestore();
        cargarClasesDesdeFirestore();
    }

    private void inicializarVistas(View view) {

        btnCalendario = view.findViewById(R.id.btnCalendario);
        btnMesAnterior = view.findViewById(R.id.btnMesAnterior);
        btnMesSiguiente = view.findViewById(R.id.btnMesSiguiente);

        tvPeriodoIngresos = view.findViewById(R.id.tvPeriodoIngresos);
        tvMontoTotalCobrado = view.findViewById(R.id.tvMontoTotalCobrado);
        tvCantidadClasesCobradas = view.findViewById(R.id.tvCantidadClasesCobradas);
        tvMontoPendienteCobro = view.findViewById(R.id.tvMontoPendienteCobro);
        tvCantidadClasesPendientes = view.findViewById(R.id.tvCantidadClasesPendientes);

        grupoFiltrosCobros = view.findViewById(R.id.grupoFiltrosCobros);
        rvRegistroCobros = view.findViewById(R.id.rvRegistroCobros);
    }

    private void inicializarViewModels() {

        clasesViewModel = new ViewModelProvider(requireActivity())
                .get(ClasesViewModel.class);

        alumnosViewModel = new ViewModelProvider(requireActivity())
                .get(AlumnosViewModel.class);
    }

    private void configurarRecyclerView() {

        cobrosAdapter = new CobrosAdapter(this::registrarCobro);

        rvRegistroCobros.setAdapter(cobrosAdapter);
    }

    private void registrarCobro(Clase clase) {

        String idClase = clase.getId();

        if (idClase == null || !cobrosEnProceso.add(idClase)) {
            return;
        }

        cobrosAdapter.establecerCobroEnProceso(idClase, true);

        firestoreManager.registrarCobro(
                requireContext(),
                clase,
                new FirestoreManager.OnCobroRegistradoListener() {

                    @Override
                    public void onSuccess(long fechaCobro) {

                        Clase claseActualizada = new Clase(
                                clase.getId(),
                                clase.getAlumno(),
                                clase.getFecha(),
                                clase.getHora(),
                                clase.getDuracion(),
                                clase.getTipoClase(),
                                clase.getCancha(),
                                clase.getImporte(),
                                true,
                                fechaCobro
                        );

                        clasesViewModel.actualizarClase(claseActualizada);

                        cobrosEnProceso.remove(idClase);

                        if (!isAdded() || getView() == null) {
                            return;
                        }

                        cobrosAdapter.establecerCobroEnProceso(
                                idClase, false
                        );

                        Toast.makeText(
                                requireContext(),
                                R.string.cobro_registrado_exitosamente,
                                Toast.LENGTH_SHORT
                        ).show();
                    }

                    @Override
                    public void onFailure(Exception e) {

                        cobrosEnProceso.remove(idClase);

                        if (!isAdded() || getView() == null) {
                            return;
                        }

                        cobrosAdapter.establecerCobroEnProceso(
                                idClase, false
                        );

                        Toast.makeText(
                                requireContext(),
                                R.string.error_registrar_cobro,
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
    }

    private void observarViewModels() {

        clasesViewModel.getClases().observe(
                getViewLifecycleOwner(), clases -> {

                    listaCompletaClases = clases != null
                            ? new ArrayList<>(clases)
                            : new ArrayList<>();

                    actualizarPantalla();
                }
        );

        alumnosViewModel.getAlumnos().observe(
                getViewLifecycleOwner(), alumnos -> {

                    cobrosAdapter.actualizarAlumnos(alumnos);
                }
        );
    }

    private void actualizarPantalla() {

        List<Clase> clasesDelPeriodo = obtenerClasesDelPeriodo();

        actualizarTotales(clasesDelPeriodo);

        List<Clase> clasesFiltradas =
                filtrarClasesPorEstado(clasesDelPeriodo);

        ordenarClasesPorFecha(clasesFiltradas);

        cobrosAdapter.actualizarClases(clasesFiltradas);
    }

    private void cargarAlumnosDesdeFirestore() {

        firestoreManager.obtenerAlumnosDelUsuarioActual(
                requireContext(),
                new FirestoreManager.OnAlumnosCargadosListener() {

                    @Override
                    public void onSuccess(List<Alumno> alumnos) {

                        if (!isAdded()) return;

                        alumnosViewModel.cargarAlumnos(alumnos);
                    }

                    @Override
                    public void onFailure(Exception e) {
                        // FirestoreManager gestiona el error.
                    }
                }
        );
    }

    private void cargarClasesDesdeFirestore() {

        firestoreManager.obtenerClasesDelUsuarioActual(
                requireContext(),
                new FirestoreManager.OnClasesCargadasListener() {

                    @Override
                    public void onSuccess(List<Clase> clases) {

                        if (!isAdded()) return;

                        clasesViewModel.cargarClases(clases);
                    }

                    @Override
                    public void onFailure(Exception e) {
                        // FirestoreManager gestiona el error.
                    }
                }
        );
    }

    private void actualizarPeriodo() {

        SimpleDateFormat formato = new SimpleDateFormat(
                FORMATO_PERIODO,
                Locale.forLanguageTag("es-AR")
        );

        formato.setTimeZone(FechaClase.obtenerZonaHoraria());

        String periodo = formato.format(periodoSeleccionado.getTime());

        periodo = periodo.substring(0, 1)
                .toUpperCase(Locale.forLanguageTag("es-AR"))
                + periodo.substring(1);

        tvPeriodoIngresos.setText(periodo);
    }

    private void configurarEventos() {

        btnMesAnterior.setOnClickListener(v -> cambiarMes(-1));

        btnMesSiguiente.setOnClickListener(v -> cambiarMes(1));

        btnCalendario.setOnClickListener(v -> mostrarCalendario());

        grupoFiltrosCobros.setOnCheckedStateChangeListener(
                (grupo, checkedIds) -> actualizarPantalla()
        );
    }

    private void cambiarMes(int cantidad) {

        periodoSeleccionado.add(Calendar.MONTH, cantidad);

        actualizarPeriodo();
        actualizarPantalla();
    }

    private void mostrarCalendario() {

        DatePickerDialog calendario = new DatePickerDialog(
                requireContext(),
                (view, anio, mes, dia) -> {

                    periodoSeleccionado.set(Calendar.DAY_OF_MONTH, 1);
                    periodoSeleccionado.set(Calendar.YEAR, anio);
                    periodoSeleccionado.set(Calendar.MONTH, mes);

                    actualizarPeriodo();
                    actualizarPantalla();
                },
                periodoSeleccionado.get(Calendar.YEAR),
                periodoSeleccionado.get(Calendar.MONTH),
                periodoSeleccionado.get(Calendar.DAY_OF_MONTH)
        );

        calendario.show();
    }

    private List<Clase> obtenerClasesDelPeriodo() {

        List<Clase> clasesDelPeriodo = new ArrayList<>();

        for (Clase clase : listaCompletaClases) {

            Date fechaReferencia;

            if (clase.isCobrado()) {

                if (clase.getFechaCobro() == null) {
                    continue;
                }

                fechaReferencia = new Date(clase.getFechaCobro());

            } else {

                fechaReferencia = FechaClase.obtenerFechaInicio(clase);
            }

            if (perteneceAlPeriodo(fechaReferencia)) {
                clasesDelPeriodo.add(clase);
            }
        }

        return clasesDelPeriodo;
    }

    private List<Clase> filtrarClasesPorEstado(List<Clase> clases) {

        int filtroSeleccionado =
                grupoFiltrosCobros.getCheckedChipId();

        List<Clase> clasesFiltradas = new ArrayList<>();

        for (Clase clase : clases) {

            if (filtroSeleccionado == R.id.chipPendientes) {

                if (!clase.isCobrado()) {
                    clasesFiltradas.add(clase);
                }

            } else if (filtroSeleccionado == R.id.chipCobrados) {

                if (clase.isCobrado()) {
                    clasesFiltradas.add(clase);
                }

            } else {

                clasesFiltradas.add(clase);
            }
        }

        return clasesFiltradas;
    }

    private void ordenarClasesPorFecha(List<Clase> clases) {

        clases.sort((clase1, clase2) -> {

            Date fecha1 = FechaClase.obtenerFechaInicio(clase1);
            Date fecha2 = FechaClase.obtenerFechaInicio(clase2);

            if (fecha1 == null && fecha2 == null) return 0;
            if (fecha1 == null) return 1;
            if (fecha2 == null) return -1;

            return fecha2.compareTo(fecha1);
        });
    }

    private void actualizarTotales(List<Clase> clasesDelPeriodo) {

        long totalCobrado = 0;
        long totalPendiente = 0;

        int cantidadCobradas = 0;
        int cantidadPendientes = 0;

        for (Clase clase : clasesDelPeriodo) {

            Long importe = clase.getImporte();

            if (clase.isCobrado()) {

                cantidadCobradas++;

                if (importe != null) {
                    totalCobrado += importe;
                }

            } else {

                cantidadPendientes++;

                if (importe != null) {
                    totalPendiente += importe;
                }
            }
        }

        tvMontoTotalCobrado.setText(
                FormatoMoneda.formatear(totalCobrado)
        );

        tvCantidadClasesCobradas.setText(
                getResources().getQuantityString(
                        R.plurals.cantidad_clases_cobradas,
                        cantidadCobradas,
                        cantidadCobradas
                )
        );

        tvMontoPendienteCobro.setText(
                FormatoMoneda.formatear(totalPendiente)
        );

        tvCantidadClasesPendientes.setText(
                String.valueOf(cantidadPendientes)
        );
    }

    private boolean perteneceAlPeriodo(Date fecha) {

        if (fecha == null) {
            return false;
        }

        Calendar calendario = Calendar.getInstance(FechaClase.obtenerZonaHoraria());
        calendario.setTime(fecha);

        return calendario.get(Calendar.MONTH)
                == periodoSeleccionado.get(Calendar.MONTH)
                && calendario.get(Calendar.YEAR)
                == periodoSeleccionado.get(Calendar.YEAR);
    }
}