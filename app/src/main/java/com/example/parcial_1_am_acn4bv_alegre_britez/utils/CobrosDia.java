package com.example.parcial_1_am_acn4bv_alegre_britez.utils;

import com.example.parcial_1_am_acn4bv_alegre_britez.models.Clase;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class CobrosDia {

    private CobrosDia() {
    }

    public static ArrayList<Clase> obtenerCobrosHoy(List<Clase> clases) {

        ArrayList<Clase> cobrosHoy = new ArrayList<>();

        if (clases == null) return cobrosHoy;

        SimpleDateFormat formato = new SimpleDateFormat(
                "dd/MM/yyyy",
                Locale.forLanguageTag("es-AR")
        );

        formato.setTimeZone(FechaClase.obtenerZonaHoraria());

        String fechaHoy = formato.format(new Date());

        for (Clase clase : clases) {

            if (!clase.isCobrado()
                    || clase.getImporte() == null
                    || clase.getFechaCobro() == null) {

                continue;
            }

            String fechaCobro = formato.format(
                    new Date(clase.getFechaCobro())
            );

            if (fechaHoy.equals(fechaCobro)) {
                cobrosHoy.add(clase);
            }
        }

        return cobrosHoy;
    }

    public static long calcularTotal(List<Clase> cobros) {

        long total = 0;

        if (cobros == null) return total;

        for (Clase clase : cobros) {
            if (clase.getImporte() != null) {
                total += clase.getImporte();
            }
        }

        return total;
    }
}
