package com.example.parcial_1_am_acn4bv_alegre_britez.fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.ContextCompat;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.List;
import androidx.lifecycle.ViewModelProvider;

import com.example.parcial_1_am_acn4bv_alegre_britez.activities.DetalleAlumnoActivity;
import com.example.parcial_1_am_acn4bv_alegre_britez.R;
import com.example.parcial_1_am_acn4bv_alegre_britez.dialogs.NuevoAlumnoDialog;
import com.example.parcial_1_am_acn4bv_alegre_britez.models.Alumno;
import com.example.parcial_1_am_acn4bv_alegre_britez.viewmodels.AlumnosViewModel;

public class ThirdFragment extends Fragment {
    private LinearLayout contenedorListaAlumnos;
    private TextView chipTodos, chipIndividuales, chipGrupales;
    private EditText etBuscarAlumno;

    private List<Alumno> listaCompletaAlumnos;
    private AlumnosViewModel alumnosViewModel;
    private String filtroModalidadActual = "Todos";
    private String textoBusquedaActual = "";
    private String[] paletaColores;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_third, container, false);

        paletaColores = getResources().getStringArray(R.array.paleta_colores_avatar);

        // OK
        alumnosViewModel = new ViewModelProvider(requireActivity()).get(AlumnosViewModel.class);
        listaCompletaAlumnos = alumnosViewModel.getAlumnos().getValue();

        // llamado de componentes
        contenedorListaAlumnos = view.findViewById(R.id.contenedorListaAlumnos);
        chipTodos = view.findViewById(R.id.chipTodos);
        chipIndividuales = view.findViewById(R.id.chipIndividuales);
        chipGrupales = view.findViewById(R.id.chipGrupales);
        etBuscarAlumno = view.findViewById(R.id.etBuscarAlumno);
        ImageButton btnAgregarAlumno = view.findViewById(R.id.btnAgregarAlumno);

        // config. de los filtros
        chipTodos.setOnClickListener(v -> aplicarFiltroModalidad("Todos"));
        chipIndividuales.setOnClickListener(v -> aplicarFiltroModalidad("Individual"));
        chipGrupales.setOnClickListener(v -> aplicarFiltroModalidad("Grupal"));

        // config. buscador de alumnos
        etBuscarAlumno.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                textoBusquedaActual = s.toString().trim().toLowerCase();
                renderizarListaAlumnos();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // config. agregar un alumno nuevo
        btnAgregarAlumno.setOnClickListener(v -> {
            NuevoAlumnoDialog dialog = new NuevoAlumnoDialog(
                    requireActivity(),
                    null
            );
            dialog.mostrar();
        });

        // filtro aplicado por defecto
        aplicarFiltroModalidad("Todos");

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        alumnosViewModel.getAlumnos().observe(getViewLifecycleOwner(), lista -> {
            listaCompletaAlumnos = lista;
            renderizarListaAlumnos();
        });
    }

    /**
     * Actualiza la vista segun el filtro
     */
    private void aplicarFiltroModalidad(String modalidad) {
        filtroModalidadActual = modalidad;

        actualizarEstiloChip(chipTodos, modalidad.equals("Todos"));
        actualizarEstiloChip(chipIndividuales, modalidad.equals("Individual"));
        actualizarEstiloChip(chipGrupales, modalidad.equals("Grupal"));

        renderizarListaAlumnos();
    }

    private void actualizarEstiloChip(TextView chip, boolean activo) {
        GradientDrawable fondo = new GradientDrawable();
        fondo.setCornerRadius(
                (int) getResources().getDimension(R.dimen.radio_borde_chip)
        );

        if (activo) {
            fondo.setColor(ContextCompat.getColor(requireContext(), R.color.fondo_chip_activo));
            chip.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
            chip.setTypeface(null, Typeface.BOLD);
        } else {
            fondo.setColor(ContextCompat.getColor(requireContext(), R.color.fondo_neutro));
            chip.setTextColor(ContextCompat.getColor(requireContext(), R.color.texto_chip_inactivo));
            chip.setTypeface(null, Typeface.NORMAL);
        }

        chip.setBackground(fondo);
    }

    /**
     * Limpia  y la lista de alumnos segun  activo.
     */
    private void renderizarListaAlumnos() {
        if (contenedorListaAlumnos == null) return;
        contenedorListaAlumnos.removeAllViews();

        for (Alumno alumno : listaCompletaAlumnos) {
            boolean coincideModalidad = filtroModalidadActual.equals("Todos")
                    || alumno.getModalidad().equalsIgnoreCase(filtroModalidadActual);

            boolean coincideBusqueda = textoBusquedaActual.isEmpty()
                    || alumno.getNombre().toLowerCase().contains(textoBusquedaActual);

            if (coincideModalidad && coincideBusqueda) {
                contenedorListaAlumnos.addView(crearFilaAlumno(alumno));
                contenedorListaAlumnos.addView(crearSeparador());
            }
        }
    }

    /**
     * Item alumno en agenda.
     */
    private View crearFilaAlumno(Alumno alumno) {
        LinearLayout fila = new LinearLayout(requireContext());
        fila.setOrientation(LinearLayout.HORIZONTAL);
        fila.setGravity(Gravity.CENTER_VERTICAL);
        fila.setPadding(
                (int) getResources().getDimension(R.dimen.espacio_amplio),
                (int) getResources().getDimension(R.dimen.espacio_medioL),
                (int) getResources().getDimension(R.dimen.espacio_amplio),
                (int) getResources().getDimension(R.dimen.espacio_medioL)
        );

       //avatar
        TextView avatar = new TextView(requireContext());
        avatar.setText(obtenerIniciales(alumno.getNombre()));
        avatar.setTextColor(ContextCompat.getColor(requireContext(), R.color.white));
        avatar.setTextSize(
                TypedValue.COMPLEX_UNIT_PX,
                getResources().getDimension(R.dimen.texto_normal_intermedio)
        );
        avatar.setTypeface(null, Typeface.BOLD);
        avatar.setGravity(Gravity.CENTER);

        GradientDrawable circulo = new GradientDrawable();
        circulo.setShape(GradientDrawable.OVAL);
        circulo.setColor(Color.parseColor(alumno.getColorAvatar()));
        avatar.setBackground(circulo);

        LinearLayout.LayoutParams avatarParams =
                new LinearLayout.LayoutParams(
                        (int) getResources().getDimension(R.dimen.tamano_avatar_alumno),
                        (int) getResources().getDimension(R.dimen.tamano_avatar_alumno)
                );
        avatarParams.setMarginEnd(
                (int) getResources().getDimension(R.dimen.espacio_medioL)
        );
        avatar.setLayoutParams(avatarParams);

        // datos de tarjeta almno
        LinearLayout columnaDatos = new LinearLayout(requireContext());
        columnaDatos.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams datosParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        columnaDatos.setLayoutParams(datosParams);

        TextView tvNombre = new TextView(requireContext());
        tvNombre.setText(alumno.getNombre());
        tvNombre.setTextColor(ContextCompat.getColor(requireContext(), R.color.texto_oscuro));
        tvNombre.setTextSize(
                TypedValue.COMPLEX_UNIT_PX,
                getResources().getDimension(R.dimen.texto_normal_intermedio)
        );
        tvNombre.setTypeface(null, Typeface.BOLD);

        TextView tvModalidad = new TextView(requireContext());
        tvModalidad.setText(alumno.getModalidad());
        tvModalidad.setTextColor(ContextCompat.getColor(requireContext(), R.color.texto_modalidad_alumno));
        tvModalidad.setTextSize(
                TypedValue.COMPLEX_UNIT_PX,
                getResources().getDimension(R.dimen.texto_chip)
        );

        TextView tvTelefono = new TextView(requireContext());
        tvTelefono.setText(alumno.getTelefono());
        tvTelefono.setTextColor(ContextCompat.getColor(requireContext(), R.color.texto_telefono_alumno));
        tvTelefono.setTextSize(
                TypedValue.COMPLEX_UNIT_PX,
                getResources().getDimension(R.dimen.texto_chico)
        );

        columnaDatos.addView(tvNombre);
        columnaDatos.addView(tvModalidad);
        columnaDatos.addView(tvTelefono);

        // 3. Flecha indicadora derecha
        TextView tvFlecha = new TextView(requireContext());
        tvFlecha.setText(R.string.flecha_detalle_alumno);
        tvFlecha.setTextColor(ContextCompat.getColor(requireContext(), R.color.texto_atenuado));
        tvFlecha.setTextSize(
                TypedValue.COMPLEX_UNIT_PX,
                getResources().getDimension(R.dimen.texto_flecha_detalle)
        );

        fila.addView(avatar);
        fila.addView(columnaDatos);
        fila.addView(tvFlecha);

        fila.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), DetalleAlumnoActivity.class);

            intent.putExtra("nombre", alumno.getNombre());
            intent.putExtra("telefono", alumno.getTelefono());
            intent.putExtra("modalidad", alumno.getModalidad());

            startActivity(intent);
        });

        return fila;
    }

    /**
     * linea divisoria  entre alumnos.
     */
    private View crearSeparador() {
        View linea = new View(requireContext());
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (int) getResources().getDimension(R.dimen.grosor_borde_chico)
        );
        params.setMarginStart(
                (int) getResources().getDimension(R.dimen.margen_inicio_separador_alumno)
        );

        params.setMarginEnd(
                (int) getResources().getDimension(R.dimen.espacio_amplio)
        );
        linea.setLayoutParams(params);
        linea.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.fondo_neutro));
        return linea;
    }

    /**
     * modal/form para dar de alta un nuevo alumno
     *
     */
    private void mostrarDialogoNuevoAlumno() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle(R.string.modal_nuevo_alumno_titulo);

        LinearLayout layoutDialogo = new LinearLayout(requireContext());
        layoutDialogo.setOrientation(LinearLayout.VERTICAL);
        layoutDialogo.setPadding(
                (int) getResources().getDimension(R.dimen.espacio_grande),
                (int) getResources().getDimension(R.dimen.espacio_base),
                (int) getResources().getDimension(R.dimen.espacio_grande),
                (int) getResources().getDimension(R.dimen.espacio_chico)
        );

        final EditText inputNombre = new EditText(requireContext());
        inputNombre.setHint(R.string.hint_nombre_apellido);
        layoutDialogo.addView(inputNombre);

        final EditText inputTelefono = new EditText(requireContext());
        inputTelefono.setHint(R.string.hint_telefono_alumno);
        layoutDialogo.addView(inputTelefono);

        final Spinner spinnerModalidad = new Spinner(requireContext());
        String[] opciones = {
                getString(R.string.tipo_individual),
                getString(R.string.tipo_grupal)
        };
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, opciones);
        spinnerModalidad.setAdapter(adapter);
        layoutDialogo.addView(spinnerModalidad);

        builder.setView(layoutDialogo);

        builder.setPositiveButton(R.string.guardar, (dialog, which) -> {
            String nombre = inputNombre.getText().toString().trim();
            String telefono = inputTelefono.getText().toString().trim();
            String modalidad = spinnerModalidad.getSelectedItem().toString();

            if (nombre.isEmpty()) {
                Toast.makeText(requireContext(), R.string.error_nombre_obligatorio, Toast.LENGTH_SHORT).show();
                return;
            }
            if (telefono.isEmpty()) {
                telefono = getString(R.string.sin_telefono);
            }

            //color aleatorio de la paleta
            String color = paletaColores[listaCompletaAlumnos.size() % paletaColores.length];
            alumnosViewModel.agregarAlumno(new Alumno(nombre, modalidad, telefono, color));

            renderizarListaAlumnos();
            Toast.makeText(requireContext(), R.string.alumno_agregado_correctamente, Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton(R.string.cancelar, null);
        builder.show();
    }

    /**
     * extraer 2 iniciales  del alumno.
     */
    private String obtenerIniciales(String nombre) {
        String[] partes = nombre.trim().split("\\s+");
        if (partes.length == 0 || partes[0].isEmpty()) return "AL";
        if (partes.length == 1) {
            return partes[0].substring(0, Math.min(2, partes[0].length())).toUpperCase();
        }
        return ("" + partes[0].charAt(0) + partes[1].charAt(0)).toUpperCase();
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}