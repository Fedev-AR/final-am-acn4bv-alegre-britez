package com.example.parcial_1_am_acn4bv_alegre_britez.fragments;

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
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.parcial_1_am_acn4bv_alegre_britez.R;
import com.example.parcial_1_am_acn4bv_alegre_britez.activities.DetalleAlumnoActivity;
import com.example.parcial_1_am_acn4bv_alegre_britez.dialogs.NuevoAlumnoDialog;
import com.example.parcial_1_am_acn4bv_alegre_britez.firebase.FirestoreManager;
import com.example.parcial_1_am_acn4bv_alegre_britez.models.Alumno;
import com.example.parcial_1_am_acn4bv_alegre_britez.viewmodels.AlumnosViewModel;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class ThirdFragment extends Fragment {
    private static final String FILTRO_TODOS = "Todos";
    private static final String FILTRO_INDIVIDUAL = "Individual";
    private static final String FILTRO_GRUPAL = "Grupal";

    private LinearLayout contenedorListaAlumnos;
    private TextView chipTodos, chipIndividuales, chipGrupales;
    private EditText etBuscarAlumno;
    private List<Alumno> listaCompletaAlumnos = new ArrayList<>();
    private AlumnosViewModel alumnosViewModel;
    private FirestoreManager firestoreManager;
    private String filtroModalidadActual = FILTRO_TODOS;
    private String textoBusquedaActual = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_third, container, false);

        alumnosViewModel = new ViewModelProvider(requireActivity())
                .get(AlumnosViewModel.class);
        firestoreManager = new FirestoreManager();

        List<Alumno> valorActual = alumnosViewModel.getAlumnos().getValue();
        if (valorActual != null) {
            listaCompletaAlumnos = valorActual;
        }

        inicializarComponentes(view);
        configurarEventos(view);

        aplicarFiltroModalidad(FILTRO_TODOS);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view,
                              @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        alumnosViewModel.getAlumnos().observe(getViewLifecycleOwner(), lista -> {
            listaCompletaAlumnos = lista != null ? lista : new ArrayList<>();
            renderizarListaAlumnos();
        });

        cargarAlumnosDesdeFirestore();
    }

    private void cargarAlumnosDesdeFirestore() {
        if (!isAdded()) return;

        firestoreManager.obtenerAlumnosDelUsuarioActual(
                requireContext(),
                new FirestoreManager.OnAlumnosCargadosListener() {
                    @Override
                    public void onSuccess(List<Alumno> alumnos) {
                        if (!isAdded()) return;
                        listaCompletaAlumnos = alumnos != null ? alumnos : new ArrayList<>();
                        renderizarListaAlumnos();
                    }

                    @Override
                    public void onFailure(Exception e) {
                        if (!isAdded()) return;
                        renderizarListaAlumnos();
                    }
                }
        );
    }

    private void inicializarComponentes(View view) {
        contenedorListaAlumnos = view.findViewById(R.id.contenedorListaAlumnos);
        chipTodos = view.findViewById(R.id.chipTodos);
        chipIndividuales = view.findViewById(R.id.chipIndividuales);
        chipGrupales = view.findViewById(R.id.chipGrupales);
        etBuscarAlumno = view.findViewById(R.id.etBuscarAlumno);
    }

    private void configurarEventos(View view) {
        ImageButton btnAgregarAlumno = view.findViewById(R.id.btnAgregarAlumno);

        chipTodos.setOnClickListener(v -> aplicarFiltroModalidad(FILTRO_TODOS));
        chipIndividuales.setOnClickListener(v -> aplicarFiltroModalidad(FILTRO_INDIVIDUAL));
        chipGrupales.setOnClickListener(v -> aplicarFiltroModalidad(FILTRO_GRUPAL));

        etBuscarAlumno.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                textoBusquedaActual = s.toString().trim().toLowerCase(Locale.forLanguageTag("es-AR"));
                renderizarListaAlumnos();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnAgregarAlumno.setOnClickListener(v -> {
            NuevoAlumnoDialog dialog = new NuevoAlumnoDialog(
                    requireActivity(),
                    this::cargarAlumnosDesdeFirestore
            );
            dialog.mostrar();
        });
    }

    private void aplicarFiltroModalidad(String modalidad) {
        filtroModalidadActual = modalidad;

        actualizarEstiloChip(chipTodos, modalidad.equals(FILTRO_TODOS));
        actualizarEstiloChip(chipIndividuales, modalidad.equals(FILTRO_INDIVIDUAL));
        actualizarEstiloChip(chipGrupales, modalidad.equals(FILTRO_GRUPAL));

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

    private void renderizarListaAlumnos() {
        if (contenedorListaAlumnos == null || listaCompletaAlumnos == null) return;

        contenedorListaAlumnos.removeAllViews();

        List<Alumno> alumnosFiltrados = new ArrayList<>();
        for (Alumno alumno : listaCompletaAlumnos) {
            if (alumno != null && coincideConFiltros(alumno)) {
                alumnosFiltrados.add(alumno);
            }
        }

        ordenarAlumnosPorPrimerNombre(alumnosFiltrados);

        for (Alumno alumno : alumnosFiltrados) {
            contenedorListaAlumnos.addView(crearFilaAlumno(alumno));
            contenedorListaAlumnos.addView(crearSeparador());
        }
    }

    private void ordenarAlumnosPorPrimerNombre(List<Alumno> alumnos) {
        Collator collator = Collator.getInstance(Locale.forLanguageTag("es-AR"));
        collator.setStrength(Collator.PRIMARY);

        Collections.sort(alumnos, (a, b) -> {
            String nombreA = a.getNombre() != null ? a.getNombre().trim() : "";
            String nombreB = b.getNombre() != null ? b.getNombre().trim() : "";

            String primerNombreA = nombreA.isEmpty() ? "" : nombreA.split("\\s+")[0];
            String primerNombreB = nombreB.isEmpty() ? "" : nombreB.split("\\s+")[0];

            int cmp = collator.compare(primerNombreA, primerNombreB);
            return (cmp != 0) ? cmp : collator.compare(nombreA, nombreB);
        });
    }

    private boolean coincideConFiltros(Alumno alumno) {
        boolean coincideModalidad =
                filtroModalidadActual.equals(FILTRO_TODOS)
                        || (alumno.getModalidad() != null
                        && alumno.getModalidad().equalsIgnoreCase(filtroModalidadActual));

        boolean coincideBusqueda =
                textoBusquedaActual.isEmpty()
                        || (alumno.getNombre() != null
                        && alumno.getNombre().toLowerCase(Locale.forLanguageTag("es-AR"))
                        .contains(textoBusquedaActual));

        return coincideModalidad && coincideBusqueda;
    }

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

        fila.addView(crearAvatarAlumno(alumno));
        fila.addView(crearColumnaDatos(alumno));
        fila.addView(crearFlechaDetalle());

        fila.setOnClickListener(v -> abrirDetalleAlumno(alumno));

        return fila;
    }

    private TextView crearAvatarAlumno(Alumno alumno) {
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
        String colorHex = alumno.getColorAvatar();
        try {
            circulo.setColor(Color.parseColor(colorHex));
        } catch (Exception e) {
            circulo.setColor(ContextCompat.getColor(requireContext(), R.color.fondo_chip_activo));
        }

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

        return avatar;
    }

    private LinearLayout crearColumnaDatos(Alumno alumno) {
        LinearLayout columnaDatos = new LinearLayout(requireContext());
        columnaDatos.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams datosParams =
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1.0f
                );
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

        return columnaDatos;
    }

    private TextView crearFlechaDetalle() {
        TextView tvFlecha = new TextView(requireContext());
        tvFlecha.setText(R.string.flecha_detalle_alumno);
        tvFlecha.setTextColor(ContextCompat.getColor(requireContext(), R.color.texto_atenuado));
        tvFlecha.setTextSize(
                TypedValue.COMPLEX_UNIT_PX,
                getResources().getDimension(R.dimen.texto_flecha_detalle)
        );
        return tvFlecha;
    }

    private void abrirDetalleAlumno(Alumno alumno) {
        Intent intent = new Intent(
                requireContext(),
                DetalleAlumnoActivity.class
        );
        intent.putExtra("nombre", alumno.getNombre());
        intent.putExtra("telefono", alumno.getTelefono());
        intent.putExtra("modalidad", alumno.getModalidad());
        intent.putExtra("descripcion", alumno.getDescripcion());
        startActivity(intent);
    }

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

    private String obtenerIniciales(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) return "AL";
        String[] partes = nombre.trim().split("\\s+");
        if (partes.length == 1) {
            return partes[0].substring(0, Math.min(2, partes[0].length())).toUpperCase();
        }
        return ("" + partes[0].charAt(0) + partes[1].charAt(0)).toUpperCase();
    }
}