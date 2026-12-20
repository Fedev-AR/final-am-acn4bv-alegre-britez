package com.example.parcial_1_am_acn4bv_alegre_britez.utils;

import com.example.parcial_1_am_acn4bv_alegre_britez.models.Clase;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class FechaClase {

    private static final String FORMATO_FECHA_HORA = "dd/MM/yyyy HH:mm";
    private static final String FORMATO_FECHA_CORTA = "d MMM";
    private static final String ZONA_HORARIA = "America/Argentina/Buenos_Aires";

    private FechaClase() {
    }

    public static TimeZone obtenerZonaHoraria() {
        return TimeZone.getTimeZone(ZONA_HORARIA);
    }

    public static Date obtenerFechaInicio(Clase clase) {

        SimpleDateFormat formato = new SimpleDateFormat(
                FORMATO_FECHA_HORA,
                Locale.forLanguageTag("es-AR")
        );

        formato.setTimeZone(obtenerZonaHoraria());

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

        Calendar calendario = Calendar.getInstance(obtenerZonaHoraria());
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

        formato.setTimeZone(obtenerZonaHoraria());

        return formato.format(fecha);
    }
}
