package com.example.parcial_1_am_acn4bv_alegre_britez.fragments;

import android.app.DatePickerDialog;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

import android.widget.LinearLayout;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import android.view.Gravity;
import android.widget.FrameLayout;

import com.example.parcial_1_am_acn4bv_alegre_britez.R;
import com.example.parcial_1_am_acn4bv_alegre_britez.dialogs.NuevaClaseBottomSheet;
import com.example.parcial_1_am_acn4bv_alegre_britez.models.Alumno;
import com.example.parcial_1_am_acn4bv_alegre_britez.models.Clase;
import com.example.parcial_1_am_acn4bv_alegre_britez.viewmodels.AlumnosViewModel;
import com.example.parcial_1_am_acn4bv_alegre_britez.viewmodels.ClasesViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import android.widget.ArrayAdapter;
import android.widget.Spinner;

import android.widget.AdapterView;
import android.widget.Toast;

import java.util.ArrayList;
import android.util.TypedValue;

public class SecondFragment extends Fragment {
    private Calendar fechaInicioVisible;
    private Calendar fechaSeleccionadaAgenda;
    private ArrayList<Clase> clases;
    private ClasesViewModel clasesViewModel;
    private AlumnosViewModel alumnosViewModel;

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_second, container, false);

        clasesViewModel = new ViewModelProvider(requireActivity()).get(ClasesViewModel.class);
        alumnosViewModel = new ViewModelProvider(requireActivity()).get(AlumnosViewModel.class);

        clases = clasesViewModel.getClases().getValue();

        TextView tvFechaAgenda = view.findViewById(R.id.tvFechaAgenda);
        ImageButton btnCalendario = view.findViewById(R.id.btnCalendario);

        Calendar calendario = Calendar.getInstance();
        fechaSeleccionadaAgenda = calendario;

        fechaInicioVisible = (Calendar) calendario.clone();

        int desplazamiento =
                (fechaInicioVisible.get(Calendar.DAY_OF_WEEK) + 5) % 7;

        fechaInicioVisible.add(Calendar.DAY_OF_MONTH, -desplazamiento);

        cargarDiasSemana(view, calendario);

        cargarHorarios(view);

        SimpleDateFormat formatoFecha = new SimpleDateFormat(
                "EEEE d 'de' MMMM", new Locale("es", "AR")
        );

        // MUESTRA FECHA ACTUAL
        tvFechaAgenda.setText(formatoFecha.format(calendario.getTime()));

        // EVENTO DEL BOTON CALENDARIO
        btnCalendario.setOnClickListener(v -> {
            DatePickerDialog calendarioMensual = new DatePickerDialog(
                    requireContext(),
                    (datePicker, anio, mes, dia) -> {

                        calendario.set(anio, mes, dia);

                        fechaInicioVisible = (Calendar) calendario.clone();

                        int diferencia =
                                (fechaInicioVisible.get(Calendar.DAY_OF_WEEK) + 5) % 7;

                        fechaInicioVisible.add(Calendar.DAY_OF_MONTH, -diferencia);

                        cargarDiasSemana(view, calendario);

                        tvFechaAgenda.setText(
                                formatoFecha.format(calendario.getTime())
                        );
                    },
                    calendario.get(Calendar.YEAR),
                    calendario.get(Calendar.MONTH),
                    calendario.get(Calendar.DAY_OF_MONTH)
            );

            calendarioMensual.show();
        });

        FloatingActionButton btnAgregarClase = view.findViewById(R.id.btnAgregarClase);

        btnAgregarClase.setOnClickListener(v -> {
            NuevaClaseBottomSheet modal = new NuevaClaseBottomSheet();
            modal.show(getParentFragmentManager(), "NuevaClaseBottomSheet");
        });

        return view;
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        clasesViewModel.getClases().observe(getViewLifecycleOwner(), lista -> {
            clases = lista;
            mostrarClases(view);
        });
    }

    private void cargarDiasSemana(View view, Calendar fechaSeleccionada) {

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

            numero.setText(String.valueOf(
                    semana.get(Calendar.DAY_OF_MONTH)
            ));

            boolean seleccionado =
                    semana.get(Calendar.YEAR) ==
                            fechaSeleccionada.get(Calendar.YEAR)
                            &&
                            semana.get(Calendar.DAY_OF_YEAR) ==
                                    fechaSeleccionada.get(Calendar.DAY_OF_YEAR);

            if (seleccionado) {
                dia.setBackgroundResource(
                        R.drawable.bg_dia_seleccionado
                );

                numero.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
                nombre.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
            } else {
                dia.setBackground(null);

                numero.setTextColor(
                        ContextCompat.getColor(
                                requireContext(), R.color.black
                        )
                );

                nombre.setTextColor(
                        ContextCompat.getColor(
                                requireContext(), R.color.secondary_text
                        )
                );
            }

            Calendar fechaDia = (Calendar) semana.clone();

            final int posicion = i;

            dia.setOnClickListener(v -> {

                fechaSeleccionada.setTimeInMillis(
                        fechaDia.getTimeInMillis()
                );

                if (posicion == 0) {
                    fechaInicioVisible.add(Calendar.DAY_OF_MONTH, -1);
                } else if (posicion == 6) {
                    fechaInicioVisible.add(Calendar.DAY_OF_MONTH, 1);
                }

                cargarDiasSemana(view, fechaSeleccionada);

                TextView tvFechaAgenda =
                        view.findViewById(R.id.tvFechaAgenda);

                SimpleDateFormat formato = new SimpleDateFormat(
                        "EEEE d 'de' MMMM",
                        new Locale("es", "AR")
                );

                tvFechaAgenda.setText(
                        formato.format(fechaSeleccionada.getTime())
                );

                mostrarClases(view);
            });

            semana.add(Calendar.DAY_OF_MONTH, 1);
        }
    }

    private void cargarHorarios(View view) {

        LinearLayout listaHorarios =
                view.findViewById(R.id.listaHorarios);

        listaHorarios.removeAllViews();

        for (int hora = 8; hora <= 20; hora++) {
            LinearLayout fila = new LinearLayout(requireContext());
            fila.setOrientation(LinearLayout.HORIZONTAL);
            fila.setGravity(Gravity.TOP | Gravity.CENTER_VERTICAL);

            LinearLayout.LayoutParams paramsFila =
                    new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            (int) getResources().getDimension(
                                    hora == 20
                                            ? R.dimen.alto_media_hora_agenda
                                            : R.dimen.alto_hora_agenda
                            )
                    );

            fila.setLayoutParams(paramsFila);

            TextView tvHora = new TextView(requireContext());

            tvHora.setText(String.format(
                    Locale.getDefault(), "%02d:00", hora
            ));

            tvHora.setTextSize(
                    TypedValue.COMPLEX_UNIT_PX,
                    getResources().getDimension(R.dimen.texto_chico)
            );
            tvHora.setTextColor(ContextCompat.getColor(requireContext(), R.color.gray));

            LinearLayout.LayoutParams paramsHora =
                    new LinearLayout.LayoutParams(
                            (int) getResources().getDimension(R.dimen.ancho_columna_horarios),
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            tvHora.setLayoutParams(paramsHora);
            fila.addView(tvHora);

            View linea = new View(requireContext());
            linea.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.light_gray));

            LinearLayout.LayoutParams paramsLinea =
                    new LinearLayout.LayoutParams(
                            0,
                            (int) getResources().getDimension(R.dimen.grosor_borde_chico),
                            1
                    );

            paramsLinea.topMargin = (int) getResources()
                    .getDimension(R.dimen.espacio_chico);

            linea.setLayoutParams(paramsLinea);
            fila.addView(linea);

            listaHorarios.addView(fila);
        }
    }

    private void mostrarClases(View view) {
        FrameLayout contenedorClases = view.findViewById(R.id.contenedorClases);

        contenedorClases.removeAllViews();

        for (Clase clase : clases) {

            SimpleDateFormat formato = new SimpleDateFormat(
                    "dd/MM/yyyy",
                    new Locale("es", "AR")
            );

            String fechaSeleccionada = formato.format(
                    fechaSeleccionadaAgenda.getTime()
            );

            if (!clase.getFecha().equals(fechaSeleccionada)) {
                continue;
            }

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

            String[] partesHora = clase.getHora().split(":");

            int hora = Integer.parseInt(partesHora[0]);
            int minutos = Integer.parseInt(partesHora[1]);

            int minutosDesdeInicio = (hora - 8) * 60 + minutos;

            float altoHora = getResources()
                    .getDimension(R.dimen.alto_hora_agenda);

            float margenSuperior = getResources()
                    .getDimension(R.dimen.espacio_chico);

            FrameLayout.LayoutParams params =
                    new FrameLayout.LayoutParams(
                            FrameLayout.LayoutParams.MATCH_PARENT,
                            (int) (clase.getDuracion() * altoHora / 60)
                    );

            params.topMargin = (int) (
                    minutosDesdeInicio * altoHora / 60 + margenSuperior
            );

            tarjetaClase.setLayoutParams(params);

            contenedorClases.addView(tarjetaClase);
        }
    }

    private boolean haySuperposicion(Clase nuevaClase) {
        for (Clase clase : clases) {
            if (clase.getFecha().equals(nuevaClase.getFecha())) {
                String[] horaNueva = nuevaClase.getHora().split(":");
                String[] horaExistente = clase.getHora().split(":");

                int inicioNueva = Integer.parseInt(horaNueva[0]) * 60
                        + Integer.parseInt(horaNueva[1]);
                int inicioExistente = Integer.parseInt(horaExistente[0]) * 60
                        + Integer.parseInt(horaExistente[1]);

                int finNueva = inicioNueva + nuevaClase.getDuracion();
                int finExistente = inicioExistente + clase.getDuracion();

                if (inicioNueva < finExistente && finNueva > inicioExistente) {
                    return true;
                }
            }
        }

        return false;
    }

    private void mostrarModalNuevaClase() {

        BottomSheetDialog modal = new BottomSheetDialog(requireContext());

        View vistaModal = getLayoutInflater().inflate(
                R.layout.bottom_sheet_nueva_clase,
                null
        );

        modal.setContentView(vistaModal);

        Spinner spAlumno = vistaModal.findViewById(R.id.spAlumno);
        Spinner spHora = vistaModal.findViewById(R.id.spHora);
        Spinner spDuracion = vistaModal.findViewById(R.id.spDuracion);
        Spinner spTipoClase = vistaModal.findViewById(R.id.spTipoClase);
        Spinner spCancha = vistaModal.findViewById(R.id.spCancha);

        ArrayList<String> nombresAlumnos = new ArrayList<>();

        nombresAlumnos.add(getString(R.string.seleccionar));

        for (Alumno alumno : alumnosViewModel.getAlumnos().getValue()) {
            nombresAlumnos.add(alumno.getNombre());
        }

        String[] alumnos = nombresAlumnos.toArray(new String[0]);

        String[] horarios = {
                getString(R.string.seleccionar),
                "08:00", "08:30", "09:00", "09:30",
                "10:00", "10:30", "11:00", "11:30",
                "12:00", "12:30", "13:00", "13:30",
                "14:00", "14:30", "15:00", "15:30",
                "16:00", "16:30", "17:00", "17:30",
                "18:00", "18:30", "19:00", "19:30"
        };

        String[] duraciones = {
                getString(R.string.seleccionar),
                getString(R.string.duracion_30),
                getString(R.string.duracion_60),
                getString(R.string.duracion_90),
                getString(R.string.duracion_120)
        };

        String[] tiposClase = {
                getString(R.string.seleccionar),
                getString(R.string.tipo_individual),
                getString(R.string.tipo_grupal)
        };

        String[] canchas = {
                getString(R.string.seleccionar),
                getString(R.string.cancha_1),
                getString(R.string.cancha_2),
                getString(R.string.cancha_3),
                getString(R.string.cancha_4)
        };

        configurarSpinner(spAlumno, alumnos);
        configurarSpinner(spHora, horarios);
        configurarSpinner(spDuracion, duraciones);
        configurarSpinner(spTipoClase, tiposClase);
        configurarSpinner(spCancha, canchas);

        TextView tvFechaClase = vistaModal.findViewById(R.id.tvFechaClase);

        Calendar fechaClase = Calendar.getInstance();

        SimpleDateFormat formatoFechaClase = new SimpleDateFormat(
                "dd/MM/yyyy",
                new Locale("es", "AR")
        );

        tvFechaClase.setText(R.string.seleccionar);
        tvFechaClase.setTextColor(ContextCompat.getColor(requireContext(), R.color.gray));
        tvFechaClase.setBackgroundResource(R.drawable.bg_selector_modal);

        tvFechaClase.setOnClickListener(v -> {

            DatePickerDialog datePicker = new DatePickerDialog(
                    requireContext(),
                    (datePickerView, anio, mes, dia) -> {

                        fechaClase.set(anio, mes, dia);

                        tvFechaClase.setText(
                                formatoFechaClase.format(fechaClase.getTime())
                        );

                        // Cambiar apariencia al seleccionar fecha
                        tvFechaClase.setTextColor(ContextCompat.getColor(requireContext(), R.color.black));

                        tvFechaClase.setBackgroundResource(
                                R.drawable.bg_selector_seleccionado
                        );
                    },
                    fechaClase.get(Calendar.YEAR),
                    fechaClase.get(Calendar.MONTH),
                    fechaClase.get(Calendar.DAY_OF_MONTH)
            );

            datePicker.show();
        });


        TextView btnCerrar = vistaModal.findViewById(R.id.btnCerrarModal);
        Button btnCancelar = vistaModal.findViewById(R.id.btnCancelarClase);

        Button btnGuardarClase = vistaModal.findViewById(R.id.btnGuardarClase);

        btnGuardarClase.setOnClickListener(v -> {

            if (spAlumno.getSelectedItemPosition() == 0) {
                Toast.makeText(requireContext(),
                        R.string.error_seleccionar_alumno,
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (tvFechaClase.getText().toString().equals(getString(R.string.seleccionar))) {
                Toast.makeText(requireContext(),
                        R.string.error_seleccionar_fecha,
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (spHora.getSelectedItemPosition() == 0) {
                Toast.makeText(requireContext(),
                       R.string.error_seleccionar_hora,
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (spDuracion.getSelectedItemPosition() == 0) {
                Toast.makeText(requireContext(),
                        R.string.error_seleccionar_duracion,
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (spTipoClase.getSelectedItemPosition() == 0) {
                Toast.makeText(requireContext(),
                        R.string.error_seleccionar_tipo_clase,
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (spCancha.getSelectedItemPosition() == 0) {
                Toast.makeText(requireContext(),
                        R.string.error_seleccionar_cancha,
                        Toast.LENGTH_SHORT).show();
                return;
            }

            String alumno = spAlumno.getSelectedItem().toString();
            String fecha = tvFechaClase.getText().toString();
            String hora = spHora.getSelectedItem().toString();
            String duracionTexto = spDuracion.getSelectedItem().toString();
            int duracion = Integer.parseInt(duracionTexto.replace(" minutos", ""));
            String tipoClase = spTipoClase.getSelectedItem().toString();
            String cancha = spCancha.getSelectedItem().toString();

            Clase nuevaClase = new Clase(
                    alumno, fecha, hora, duracion, tipoClase, cancha
            );

            String[] partesHora = hora.split(":");

            int inicio = Integer.parseInt(partesHora[0]) * 60
                    + Integer.parseInt(partesHora[1]);

            int fin = inicio + duracion;

            if (fin > 20 * 60) {

                Toast.makeText(
                        requireContext(),
                        R.string.error_horario_limite,
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            if (haySuperposicion(nuevaClase)) {

                Toast.makeText(
                        requireContext(),
                        R.string.error_superposicion_clase,
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            clasesViewModel.agregarClase(nuevaClase);

            mostrarClases(requireView());

            modal.dismiss();

            Toast.makeText(
                    requireContext(),
                    getString(R.string.clase_creada, nuevaClase.getAlumno()),
                    Toast.LENGTH_SHORT
            ).show();
        });

        btnCerrar.setOnClickListener(v -> modal.dismiss());
        btnCancelar.setOnClickListener(v -> modal.dismiss());

        modal.show();

        FrameLayout bottomSheet = modal.findViewById(
                com.google.android.material.R.id.design_bottom_sheet
        );

        if (bottomSheet != null) {
            bottomSheet.setBackgroundResource(R.drawable.bg_bottom_sheet);
            bottomSheet.setClipToOutline(true);
        }
    }

    private void configurarSpinner(Spinner spinner, String[] opciones) {

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                R.layout.item_spinner_modal,
                opciones
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinner.setAdapter(adapter);

        spinner.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        TextView texto = (TextView) view;

                        if (position == 0) {
                            spinner.setBackgroundResource(
                                    R.drawable.bg_selector_modal
                            );
                            texto.setTextColor(ContextCompat.getColor(requireContext(), R.color.gray));

                        } else {
                            spinner.setBackgroundResource(
                                    R.drawable.bg_selector_seleccionado
                            );
                            texto.setTextColor(ContextCompat.getColor(requireContext(), R.color.black));
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                }
        );
    }

    @Override
    public void onResume() {
        super.onResume();

        if (getView() != null) {
            mostrarClases(requireView());
        }
    }

    private int dpToPx(int dp) {
        return (int) (dp *
                getResources().getDisplayMetrics().density);
    }
}