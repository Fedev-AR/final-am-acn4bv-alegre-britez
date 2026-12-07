package com.example.parcial_1_am_acn4bv_alegre_britez.dialogs;

import android.app.AlertDialog;
import android.content.Context;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;
import androidx.fragment.app.FragmentActivity;

import com.example.parcial_1_am_acn4bv_alegre_britez.models.Alumno;
import com.example.parcial_1_am_acn4bv_alegre_britez.viewmodels.AlumnosViewModel;

public class NuevoAlumnoDialog {
    private final Context context;
    private final AlumnosViewModel alumnosViewModel;
    private final String[] paletaColores = {
            "#4DD0E1",
            "#FFD54F",
            "#FF8A80",
            "#81D4FA",
            "#7986CB",
            "#81C784"
    };
    private final Runnable onAlumnoGuardado;

    public NuevoAlumnoDialog(FragmentActivity activity, Runnable onAlumnoGuardado) {
        this.context = activity;
        this.alumnosViewModel = new ViewModelProvider(activity)
                .get(AlumnosViewModel.class);
        this.onAlumnoGuardado = onAlumnoGuardado;
    }

    public void mostrar() {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Nuevo Alumno");

        LinearLayout layoutDialogo = new LinearLayout(context);
        layoutDialogo.setOrientation(LinearLayout.VERTICAL);
        layoutDialogo.setPadding(24, 16, 24, 8);

        final EditText inputNombre = new EditText(context);
        inputNombre.setHint("Nombre y apellido (ej. Juan Pérez)");
        layoutDialogo.addView(inputNombre);

        final EditText inputTelefono = new EditText(context);
        inputTelefono.setHint("Teléfono (ej. 11 4455-6677)");
        layoutDialogo.addView(inputTelefono);

        final Spinner spinnerModalidad = new Spinner(context);

        String[] opciones = {"Individual", "Grupal"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                context,
                android.R.layout.simple_spinner_dropdown_item,
                opciones
        );

        spinnerModalidad.setAdapter(adapter);
        layoutDialogo.addView(spinnerModalidad);

        builder.setView(layoutDialogo);

        builder.setPositiveButton("Guardar", null);

        builder.setNegativeButton("Cancelar", null);
        AlertDialog dialog = builder.create();

        dialog.setOnShowListener(v -> {

            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(boton -> {

                String nombre = inputNombre.getText().toString().trim();

                if (nombre.isEmpty()) {
                    inputNombre.setError("El nombre es obligatorio");
                    return;
                }

                String telefono = inputTelefono.getText().toString().trim();
                String modalidad = spinnerModalidad.getSelectedItem().toString();

                if (telefono.isEmpty()) {
                    telefono = "Sin teléfono";
                }

                int cantidadAlumnos = alumnosViewModel.getAlumnos().getValue().size();
                String color = paletaColores[cantidadAlumnos % paletaColores.length];

                Alumno nuevoAlumno = new Alumno(nombre, modalidad, telefono, color);

                alumnosViewModel.agregarAlumno(nuevoAlumno);

                if (onAlumnoGuardado != null) {
                    onAlumnoGuardado.run();
                }

                Toast.makeText(
                        context,
                        "Alumno agregado correctamente",
                        Toast.LENGTH_SHORT
                ).show();

                dialog.dismiss();

            });
        });

        dialog.show();
    }
}
