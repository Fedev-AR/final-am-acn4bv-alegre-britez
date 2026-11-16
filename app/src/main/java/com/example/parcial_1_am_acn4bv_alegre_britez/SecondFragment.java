package com.example.parcial_1_am_acn4bv_alegre_britez;

import android.app.DatePickerDialog;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

import android.graphics.Color;
import android.widget.LinearLayout;
import androidx.core.content.ContextCompat;

import android.view.Gravity;
import android.widget.FrameLayout;

public class SecondFragment extends Fragment {
    private Calendar fechaInicioVisible;

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_second, container, false);

        TextView tvFechaAgenda = view.findViewById(R.id.tvFechaAgenda);
        ImageButton btnCalendario = view.findViewById(R.id.btnCalendario);

        Calendar calendario = Calendar.getInstance();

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

        return view;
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
                "Dom", "Lun", "Mar", "Mié",
                "Jue", "Vie", "Sáb"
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

                numero.setTextColor(Color.WHITE);
                nombre.setTextColor(Color.WHITE);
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
                            dpToPx(hora == 20 ? 30 : 60)
                    );

            fila.setLayoutParams(paramsFila);

            TextView tvHora = new TextView(requireContext());

            tvHora.setText(String.format(
                    Locale.getDefault(), "%02d:00", hora
            ));

            tvHora.setTextSize(12);
            tvHora.setTextColor(Color.GRAY);

            LinearLayout.LayoutParams paramsHora =
                    new LinearLayout.LayoutParams(
                            dpToPx(58),
                            LinearLayout.LayoutParams.WRAP_CONTENT
                    );

            tvHora.setLayoutParams(paramsHora);
            fila.addView(tvHora);

            View linea = new View(requireContext());
            linea.setBackgroundColor(Color.LTGRAY);

            LinearLayout.LayoutParams paramsLinea =
                    new LinearLayout.LayoutParams(
                            0,
                            dpToPx(1),
                            1
                    );

            paramsLinea.topMargin = dpToPx(8);

            linea.setLayoutParams(paramsLinea);
            fila.addView(linea);

            listaHorarios.addView(fila);
        }
    }

    private int dpToPx(int dp) {
        return (int) (dp *
                getResources().getDisplayMetrics().density);
    }
}