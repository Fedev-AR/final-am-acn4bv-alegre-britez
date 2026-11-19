package com.example.parcial_1_am_acn4bv_alegre_britez;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.List;
import androidx.lifecycle.ViewModelProvider;

public class ThirdFragment extends Fragment {
    private LinearLayout contenedorListaAlumnos;
    private TextView chipTodos, chipIndividuales, chipGrupales;
    private EditText etBuscarAlumno;

    private List<Alumno> listaCompletaAlumnos;
    private AlumnosViewModel alumnosViewModel;
    private String filtroModalidadActual = "Todos";
    private String textoBusquedaActual = "";

    // colores  para las iniciales
    private final String[] paletaColores = {"#4DD0E1", "#FFD54F", "#FF8A80", "#81D4FA", "#7986CB", "#81C784"};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_third, container, false);

        alumnosViewModel = new ViewModelProvider(requireActivity()).get(AlumnosViewModel.class);
        listaCompletaAlumnos = alumnosViewModel.getAlumnos();

        // llamado de componentes
        contenedorListaAlumnos = view.findViewById(R.id.contenedorListaAlumnos);
        chipTodos = view.findViewById(R.id.chipTodos);
        chipIndividuales = view.findViewById(R.id.chipIndividuales);
        chipGrupales = view.findViewById(R.id.chipGrupales);
        etBuscarAlumno = view.findViewById(R.id.etBuscarAlumno);
        ImageButton btnAgregarAlumno = view.findViewById(R.id.btnAgregarAlumno);

        // lista de alumnos
        if (listaCompletaAlumnos.isEmpty()) {
            cargarAlumnosIniciales();
        }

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
                    () -> renderizarListaAlumnos()
            );
            dialog.mostrar();
        });

        // filtro aplicado por defecto
        aplicarFiltroModalidad("Todos");

        return view;
    }

    /**
     * Cargado de alumnos de ejemplo acorde al mockup.
     */
    private void cargarAlumnosIniciales() {
        listaCompletaAlumnos.add(new Alumno("Tomás Roldán", "Individual", "11 2345-6789", "#4DD0E1"));
        listaCompletaAlumnos.add(new Alumno("Sofía Pérez", "Individual", "11 3456-7890", "#FFD54F"));
        listaCompletaAlumnos.add(new Alumno("Mateo Gómez", "Individual", "11 4567-8901", "#FF8A80"));
        listaCompletaAlumnos.add(new Alumno("Lucía Vázquez", "Grupal", "11 5678-9012", "#81D4FA"));
        listaCompletaAlumnos.add(new Alumno("Francisco Costa", "Grupal", "11 6789-0123", "#7986CB"));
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
        fondo.setCornerRadius(dpToPx(20));

        if (activo) {
            fondo.setColor(Color.parseColor("#1E8E5A"));
            chip.setTextColor(Color.WHITE);
            chip.setTypeface(null, Typeface.BOLD);
        } else {
            fondo.setColor(Color.parseColor("#F3F4F6")); //
            chip.setTextColor(Color.parseColor("#4B5563"));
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
        fila.setPadding(dpToPx(20), dpToPx(14), dpToPx(20), dpToPx(14));

       //avatar
        TextView avatar = new TextView(requireContext());
        avatar.setText(obtenerIniciales(alumno.getNombre()));
        avatar.setTextColor(Color.WHITE);
        avatar.setTextSize(15);
        avatar.setTypeface(null, Typeface.BOLD);
        avatar.setGravity(Gravity.CENTER);

        GradientDrawable circulo = new GradientDrawable();
        circulo.setShape(GradientDrawable.OVAL);
        circulo.setColor(Color.parseColor(alumno.getColorAvatar()));
        avatar.setBackground(circulo);

        LinearLayout.LayoutParams avatarParams = new LinearLayout.LayoutParams(dpToPx(46), dpToPx(46));
        avatarParams.setMarginEnd(dpToPx(14));
        avatar.setLayoutParams(avatarParams);

        // datos de tarjeta almno
        LinearLayout columnaDatos = new LinearLayout(requireContext());
        columnaDatos.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams datosParams = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        columnaDatos.setLayoutParams(datosParams);

        TextView tvNombre = new TextView(requireContext());
        tvNombre.setText(alumno.getNombre());
        tvNombre.setTextColor(Color.parseColor("#111827"));
        tvNombre.setTextSize(15);
        tvNombre.setTypeface(null, Typeface.BOLD);

        TextView tvModalidad = new TextView(requireContext());
        tvModalidad.setText(alumno.getModalidad());
        tvModalidad.setTextColor(Color.parseColor("#374151"));
        tvModalidad.setTextSize(13);

        TextView tvTelefono = new TextView(requireContext());
        tvTelefono.setText(alumno.getTelefono());
        tvTelefono.setTextColor(Color.parseColor("#6B7280"));
        tvTelefono.setTextSize(12);

        columnaDatos.addView(tvNombre);
        columnaDatos.addView(tvModalidad);
        columnaDatos.addView(tvTelefono);

        // 3. Flecha indicadora derecha
        TextView tvFlecha = new TextView(requireContext());
        tvFlecha.setText("›");
        tvFlecha.setTextColor(Color.parseColor("#9CA3AF"));
        tvFlecha.setTextSize(22);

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
                dpToPx(1)
        );
        params.setMarginStart(dpToPx(80));
        params.setMarginEnd(dpToPx(20));
        linea.setLayoutParams(params);
        linea.setBackgroundColor(Color.parseColor("#F3F4F6"));
        return linea;
    }

    /**
     * modal/form para dar de alta un nuevo alumno
     *
     */
    private void mostrarDialogoNuevoAlumno() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Nuevo Alumno");

        LinearLayout layoutDialogo = new LinearLayout(requireContext());
        layoutDialogo.setOrientation(LinearLayout.VERTICAL);
        layoutDialogo.setPadding(dpToPx(24), dpToPx(16), dpToPx(24), dpToPx(8));

        final EditText inputNombre = new EditText(requireContext());
        inputNombre.setHint("Nombre y apellido (ej. Juan Pérez)");
        layoutDialogo.addView(inputNombre);

        final EditText inputTelefono = new EditText(requireContext());
        inputTelefono.setHint("Teléfono (ej. 11 4455-6677)");
        layoutDialogo.addView(inputTelefono);

        final Spinner spinnerModalidad = new Spinner(requireContext());
        String[] opciones = {"Individual", "Grupal"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, opciones);
        spinnerModalidad.setAdapter(adapter);
        layoutDialogo.addView(spinnerModalidad);

        builder.setView(layoutDialogo);

        builder.setPositiveButton("Guardar", (dialog, which) -> {
            String nombre = inputNombre.getText().toString().trim();
            String telefono = inputTelefono.getText().toString().trim();
            String modalidad = spinnerModalidad.getSelectedItem().toString();

            if (nombre.isEmpty()) {
                Toast.makeText(requireContext(), "El nombre es obligatorio", Toast.LENGTH_SHORT).show();
                return;
            }
            if (telefono.isEmpty()) {
                telefono = "Sin teléfono";
            }

            //color aleatorio de la paleta
            String color = paletaColores[listaCompletaAlumnos.size() % paletaColores.length];
            alumnosViewModel.agregarAlumno(new Alumno(nombre, modalidad, telefono, color));

            renderizarListaAlumnos();
            Toast.makeText(requireContext(), "Alumno agregado correctamente", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Cancelar", null);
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