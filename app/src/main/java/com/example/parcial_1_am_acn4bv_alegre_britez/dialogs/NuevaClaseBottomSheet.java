package com.example.parcial_1_am_acn4bv_alegre_britez.dialogs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import java.util.ArrayList;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.AdapterView;
import android.widget.TextView;
import android.app.DatePickerDialog;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import android.widget.Button;
import android.widget.Toast;

import com.example.parcial_1_am_acn4bv_alegre_britez.R;
import com.example.parcial_1_am_acn4bv_alegre_britez.models.Alumno;
import com.example.parcial_1_am_acn4bv_alegre_britez.models.Clase;
import com.example.parcial_1_am_acn4bv_alegre_britez.viewmodels.AlumnosViewModel;
import com.example.parcial_1_am_acn4bv_alegre_britez.viewmodels.ClasesViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

public class NuevaClaseBottomSheet extends BottomSheetDialogFragment {
    private ClasesViewModel clasesViewModel;
    private AlumnosViewModel alumnosViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        clasesViewModel = new ViewModelProvider(requireActivity()).get(ClasesViewModel.class);
        alumnosViewModel = new ViewModelProvider(requireActivity()).get(AlumnosViewModel.class);

        View view = inflater.inflate(R.layout.bottom_sheet_nueva_clase, container,false);

        Spinner spAlumno = view.findViewById(R.id.spAlumno);
        Spinner spHora = view.findViewById(R.id.spHora);
        Spinner spDuracion = view.findViewById(R.id.spDuracion);
        Spinner spTipoClase = view.findViewById(R.id.spTipoClase);
        Spinner spCancha = view.findViewById(R.id.spCancha);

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

        TextView tvFechaClase = view.findViewById(R.id.tvFechaClase);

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

        TextView btnCerrar = view.findViewById(R.id.btnCerrarModal);
        Button btnCancelar = view.findViewById(R.id.btnCancelarClase);
        Button btnGuardarClase = view.findViewById(R.id.btnGuardarClase);

        btnCerrar.setOnClickListener(v -> dismiss());
        btnCancelar.setOnClickListener(v -> dismiss());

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
            int duracion = Integer.parseInt(
                    duracionTexto.replace(" minutos", "")
            );

            String tipoClase = spTipoClase.getSelectedItem().toString();
            String cancha = spCancha.getSelectedItem().toString();

            Clase nuevaClase = new Clase(
                    alumno,
                    fecha,
                    hora,
                    duracion,
                    tipoClase,
                    cancha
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

            dismiss();

            Toast.makeText(
                    requireContext(),
                    getString(R.string.clase_creada, nuevaClase.getAlumno()),
                    Toast.LENGTH_SHORT
            ).show();

        });

        return view;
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

    private boolean haySuperposicion(Clase nuevaClase) {

        for (Clase clase : clasesViewModel.getClases().getValue()) {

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
}
