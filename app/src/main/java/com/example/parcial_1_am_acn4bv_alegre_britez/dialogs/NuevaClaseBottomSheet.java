package com.example.parcial_1_am_acn4bv_alegre_britez.dialogs;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.parcial_1_am_acn4bv_alegre_britez.R;
import com.example.parcial_1_am_acn4bv_alegre_britez.firebase.FirestoreManager;
import com.example.parcial_1_am_acn4bv_alegre_britez.models.Alumno;
import com.example.parcial_1_am_acn4bv_alegre_britez.models.Clase;
import com.example.parcial_1_am_acn4bv_alegre_britez.utils.FechaClase;
import com.example.parcial_1_am_acn4bv_alegre_britez.utils.TarifaClase;
import com.example.parcial_1_am_acn4bv_alegre_britez.viewmodels.AlumnosViewModel;
import com.example.parcial_1_am_acn4bv_alegre_britez.viewmodels.ClasesViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import java.text.Collator;
import java.util.Collections;

    public class NuevaClaseBottomSheet extends BottomSheetDialogFragment {
        private static final int HORA_INICIO_AGENDA = 8;
        private static final int HORA_FIN_AGENDA = 20;
        private static final int MINUTOS_POR_HORA = 60;
        private static final int INTERVALO_HORARIO = 30;
        private static final int[] DURACIONES_MINUTOS = {30, 60, 90, 120};

        private ClasesViewModel clasesViewModel;
        private AlumnosViewModel alumnosViewModel;
        private FirestoreManager firestoreManager;
        private Spinner spAlumno;
        private Spinner spHora;
        private Spinner spDuracion;
        private Spinner spTipoClase;
        private Spinner spCancha;
        private TextView tvFechaClase;

        @Nullable
        @Override
        public View onCreateView(@NonNull LayoutInflater inflater,
                                 @Nullable ViewGroup container,
                                 @Nullable Bundle savedInstanceState) {

            clasesViewModel = new ViewModelProvider(requireActivity()).get(ClasesViewModel.class);
            alumnosViewModel = new ViewModelProvider(requireActivity()).get(AlumnosViewModel.class);
            firestoreManager = new FirestoreManager();

            View view = inflater.inflate(R.layout.bottom_sheet_nueva_clase, container, false);

            inicializarComponentes(view);
            configurarSpinners();
            configurarSelectorFecha();
            configurarEventos(view);
            cargarAlumnosSiEsNecesario();

            return view;
        }

        private void cargarAlumnosSiEsNecesario() {
            firestoreManager.obtenerAlumnosDelUsuarioActual(
                    requireContext(),
                    new FirestoreManager.OnAlumnosCargadosListener() {
                        @Override
                        public void onSuccess(List<Alumno> alumnos) {
                            if (!isAdded()) return;

                            List<Alumno> listaFinal = (alumnos != null)
                                    ? alumnos
                                    : new ArrayList<>();

                            // Si el ViewModel tenía alumnos locales y Firestore devolvió vacío, no pisar
                            ArrayList<Alumno> actuales = alumnosViewModel.getAlumnos().getValue();
                            if (listaFinal.isEmpty() && actuales != null && !actuales.isEmpty()) {
                                actualizarSpinnerAlumnos(actuales);
                                return;
                            }

                            actualizarSpinnerAlumnos(listaFinal);
                        }

                        @Override
                        public void onFailure(Exception e) {
                            if (!isAdded()) return;
                            ArrayList<Alumno> actuales = alumnosViewModel.getAlumnos().getValue();
                            if (actuales != null && !actuales.isEmpty()) {
                                actualizarSpinnerAlumnos(actuales);
                            }
                        }
                    }
            );
        }

        private void actualizarSpinnerAlumnos(List<Alumno> alumnos) {
            java.util.Set<String> vistos = new java.util.HashSet<>();
            ArrayList<String> nombresUnicos = new ArrayList<>();

            for (Alumno alumno : alumnos) {
                if (alumno != null && alumno.getNombre() != null) {
                    String nombre = alumno.getNombre().trim();
                    String clave = nombre.toLowerCase(Locale.ROOT);
                    if (!nombre.isEmpty() && vistos.add(clave)) {
                        nombresUnicos.add(nombre);
                    }
                }
            }

            Collator collator = Collator.getInstance(Locale.forLanguageTag("es-AR"));
            collator.setStrength(Collator.PRIMARY);

            Collections.sort(nombresUnicos, (a, b) -> {
                String primerNombreA = a.split("\\s+")[0];
                String primerNombreB = b.split("\\s+")[0];
                int cmp = collator.compare(primerNombreA, primerNombreB);
                return (cmp != 0) ? cmp : collator.compare(a, b);
            });

            ArrayList<String> nombresAlumnos = new ArrayList<>();
            nombresAlumnos.add(getString(R.string.seleccionar));
            nombresAlumnos.addAll(nombresUnicos);

            configurarSpinnerIndividual(spAlumno, nombresAlumnos.toArray(new String[0]));
        }

        private void inicializarComponentes(View view) {
            spAlumno = view.findViewById(R.id.spAlumno);
            spHora = view.findViewById(R.id.spHora);
            spDuracion = view.findViewById(R.id.spDuracion);
            spTipoClase = view.findViewById(R.id.spTipoClase);
            spCancha = view.findViewById(R.id.spCancha);
            tvFechaClase = view.findViewById(R.id.tvFechaClase);
        }

        private void configurarSpinners() {
            ArrayList<String> nombresAlumnos = new ArrayList<>();
            nombresAlumnos.add(getString(R.string.seleccionar));

            ArrayList<Alumno> listaAlumnos = alumnosViewModel.getAlumnos().getValue();
            if (listaAlumnos != null) {
                for (Alumno alumno : listaAlumnos) {
                    nombresAlumnos.add(alumno.getNombre());
                }
            }

            String[] alumnos = nombresAlumnos.toArray(new String[0]);
            String[] horarios = generarHorarios();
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

            configurarSpinnerIndividual(spAlumno, alumnos);
            configurarSpinnerIndividual(spHora, horarios);
            configurarSpinnerIndividual(spDuracion, duraciones);
            configurarSpinnerIndividual(spTipoClase, tiposClase);
            configurarSpinnerIndividual(spCancha, canchas);
        }

        private String[] generarHorarios() {
            ArrayList<String> horarios = new ArrayList<>();
            horarios.add(getString(R.string.seleccionar));

            for (int hora = HORA_INICIO_AGENDA; hora < HORA_FIN_AGENDA; hora++) {
                for (int minuto = 0; minuto < MINUTOS_POR_HORA; minuto += INTERVALO_HORARIO) {
                    horarios.add(String.format(Locale.US, "%02d:%02d", hora, minuto));
                }
            }

            return horarios.toArray(new String[0]);
        }

        private void configurarSelectorFecha() {
            Calendar fechaClase = Calendar.getInstance(
                    FechaClase.obtenerZonaHoraria()
            );
            tvFechaClase.setText(R.string.seleccionar);
            tvFechaClase.setTextColor(ContextCompat.getColor(requireContext(), R.color.gray));
            tvFechaClase.setBackgroundResource(R.drawable.bg_selector_modal);
            tvFechaClase.setOnClickListener(v -> mostrarCalendario(fechaClase));
        }

        private void mostrarCalendario(Calendar fechaClase) {
            SimpleDateFormat formatoFechaClase = new SimpleDateFormat(
                    "dd/MM/yyyy",
                    Locale.forLanguageTag("es-AR")
            );

            formatoFechaClase.setTimeZone(FechaClase.obtenerZonaHoraria());

            DatePickerDialog datePicker = new DatePickerDialog(
                    requireContext(),
                    (datePickerView, anio, mes, dia) -> {
                        fechaClase.set(anio, mes, dia);
                        tvFechaClase.setText(formatoFechaClase.format(fechaClase.getTime()));
                        tvFechaClase.setTextColor(ContextCompat.getColor(requireContext(), R.color.black));
                        tvFechaClase.setBackgroundResource(R.drawable.bg_selector_seleccionado);
                    },
                    fechaClase.get(Calendar.YEAR),
                    fechaClase.get(Calendar.MONTH),
                    fechaClase.get(Calendar.DAY_OF_MONTH)
            );

            datePicker.show();
        }

        private void configurarEventos(View view) {
            TextView btnCerrar = view.findViewById(R.id.btnCerrarModal);
            Button btnCancelar = view.findViewById(R.id.btnCancelarClase);
            Button btnGuardarClase = view.findViewById(R.id.btnGuardarClase);

            btnCerrar.setOnClickListener(v -> dismiss());
            btnCancelar.setOnClickListener(v -> dismiss());
            btnGuardarClase.setOnClickListener(v -> guardarClase());
        }

        private void guardarClase() {
            if (!validarCampos()) {
                return;
            }

            String alumno = spAlumno.getSelectedItem().toString();
            String fecha = tvFechaClase.getText().toString();
            String hora = spHora.getSelectedItem().toString();
            int duracion = DURACIONES_MINUTOS[spDuracion.getSelectedItemPosition() - 1];
            String tipoClase = spTipoClase.getSelectedItem().toString();
            String cancha = spCancha.getSelectedItem().toString();
            long importe = TarifaClase.calcularImporte(
                    requireContext(),
                    tipoClase,
                    duracion
            );

            Clase nuevaClase = new Clase(
                    null,
                    alumno,
                    fecha,
                    hora,
                    duracion,
                    tipoClase,
                    cancha,
                    importe,
                    false,
                    null
            );

            int inicio = convertirHoraAMinutos(hora);
            int fin = inicio + duracion;

            if (fin > HORA_FIN_AGENDA * MINUTOS_POR_HORA) {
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

            Button btnGuardarClase = requireView().findViewById(R.id.btnGuardarClase);

            btnGuardarClase.setEnabled(false);

            firestoreManager.guardarClase(
                    requireContext(),
                    nuevaClase,
                    new FirestoreManager.OnClaseGuardadaListener() {

                        @Override
                        public void onSuccess(String id) {

                            Clase claseGuardada = new Clase(
                                    id,
                                    nuevaClase.getAlumno(),
                                    nuevaClase.getFecha(),
                                    nuevaClase.getHora(),
                                    nuevaClase.getDuracion(),
                                    nuevaClase.getTipoClase(),
                                    nuevaClase.getCancha(),
                                    nuevaClase.getImporte(),
                                    nuevaClase.isCobrado(),
                                    nuevaClase.getFechaCobro()
                            );

                            clasesViewModel.agregarClase(claseGuardada);
                            Bundle resultado = new Bundle();
                            resultado.putBoolean("clase_guardada", true);
                            getParentFragmentManager().setFragmentResult("nueva_clase_guardada", resultado);
                            
                            if (isAdded()) {
                                dismiss();
                            }
                        }

                        @Override
                        public void onFailure(Exception e) {
                            if (getView() != null) {
                                btnGuardarClase.setEnabled(true);
                            }
                        }
                    }
            );
        }

        private boolean validarCampos() {
            if (spAlumno.getSelectedItemPosition() == 0) {
                Toast.makeText(requireContext(),
                        R.string.error_seleccionar_alumno,
                        Toast.LENGTH_SHORT).show();
                return false;
            }

            if (tvFechaClase.getText().toString().equals(getString(R.string.seleccionar))) {
                Toast.makeText(requireContext(),
                        R.string.error_seleccionar_fecha,
                        Toast.LENGTH_SHORT).show();
                return false;
            }

            if (spHora.getSelectedItemPosition() == 0) {
                Toast.makeText(requireContext(),
                        R.string.error_seleccionar_hora,
                        Toast.LENGTH_SHORT).show();
                return false;
            }

            if (spDuracion.getSelectedItemPosition() == 0) {
                Toast.makeText(requireContext(),
                        R.string.error_seleccionar_duracion,
                        Toast.LENGTH_SHORT).show();
                return false;
            }

            if (spTipoClase.getSelectedItemPosition() == 0) {
                Toast.makeText(requireContext(),
                        R.string.error_seleccionar_tipo_clase,
                        Toast.LENGTH_SHORT).show();
                return false;
            }

            if (spCancha.getSelectedItemPosition() == 0) {
                Toast.makeText(requireContext(),
                        R.string.error_seleccionar_cancha,
                        Toast.LENGTH_SHORT).show();
                return false;
            }

            return true;
        }

        private int convertirHoraAMinutos(String hora) {
            String[] partesHora = hora.split(":");
            return Integer.parseInt(partesHora[0]) * MINUTOS_POR_HORA
                    + Integer.parseInt(partesHora[1]);
        }

        private void configurarSpinnerIndividual(Spinner spinner, String[] opciones) {
            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    requireContext(),
                    R.layout.item_spinner_modal,
                    opciones
            );

            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinner.setAdapter(adapter);

            spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    if (view instanceof TextView) {
                        TextView texto = (TextView) view;
                        if (position == 0) {
                            spinner.setBackgroundResource(R.drawable.bg_selector_modal);
                            texto.setTextColor(ContextCompat.getColor(requireContext(), R.color.gray));
                        } else {
                            spinner.setBackgroundResource(R.drawable.bg_selector_seleccionado);
                            texto.setTextColor(ContextCompat.getColor(requireContext(), R.color.black));
                        }
                    }
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }
            });
        }

        private boolean haySuperposicion(Clase nuevaClase) {
            int inicioNueva = convertirHoraAMinutos(nuevaClase.getHora());
            int finNueva = inicioNueva + nuevaClase.getDuracion();

            ArrayList<Clase> listaClases = clasesViewModel.getClases().getValue();
            if (listaClases == null) {
                return false;
            }

            for (Clase clase : listaClases) {
                if (clase.getFecha().equals(nuevaClase.getFecha())) {
                    int inicioExistente = convertirHoraAMinutos(clase.getHora());
                    int finExistente = inicioExistente + clase.getDuracion();

                    if (inicioNueva < finExistente && finNueva > inicioExistente) {
                        return true;
                    }
                }
            }

            return false;
        }


























































    //////////////////////////////fin//////////////////////
}