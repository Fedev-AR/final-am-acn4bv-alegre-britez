package com.example.parcial_1_am_acn4bv_alegre_britez.utils;

import com.example.parcial_1_am_acn4bv_alegre_britez.models.Clase;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class FechaClase {

    private static final String FORMATO_FECHA_HORA = "dd/MM/yyyy HH:mm";
    private static final String FORMATO_FECHA_CORTA = "d MMM";

    private FechaClase() {
    }

    public static Date obtenerFechaInicio(Clase clase) {

        SimpleDateFormat formato = new SimpleDateFormat(
                FORMATO_FECHA_HORA,
                Locale.forLanguageTag("es-AR")
        );

        formato.setLenient(false);

        try {
            return formato.parse(clase.getFecha() + " " + clase.getHora());
        } catch (ParseException e) {
            return null;
        }
    }

    public static Date obtenerFechaFin(Clase clase) {

        Date fechaInicio = obtenerFechaInicio(clase);

        if (fechaInicio == null || clase.getDuracion() <= 0) {
            return null;
        }

        Calendar calendario = Calendar.getInstance();
        calendario.setTime(fechaInicio);
        calendario.add(Calendar.MINUTE, clase.getDuracion());

        return calendario.getTime();
    }

    public static boolean estaFinalizada(Clase clase) {

        Date fechaFin = obtenerFechaFin(clase);

        return fechaFin != null
                && fechaFin.getTime() <= System.currentTimeMillis();
    }

    public static String formatearFechaCorta(Clase clase) {

        Date fecha = obtenerFechaInicio(clase);

        if (fecha == null) {
            return clase.getFecha();
        }

        SimpleDateFormat formato = new SimpleDateFormat(
                FORMATO_FECHA_CORTA,
                Locale.forLanguageTag("es-AR")
        );

        return formato.format(fecha);
    }
}
