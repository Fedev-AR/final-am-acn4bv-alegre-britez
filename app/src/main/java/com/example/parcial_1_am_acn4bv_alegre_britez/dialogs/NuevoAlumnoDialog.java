package com.example.parcial_1_am_acn4bv_alegre_britez.dialogs;

import android.app.AlertDialog;
import android.content.Context;
import android.text.InputType;
import android.view.Gravity;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.parcial_1_am_acn4bv_alegre_britez.R;
import com.example.parcial_1_am_acn4bv_alegre_britez.firebase.FirestoreManager;
import com.example.parcial_1_am_acn4bv_alegre_britez.models.Alumno;
import com.example.parcial_1_am_acn4bv_alegre_britez.viewmodels.AlumnosViewModel;

import java.util.ArrayList;

public class NuevoAlumnoDialog {
    private final Context context;
    private final AlumnosViewModel alumnosViewModel;
    private final FirestoreManager firestoreManager;
    private final String[] paletaColores;
    private final Runnable onAlumnoGuardado;
    private EditText inputNombre;
    private EditText inputTelefono;
    private EditText inputDescripcion;
    private Spinner spinnerModalidad;

    public NuevoAlumnoDialog(FragmentActivity activity, Runnable onAlumnoGuardado) {
        this.context = activity;
        this.alumnosViewModel = new ViewModelProvider(activity)
                .get(AlumnosViewModel.class);
        this.firestoreManager = new FirestoreManager();
        this.onAlumnoGuardado = onAlumnoGuardado;
        this.paletaColores = context.getResources()
                .getStringArray(R.array.paleta_colores_avatar);
    }

    public void mostrar() {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);

        builder.setTitle(R.string.modal_nuevo_alumno_titulo);
        builder.setView(crearFormulario());

        builder.setPositiveButton(R.string.guardar, null);
        builder.setNegativeButton(R.string.cancelar, null);

        AlertDialog dialog = builder.create();

        configurarEventos(dialog);

        dialog.show();
    }

    private LinearLayout crearFormulario() {
        LinearLayout layoutDialogo = new LinearLayout(context);
        layoutDialogo.setOrientation(LinearLayout.VERTICAL);

        layoutDialogo.setPadding(
                (int) context.getResources().getDimension(R.dimen.espacio_grande),
                (int) context.getResources().getDimension(R.dimen.espacio_base),
                (int) context.getResources().getDimension(R.dimen.espacio_grande),
                (int) context.getResources().getDimension(R.dimen.espacio_chico)
        );

        inputNombre = new EditText(context);
        inputNombre.setHint(R.string.hint_nombre_apellido);
        layoutDialogo.addView(inputNombre);

        inputTelefono = new EditText(context);
        inputTelefono.setHint(R.string.hint_telefono_alumno);
        inputTelefono.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
        layoutDialogo.addView(inputTelefono);

        spinnerModalidad = new Spinner(context);
        configurarSpinnerModalidad();
        layoutDialogo.addView(spinnerModalidad);

        inputDescripcion = new EditText(context);
        inputDescripcion.setHint(R.string.hint_descripcion_alumno);
        inputDescripcion.setInputType(
                InputType.TYPE_CLASS_TEXT
                        | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                        | InputType.TYPE_TEXT_FLAG_MULTI_LINE
        );
        inputDescripcion.setMinLines(1);
        inputDescripcion.setMaxLines(4);
        inputDescripcion.setGravity(Gravity.TOP | Gravity.START);

        LinearLayout.LayoutParams paramsDesc = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        paramsDesc.topMargin = (int) context.getResources().getDimension(R.dimen.espacio_chico);
        inputDescripcion.setLayoutParams(paramsDesc);

        String telefono = inputTelefono.getText().toString().trim();


        layoutDialogo.addView(inputDescripcion);

        return layoutDialogo;
    }

    private void configurarSpinnerModalidad() {
        String[] opciones = {
                context.getString(R.string.tipo_individual),
                context.getString(R.string.tipo_grupal)
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                context,
                android.R.layout.simple_spinner_dropdown_item,
                opciones
        );

        spinnerModalidad.setAdapter(adapter);
    }

    private void configurarEventos(AlertDialog dialog) {
        dialog.setOnShowListener(v -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(boton -> guardarAlumno(dialog)));
    }

    private void guardarAlumno(AlertDialog dialog) {
        String nombre = inputNombre.getText().toString().trim();

        if (nombre.isEmpty()) {
            inputNombre.setError(context.getString(R.string.error_nombre_obligatorio));
            return;
        }

        String telefono = inputTelefono.getText().toString().trim();
        String modalidad = spinnerModalidad.getSelectedItem().toString();


        if (telefono.isEmpty()) {
            inputTelefono.setError("Ingresá un número de teléfono");
            inputTelefono.requestFocus();
            return;
        } else if (!telefono.matches("^[0-9+\\s()-]{7,20}$")) {
            inputTelefono.setError(context.getString(R.string.error_telefono_invalido));
            inputTelefono.requestFocus();
            return;
        }


        String color = obtenerColorAvatar();
        String descripcion = inputDescripcion.getText().toString().trim();

        Alumno nuevoAlumno = new Alumno(nombre, modalidad, telefono, color, descripcion);

        alumnosViewModel.agregarAlumno(nuevoAlumno);
        dialog.dismiss();

        firestoreManager.guardarAlumno(
                context,
                nuevoAlumno,
                new FirestoreManager.OnOperacionListener() {
                    @Override
                    public void onSuccess() {
                        Toast.makeText(
                                context,
                                R.string.alumno_agregado_correctamente,
                                Toast.LENGTH_SHORT
                        ).show();

                        if (onAlumnoGuardado != null) {
                            onAlumnoGuardado.run();
                        }
                    }

                    @Override
                    public void onFailure(Exception e) {
                        android.util.Log.e("NuevoAlumnoDialog", "Error al guardar alumno en Firestore", e);
                        Toast.makeText(
                                context,
                                R.string.error_guardar_alumno_firestore,
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );
    }

    private String obtenerColorAvatar() {
        ArrayList<Alumno> listaAlumnos = alumnosViewModel.getAlumnos().getValue();

        int cantidadAlumnos = listaAlumnos != null ? listaAlumnos.size() : 0;

        return paletaColores[cantidadAlumnos % paletaColores.length];
    }
}