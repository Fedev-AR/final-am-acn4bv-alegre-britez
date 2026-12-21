package com.example.parcial_1_am_acn4bv_alegre_britez.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.parcial_1_am_acn4bv_alegre_britez.R;
import com.example.parcial_1_am_acn4bv_alegre_britez.activities.LoginActivity;
import com.example.parcial_1_am_acn4bv_alegre_britez.dialogs.NuevaClaseBottomSheet;
import com.example.parcial_1_am_acn4bv_alegre_britez.dialogs.NuevoAlumnoDialog;
import com.example.parcial_1_am_acn4bv_alegre_britez.firebase.FirestoreManager;
import com.example.parcial_1_am_acn4bv_alegre_britez.models.Clase;
import com.example.parcial_1_am_acn4bv_alegre_britez.utils.FechaClase;
import com.example.parcial_1_am_acn4bv_alegre_britez.utils.FormatoMoneda;
import com.example.parcial_1_am_acn4bv_alegre_britez.viewmodels.ClasesViewModel;
import com.google.firebase.auth.FirebaseAuth;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TimeZone;

public class FirstFragment extends Fragment {

    private static final String ZONA_HORARIA = "America/Argentina/Buenos_Aires";

    private ClasesViewModel clasesViewModel;
    private FirestoreManager firestoreManager;
    private boolean firestoreCargado = false;
    private ArrayList<Clase> clasesDesdeFirestore = new ArrayList<>();

    private final Handler handlerCambioDia = new Handler(Looper.getMainLooper());

    private final Runnable actualizarCambioDia = new Runnable() {
        @Override
        public void run() {
            View view = getView();

            if (view != null && isResumed()) {
                configurarEncabezado(view);
                actualizarInicio(view);
                programarCambioDia();
            }
        }
    };

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_first, container, false);

        clasesViewModel = new ViewModelProvider(requireActivity()).get(ClasesViewModel.class);
        firestoreManager = new FirestoreManager();

        configurarEncabezado(view);
        configurarEventos(view);

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        clasesViewModel.getClases().observe(getViewLifecycleOwner(), clases -> {
            if (clases != null) {
                clasesDesdeFirestore = new ArrayList<>(clases);
            }
            configurarEncabezado(view);
            actualizarInicio(view);
        });
    }

    @Override
    public void onResume() {
        super.onResume();

        if (getView() != null) {
            configurarEncabezado(getView());
            actualizarInicio(getView());
            cargarClasesDesdeFirestore(getView());
            programarCambioDia();
        }
    }

    @Override
    public void onPause() {
        super.onPause();

        handlerCambioDia.removeCallbacks(actualizarCambioDia);
    }

    private void cargarClasesDesdeFirestore(View view) {
        if (!isAdded()) return;

        firestoreManager.obtenerClasesDelUsuarioActual(
                requireContext(),
                new FirestoreManager.OnClasesCargadasListener() {
                    @Override
                    public void onSuccess(List<Clase> clases) {
                        if (!isAdded()) return;
                        firestoreCargado = true;
                        clasesDesdeFirestore = clases != null
                                ? new ArrayList<>(clases)
                                : new ArrayList<>();
                        clasesViewModel.cargarClases(clasesDesdeFirestore);

                        if (getView() != null) {
                            actualizarInicio(getView());
                        } else if (view != null) {
                            actualizarInicio(view);
                        }
                    }

                    @Override
                    public void onFailure(Exception e) {
                        if (!isAdded()) return;
                        if (getView() != null) {
                            actualizarInicio(getView());
                        }
                    }
                }
        );
    }

    private SimpleDateFormat crearFormatoFechaHora() {
        SimpleDateFormat formato = new SimpleDateFormat(
                "dd/MM/yyyy HH:mm", Locale.forLanguageTag("es-AR")
        );
        formato.setTimeZone(obtenerZonaHorariaSegura());
        formato.setLenient(false);
        return formato;
    }

    private TimeZone obtenerZonaHorariaSegura() {
        TimeZone zona = FechaClase.obtenerZonaHoraria();
        return zona != null ? zona : TimeZone.getTimeZone(ZONA_HORARIA);
    }

    private String obtenerFechaHoy() {
        SimpleDateFormat formato = new SimpleDateFormat(
                "dd/MM/yyyy", new Locale("es", "AR")
        );
        formato.setTimeZone(obtenerZonaHorariaSegura());
        return formato.format(new Date());
    }

    private void programarCambioDia() {

        handlerCambioDia.removeCallbacks(actualizarCambioDia);

        Calendar ahora = Calendar.getInstance(obtenerZonaHorariaSegura());

        Calendar medianoche = (Calendar) ahora.clone();

        medianoche.add(Calendar.DAY_OF_MONTH, 1);
        medianoche.set(Calendar.HOUR_OF_DAY, 0);
        medianoche.set(Calendar.MINUTE, 0);
        medianoche.set(Calendar.SECOND, 0);
        medianoche.set(Calendar.MILLISECOND, 0);

        long tiempoRestante =
                medianoche.getTimeInMillis() - ahora.getTimeInMillis();

        handlerCambioDia.postDelayed(actualizarCambioDia, tiempoRestante);
    }

    private void actualizarInicio(View view) {
        TextView tvCantidadAlumnos = view.findViewById(R.id.tvCantidadAlumnos);
        tvCantidadAlumnos.setText(String.valueOf(contarAlumnosHoy()));

        TextView tvCantidadClasesHoy = view.findViewById(R.id.tvCantidadClasesHoy);
        tvCantidadClasesHoy.setText(String.valueOf(contarClasesHoy()));

        TextView tvCantidadClasesPendientes = view.findViewById(R.id.tvCantidadClasesPendientes);
        tvCantidadClasesPendientes.setText(String.valueOf(contarClasesPendientes()));

        TextView tvIngresosHoy = view.findViewById(R.id.tvIngresosHoy);
        tvIngresosHoy.setText(
                FormatoMoneda.formatearSinSimbolo(calcularIngresosHoy())
        );

        mostrarProximaClase(view);
    }

    private void configurarEncabezado(View view) {
        TextView tvSaludo = view.findViewById(R.id.tvSaludo);
        TextView tvFechaResumen = view.findViewById(R.id.tvFechaResumen);

        tvSaludo.setText(R.string.bienvenida);

        Calendar calendario = Calendar.getInstance(obtenerZonaHorariaSegura());
        SimpleDateFormat formatoFecha = new SimpleDateFormat(
                "EEEE d 'de' MMMM", Locale.forLanguageTag("es-AR")
        );
        formatoFecha.setTimeZone(obtenerZonaHorariaSegura());
        tvFechaResumen.setText(formatoFecha.format(calendario.getTime()));
    }

    private void configurarEventos(View view) {

        View accesoNuevaClase = view.findViewById(R.id.accesoNuevaClase);
        accesoNuevaClase.setOnClickListener(v -> {
            NuevaClaseBottomSheet modal = new NuevaClaseBottomSheet();
            modal.show(getParentFragmentManager(), "NuevaClaseBottomSheet");
        });

        View accesoAgregarAlumno = view.findViewById(R.id.accesoAgregarAlumno);
        accesoAgregarAlumno.setOnClickListener(v -> {
            NuevoAlumnoDialog dialog = new NuevoAlumnoDialog(
                    requireActivity(),
                    null
            );
            dialog.mostrar();
        });

        View btnCerrarSesion = view.findViewById(R.id.btnCerrarSesion);
        if (btnCerrarSesion != null) {
            btnCerrarSesion.setOnClickListener(v -> cerrarSesion());
        }
    }

    private ArrayList<Clase> obtenerClases() {
        if (firestoreCargado) {
            return clasesDesdeFirestore;
        }
        ArrayList<Clase> listaViewModel = clasesViewModel.getClases().getValue();
        return listaViewModel != null ? listaViewModel : new ArrayList<>();
    }

    private int contarClasesHoy() {
        String fechaHoy = obtenerFechaHoy();
        int cantidad = 0;

        for (Clase clase : obtenerClases()) {
            if (fechaHoy.equals(clase.getFecha())) {
                cantidad++;
            }
        }
        return cantidad;
    }

    private long calcularIngresosHoy() {
        long total = 0;
        String fechaHoy = obtenerFechaHoy();

        SimpleDateFormat formato = new SimpleDateFormat(
                "dd/MM/yyyy", Locale.forLanguageTag("es-AR")
        );
        formato.setTimeZone(obtenerZonaHorariaSegura());

        for (Clase clase : obtenerClases()) {
            if (!clase.isCobrado()
                    || clase.getImporte() == null
                    || clase.getFechaCobro() == null) {
                continue;
            }

            String fechaCobro = formato.format(new Date(clase.getFechaCobro()));
            if (fechaHoy.equals(fechaCobro)) {
                total += clase.getImporte();
            }
        }

        return total;
    }

    private int contarAlumnosHoy() {
        String fechaHoy = obtenerFechaHoy();
        Set<String> alumnosHoy = new HashSet<>();

        for (Clase clase : obtenerClases()) {
            if (fechaHoy.equals(clase.getFecha()) && clase.getAlumno() != null) {
                alumnosHoy.add(clase.getAlumno().trim().toLowerCase(Locale.ROOT));
            }
        }
        return alumnosHoy.size();
    }

    private int contarClasesPendientes() {
        String fechaHoy = obtenerFechaHoy();

        SimpleDateFormat formatoHora = new SimpleDateFormat(
                "HH:mm", Locale.forLanguageTag("es-AR")
        );
        formatoHora.setTimeZone(obtenerZonaHorariaSegura());
        formatoHora.setLenient(false);
        String horaActual = formatoHora.format(new Date());

        int pendientesHoy = 0;
        for (Clase clase : obtenerClases()) {
            if (!fechaHoy.equals(clase.getFecha()) || clase.getHora() == null) {
                continue;
            }

            try {
                Date horaClase = formatoHora.parse(clase.getHora().trim());
                Date ahora = formatoHora.parse(horaActual);
                if (horaClase != null && ahora != null && horaClase.after(ahora)) {
                    pendientesHoy++;
                }
            } catch (ParseException e) {
                Log.e("FirstFragment", "Hora inválida al contar pendientes de hoy", e);
            }
        }
        return pendientesHoy;
    }

    private Clase obtenerProximaClase() {
        Clase proximaClase = null;
        Date fechaProxima = null;

        SimpleDateFormat formato = new SimpleDateFormat(
                "dd/MM/yyyy HH:mm", Locale.getDefault()
        );
        formato.setTimeZone(obtenerZonaHorariaSegura());
        formato.setLenient(false);

        Date ahora = new Date();

        for (Clase clase : obtenerClases()) {
            if (clase.getFecha() == null || clase.getHora() == null) continue;
            try {
                Date fechaClase = formato.parse(
                        clase.getFecha() + " " + clase.getHora()
                );

                if (fechaClase != null && fechaClase.after(ahora)) {
                    if (fechaProxima == null || fechaClase.before(fechaProxima)) {
                        fechaProxima = fechaClase;
                        proximaClase = clase;
                    }
                }
            } catch (ParseException e) {
                Log.e("FirstFragment", "Fecha de clase inválida", e);
            }
        }
        return proximaClase;
    }

    private void mostrarProximaClase(View view) {
        Clase proximaClase = obtenerProximaClase();

        TextView tvNombre = view.findViewById(R.id.tvNombreProximaClase);
        TextView tvTipo = view.findViewById(R.id.tipoProximaClase);
        TextView tvHorario = view.findViewById(R.id.tvHorarioProximaClase);
        TextView tvCancha = view.findViewById(R.id.tvCanchaProximaClase);
        TextView tvIniciales = view.findViewById(R.id.tvInicialesAlumno);

        actualizarVisibilidadProximaClase(view, proximaClase != null);

        if (proximaClase != null) {
            tvIniciales.setVisibility(View.VISIBLE);
            tvNombre.setText(proximaClase.getAlumno());
            tvTipo.setText(
                    getString(
                            R.string.formato_tipo_clase,
                            proximaClase.getTipoClase().toLowerCase(Locale.getDefault())
                    )
            );
            tvCancha.setText(proximaClase.getCancha());
            tvIniciales.setText(obtenerIniciales(proximaClase.getAlumno()));

            String horaInicio = proximaClase.getHora();
            try {
                String horaFin = calcularHoraFin(horaInicio, proximaClase.getDuracion());
                String rango = getString(R.string.formato_rango_horario, horaInicio, horaFin);
                String hoy = obtenerFechaHoy();

                if (proximaClase.getFecha() != null && !proximaClase.getFecha().equals(hoy)) {
                    String fechaCorta = formatearFechaCorta(proximaClase.getFecha());
                    tvHorario.setText(fechaCorta + " · " + rango);
                } else {
                    tvHorario.setText(rango);
                }
            } catch (ParseException e) {
                Log.e("FirstFragment", "Error al calcular horario", e);
                tvHorario.setText(horaInicio);
            }
        } else {
            tvNombre.setText(R.string.sin_proximas_clases);
            tvTipo.setText("");
            tvHorario.setText("");
            tvCancha.setText("");
            tvIniciales.setText("");
            tvIniciales.setVisibility(View.GONE);
        }
    }

    private String formatearFechaCorta(String fechaDdMmYyyy) {
        try {
            SimpleDateFormat entrada = new SimpleDateFormat(
                    "dd/MM/yyyy", Locale.forLanguageTag("es-AR")
            );
            entrada.setTimeZone(obtenerZonaHorariaSegura());
            Date fecha = entrada.parse(fechaDdMmYyyy);
            if (fecha == null) return fechaDdMmYyyy;

            SimpleDateFormat salida = new SimpleDateFormat(
                    "EEE dd/MM", Locale.forLanguageTag("es-AR")
            );
            salida.setTimeZone(obtenerZonaHorariaSegura());
            return salida.format(fecha);
        } catch (ParseException e) {
            return fechaDdMmYyyy;
        }
    }

    private String obtenerIniciales(String nombre) {
        if (nombre == null) return "";
        String[] partesNombre = nombre.trim().split("\\s+");
        String iniciales = "";

        if (partesNombre.length > 0 && !partesNombre[0].isEmpty()) {
            iniciales += partesNombre[0].substring(0, 1);
        }
        if (partesNombre.length > 1) {
            iniciales += partesNombre[partesNombre.length - 1].substring(0, 1);
        }
        return iniciales.toUpperCase(Locale.getDefault());
    }

    private String calcularHoraFin(String horaInicio, int duracion)
            throws ParseException {
        SimpleDateFormat formatoHora = new SimpleDateFormat(
                "HH:mm", Locale.getDefault()
        );
        formatoHora.setTimeZone(obtenerZonaHorariaSegura());

        Date inicio = formatoHora.parse(horaInicio);
        if (inicio == null) {
            throw new ParseException("Hora de inicio inválida", 0);
        }

        Calendar calendario = Calendar.getInstance(obtenerZonaHorariaSegura());
        calendario.setTime(inicio);
        calendario.add(Calendar.MINUTE, duracion);

        return formatoHora.format(calendario.getTime());
    }

    private void actualizarVisibilidadProximaClase(View view, boolean hayClase) {
        int visibilidad = hayClase ? View.VISIBLE : View.GONE;

        view.findViewById(R.id.tvInicialesAlumno).setVisibility(visibilidad);
        view.findViewById(R.id.ivIconoHorario).setVisibility(visibilidad);
        view.findViewById(R.id.ivIconoMarcador).setVisibility(visibilidad);

    }

    private void cerrarSesion() {
        FirebaseAuth.getInstance().signOut();

        Toast.makeText(requireContext(), "Sesión cerrada", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(requireContext(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }
}