package com.example.parcial_1_am_acn4bv_alegre_britez.fragments;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.parcial_1_am_acn4bv_alegre_britez.R;
import com.example.parcial_1_am_acn4bv_alegre_britez.dialogs.NuevaClaseBottomSheet;
import com.example.parcial_1_am_acn4bv_alegre_britez.firebase.FirestoreManager;
import com.example.parcial_1_am_acn4bv_alegre_britez.models.Clase;
import com.example.parcial_1_am_acn4bv_alegre_britez.utils.FechaClase;
import com.example.parcial_1_am_acn4bv_alegre_britez.viewmodels.ClasesViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class SecondFragment extends Fragment {
    private static final int HORA_INICIO_AGENDA = 8;
    private static final int HORA_FIN_AGENDA = 20;
    private static final int MINUTOS_POR_HORA = 60;

    private Calendar fechaInicioVisible;
    private Calendar fechaSeleccionadaAgenda;
    private ArrayList<Clase> clases = new ArrayList<>();
    private ClasesViewModel clasesViewModel;
    private FirestoreManager firestoreManager;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_second, container, false);

        clasesViewModel = new ViewModelProvider(requireActivity())
                .get(ClasesViewModel.class);
        firestoreManager = new FirestoreManager();

        ArrayList<Clase> valorActual = clasesViewModel.getClases().getValue();
        if (valorActual != null) {
            clases = valorActual;
        }

        inicializarCalendario();
        cargarDiasSemana(view);
        cargarHorarios(view);
        actualizarEncabezado(view);
        configurarEventos(view);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        clasesViewModel.getClases().observe(getViewLifecycleOwner(), lista -> {
            clases = lista != null ? lista : new ArrayList<>();
            mostrarClases(view);
        });

        cargarClasesDesdeFirestore(view);
    }

    private void cargarClasesDesdeFirestore(View view) {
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
                        if (!isAdded()) return;
                        if (getView() != null) {
                            mostrarClases(getView());
                        }
                    }
                }
        );
    }

    private void inicializarCalendario() {
        fechaSeleccionadaAgenda = Calendar.getInstance(
                FechaClase.obtenerZonaHoraria()
        );
        calcularInicioSemana();
    }

    private void calcularInicioSemana() {
        fechaInicioVisible = (Calendar) fechaSeleccionadaAgenda.clone();
        int desplazamiento = (fechaInicioVisible.get(Calendar.DAY_OF_WEEK) + 5) % 7;
        fechaInicioVisible.add(Calendar.DAY_OF_MONTH, -desplazamiento);
    }

    private void actualizarEncabezado(View view) {
        TextView tvFechaAgenda = view.findViewById(R.id.tvFechaAgenda);

        SimpleDateFormat formatoFecha = new SimpleDateFormat(
                "EEEE d 'de' MMMM", Locale.forLanguageTag("es-AR")
        );

        formatoFecha.setTimeZone(FechaClase.obtenerZonaHoraria());

        tvFechaAgenda.setText(formatoFecha.format(fechaSeleccionadaAgenda.getTime()));
    }

    private void configurarEventos(View view) {
        ImageButton btnCalendario = view.findViewById(R.id.btnCalendario);
        FloatingActionButton btnAgregarClase = view.findViewById(R.id.btnAgregarClase);

        btnCalendario.setOnClickListener(v -> mostrarCalendarioMensual(view));

        btnAgregarClase.setOnClickListener(v -> {
            NuevaClaseBottomSheet modal = new NuevaClaseBottomSheet();
            modal.show(getParentFragmentManager(), "NuevaClaseBottomSheet");
        });
    }

    private void mostrarCalendarioMensual(View view) {
        DatePickerDialog calendarioMensual = new DatePickerDialog(
                requireContext(),
                (datePicker, anio, mes, dia) -> {
                    fechaSeleccionadaAgenda.set(anio, mes, dia);
                    calcularInicioSemana();
                    cargarDiasSemana(view);
                    actualizarEncabezado(view);
                    mostrarClases(view);
                },
                fechaSeleccionadaAgenda.get(Calendar.YEAR),
                fechaSeleccionadaAgenda.get(Calendar.MONTH),
                fechaSeleccionadaAgenda.get(Calendar.DAY_OF_MONTH)
        );
        calendarioMensual.show();
    }

    private void cargarDiasSemana(View view) {
        int[] idsDias = {
                R.id.diaLunes,
                R.id.diaMartes,
                R.id.diaMiercoles,
                R.id.diaJueves,
                R.id.diaViernes,
                R.id.diaSabado,
                R.id.diaDomingo
        };

        int[] idsNumeros = {
                R.id.tvNumeroLunes,
                R.id.tvNumeroMartes,
                R.id.tvNumeroMiercoles,
                R.id.tvNumeroJueves,
                R.id.tvNumeroViernes,
                R.id.tvNumeroSabado,
                R.id.tvNumeroDomingo
        };

        int[] idsNombres = {
                R.id.tvNombreLunes,
                R.id.tvNombreMartes,
                R.id.tvNombreMiercoles,
                R.id.tvNombreJueves,
                R.id.tvNombreViernes,
                R.id.tvNombreSabado,
                R.id.tvNombreDomingo
        };

        String[] nombresSemana = {
                getString(R.string.dia_dom),
                getString(R.string.dia_lun),
                getString(R.string.dia_mar),
                getString(R.string.dia_mie),
                getString(R.string.dia_jue),
                getString(R.string.dia_vie),
                getString(R.string.dia_sab)
        };

        Calendar semana = (Calendar) fechaInicioVisible.clone();

        for (int i = 0; i < 7; i++) {
            LinearLayout dia = view.findViewById(idsDias[i]);
            TextView numero = view.findViewById(idsNumeros[i]);
            TextView nombre = view.findViewById(idsNombres[i]);

            int diaSemana = semana.get(Calendar.DAY_OF_WEEK);
            nombre.setText(nombresSemana[diaSemana - 1]);
            numero.setText(String.valueOf(semana.get(Calendar.DAY_OF_MONTH)));

            boolean seleccionado =
                    semana.get(Calendar.YEAR) == fechaSeleccionadaAgenda.get(Calendar.YEAR)
                            && semana.get(Calendar.DAY_OF_YEAR) == fechaSeleccionadaAgenda.get(Calendar.DAY_OF_YEAR);

            actualizarEstiloDia(dia, numero, nombre, seleccionado);

            Calendar fechaDia = (Calendar) semana.clone();
            final int posicion = i;
            dia.setOnClickListener(v -> seleccionarDia(view, fechaDia, posicion));

            semana.add(Calendar.DAY_OF_MONTH, 1);
        }
    }

    private void actualizarEstiloDia(LinearLayout dia, TextView numero, TextView nombre, boolean seleccionado) {
        if (seleccionado) {
            dia.setBackgroundResource(R.drawable.bg_dia_seleccionado);
            numero.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
            nombre.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
        } else {
            dia.setBackground(null);
            numero.setTextColor(ContextCompat.getColor(requireContext(), R.color.black));
            nombre.setTextColor(ContextCompat.getColor(requireContext(), R.color.secondary_text));
        }
    }

    private void seleccionarDia(View view, Calendar fechaDia, int posicion) {
        fechaSeleccionadaAgenda.setTimeInMillis(fechaDia.getTimeInMillis());

        if (posicion == 0) {
            fechaInicioVisible.add(Calendar.DAY_OF_MONTH, -1);
        } else if (posicion == 6) {
            fechaInicioVisible.add(Calendar.DAY_OF_MONTH, 1);
        }

        cargarDiasSemana(view);
        actualizarEncabezado(view);
        mostrarClases(view);
    }

    private void cargarHorarios(View view) {
        LinearLayout listaHorarios = view.findViewById(R.id.listaHorarios);
        listaHorarios.removeAllViews();

        for (int hora = HORA_INICIO_AGENDA; hora <= HORA_FIN_AGENDA; hora++) {
            listaHorarios.addView(crearFilaHorario(hora));
        }
    }

    private LinearLayout crearFilaHorario(int hora) {
        LinearLayout fila = new LinearLayout(requireContext());
        fila.setOrientation(LinearLayout.HORIZONTAL);
        fila.setGravity(Gravity.TOP | Gravity.CENTER_VERTICAL);

        LinearLayout.LayoutParams paramsFila = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                (int) getResources().getDimension(
                        hora == HORA_FIN_AGENDA
                                ? R.dimen.alto_media_hora_agenda
                                : R.dimen.alto_hora_agenda
                )
        );
        fila.setLayoutParams(paramsFila);
        fila.addView(crearTextoHora(hora));
        fila.addView(crearLineaHorario());

        return fila;
    }

    private TextView crearTextoHora(int hora) {
        TextView tvHora = new TextView(requireContext());
        tvHora.setText(String.format(Locale.getDefault(), "%02d:00", hora));
        tvHora.setTextSize(
                TypedValue.COMPLEX_UNIT_PX,
                getResources().getDimension(R.dimen.texto_chico)
        );
        tvHora.setTextColor(ContextCompat.getColor(requireContext(), R.color.gray));

        LinearLayout.LayoutParams paramsHora = new LinearLayout.LayoutParams(
                (int) getResources().getDimension(R.dimen.ancho_columna_horarios),
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        tvHora.setLayoutParams(paramsHora);

        return tvHora;
    }

    private View crearLineaHorario() {
        View linea = new View(requireContext());
        linea.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.light_gray));

        LinearLayout.LayoutParams paramsLinea = new LinearLayout.LayoutParams(
                0,
                (int) getResources().getDimension(R.dimen.grosor_borde_chico),
                1
        );
        paramsLinea.topMargin = (int) getResources().getDimension(R.dimen.espacio_chico);
        linea.setLayoutParams(paramsLinea);

        return linea;
    }

    private void mostrarClases(View view) {
        FrameLayout contenedorClases = view.findViewById(R.id.contenedorClases);
        if (contenedorClases == null || clases == null) return;

        contenedorClases.removeAllViews();

        SimpleDateFormat formatoTexto = new SimpleDateFormat(
                "EEEE d 'de' MMMM", Locale.forLanguageTag("es-AR")
        );
        SimpleDateFormat formatoSlash = new SimpleDateFormat(
                "dd/MM/yyyy", Locale.forLanguageTag("es-AR")
        );

        formatoTexto.setTimeZone(FechaClase.obtenerZonaHoraria());
        formatoSlash.setTimeZone(FechaClase.obtenerZonaHoraria());

        String fechaTextoSeleccionada = formatoTexto.format(fechaSeleccionadaAgenda.getTime());
        String fechaSlashSeleccionada = formatoSlash.format(fechaSeleccionadaAgenda.getTime());

        for (Clase clase : clases) {
            if (clase.getFecha() == null) continue;

            boolean coincideFecha = clase.getFecha().equals(fechaTextoSeleccionada)
                    || clase.getFecha().equals(fechaSlashSeleccionada);

            if (!coincideFecha) {
                continue;
            }

            View tarjetaClase = crearTarjetaClase(clase, contenedorClases);
            tarjetaClase.setLayoutParams(calcularParametrosClase(clase));
            contenedorClases.addView(tarjetaClase);
        }
    }

    private View crearTarjetaClase(Clase clase, FrameLayout contenedorClases) {
        View tarjetaClase = getLayoutInflater().inflate(
                R.layout.item_clase_agenda,
                contenedorClases,
                false
        );

        TextView tvAlumno = tarjetaClase.findViewById(R.id.tvAlumnoClase);
        TextView tvTipo = tarjetaClase.findViewById(R.id.tvTipoClase);
        TextView tvDuracion = tarjetaClase.findViewById(R.id.tvDuracionClase);
        TextView tvCancha = tarjetaClase.findViewById(R.id.tvCanchaClase);

        tvAlumno.setText(clase.getAlumno());
        tvTipo.setText(getString(
                R.string.formato_tipo_clase,
                clase.getTipoClase().toLowerCase()
        ));
        tvDuracion.setText(getString(
                R.string.formato_duracion_clase,
                clase.getDuracion()
        ));
        tvCancha.setText(clase.getCancha());

        return tarjetaClase;
    }

    private FrameLayout.LayoutParams calcularParametrosClase(Clase clase) {
        String[] partesHora = clase.getHora().split(":");
        int hora = Integer.parseInt(partesHora[0]);
        int minutos = Integer.parseInt(partesHora[1]);

        int minutosDesdeInicio = (hora - HORA_INICIO_AGENDA) * MINUTOS_POR_HORA + minutos;
        float altoHora = getResources().getDimension(R.dimen.alto_hora_agenda);
        float margenSuperior = getResources().getDimension(R.dimen.espacio_chico);

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                (int) (clase.getDuracion() * altoHora / MINUTOS_POR_HORA)
        );
        params.topMargin = (int) (minutosDesdeInicio * altoHora / MINUTOS_POR_HORA + margenSuperior);

        return params;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getView() != null) {
            cargarClasesDesdeFirestore(getView());
        }
    }
}