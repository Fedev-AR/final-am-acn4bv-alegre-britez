package com.example.parcial_1_am_acn4bv_alegre_britez;

import android.app.TimePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class ModalActivity extends AppCompatActivity {

    private int horaSeleccionada = 10;
    private boolean horaElegida = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_modal);

        TextView btnCerrarModal = findViewById(R.id.btnCerrarModal);
        Button btnCancelar = findViewById(R.id.btnCancelar);
        Button btnAgregarClase = findViewById(R.id.btnAgregarClase);

        TextView selectorFecha = findViewById(R.id.selectorFecha);
        TextView selectorHora = findViewById(R.id.selectorHora);

        Spinner spinnerAlumno = findViewById(R.id.spinnerAlumno);
        Spinner spinnerTipoClase = findViewById(R.id.spinnerTipoClase);
        Spinner spinnerDuracion = findViewById(R.id.spinnerDuracion);
        Spinner spinnerCancha = findViewById(R.id.spinnerCancha);

        btnCerrarModal.setOnClickListener(v -> finish());
        btnCancelar.setOnClickListener(v -> finish());

        // Fecha de hoy bloqueada
        if (selectorFecha != null) {
            selectorFecha.setText("01/10/2026");
            selectorFecha.setTextColor(Color.parseColor("#333333"));
            selectorFecha.setOnClickListener(v ->
                    Toast.makeText(this, "Solo se pueden agendar turnos para la fecha en curso", Toast.LENGTH_SHORT).show()
            );
        }

        // Listas con opcion  instructiva
        String[] alumnos = {"Seleccionar alumno", "Martín Palermo", "Juan Román Riquelme", "Guillermo Barros Schelotto", "Carlos Tevez"};
        String[] tiposClase = {"Seleccionar tipo de clase", "Clase Particular", "Clase Grupal", "Entrenamiento Físico", "Clase Infantil"};
        String[] duraciones = {"Seleccionar duración", "1 hora", "2 horas"};
        String[] canchas = {"Seleccionar cancha", "Cancha 1 (Polvo)", "Cancha 2 (Cemento)", "Cancha 3 (Césped)"};

        poblarSpinnerLimpio(spinnerAlumno, alumnos);
        poblarSpinnerLimpio(spinnerTipoClase, tiposClase);
        poblarSpinnerLimpio(spinnerDuracion, duraciones);
        poblarSpinnerLimpio(spinnerCancha, canchas);

        // Selector de hora arrancando en blanco
        if (selectorHora != null) {
            selectorHora.setText("Seleccionar hora");
            selectorHora.setTextColor(Color.parseColor("#9E9E9E"));
            selectorHora.setOnClickListener(v -> {
                TimePickerDialog timePicker = new TimePickerDialog(this,
                        (view, hourOfDay, minute) -> {
                            if (hourOfDay < 8 || hourOfDay > 20) {
                                Toast.makeText(this, "Horario habilitado: 08:00 a 20:00 hs", Toast.LENGTH_SHORT).show();
                                return;
                            }
                            horaSeleccionada = hourOfDay;
                            horaElegida = true;
                            selectorHora.setText(String.format(Locale.getDefault(), "%02d:00", hourOfDay));
                            selectorHora.setTextColor(Color.parseColor("#333333"));
                        },
                        10, 0, true
                );
                timePicker.show();
            });
        }

        // Btn Agregar clase
        btnAgregarClase.setOnClickListener(v -> {
            if (spinnerAlumno.getSelectedItemPosition() == 0) {
                Toast.makeText(this, "Por favor seleccione un alumno", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!horaElegida) {
                Toast.makeText(this, "Por favor seleccione una hora", Toast.LENGTH_SHORT).show();
                return;
            }

            String alumno = spinnerAlumno.getSelectedItem().toString();
            String tipo = (spinnerTipoClase.getSelectedItemPosition() > 0)
                    ? spinnerTipoClase.getSelectedItem().toString()
                    : "Clase Particular";
            String duracion = (spinnerDuracion.getSelectedItemPosition() > 0)
                    ? spinnerDuracion.getSelectedItem().toString()
                    : "1 hora";

            int horasDuracion = duracion.contains("2") ? 2 : 1;

            Intent resultado = new Intent();
            resultado.putExtra("alumno", alumno);
            resultado.putExtra("tipo", tipo);
            resultado.putExtra("hora", horaSeleccionada);
            resultado.putExtra("duracion", horasDuracion);

            setResult(RESULT_OK, resultado);
            finish();
        });
    }

    private void poblarSpinnerLimpio(Spinner spinner, String[] items) {
        if (spinner == null) return;
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, items) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                TextView tv = (TextView) super.getView(position, convertView, parent);
                // Si es la primera posición (placeholder) se ve gris claro; si ya seleccionó, texto oscuro
                tv.setTextColor(position == 0 ? Color.parseColor("#9E9E9E") : Color.parseColor("#212121"));
                tv.setTextSize(14);
                return tv;
            }

            @Override
            public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                TextView tv = (TextView) super.getDropDownView(position, convertView, parent);
                tv.setBackgroundColor(Color.WHITE); // Fondo blanco asegurado
                tv.setTextColor(position == 0 ? Color.GRAY : Color.parseColor("#212121")); // Texto oscuro
                tv.setTextSize(14);
                tv.setPadding(32, 28, 32, 28);
                return tv;
            }
        };
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }
}