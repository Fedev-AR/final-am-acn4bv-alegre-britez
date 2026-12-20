package com.example.parcial_1_am_acn4bv_alegre_britez.utils;

import java.text.NumberFormat;
import java.util.Locale;

public final class FormatoMoneda {

    private static final Locale LOCALE_ARGENTINA =
            Locale.forLanguageTag("es-AR");

    private FormatoMoneda() {
    }

    public static String formatear(long importe) {

        NumberFormat formato = NumberFormat.getCurrencyInstance(LOCALE_ARGENTINA);

        formato.setMinimumFractionDigits(0);
        formato.setMaximumFractionDigits(0);

        return formato.format(importe);
    }

    public static String formatearSinSimbolo(long importe) {

        NumberFormat formato = NumberFormat.getNumberInstance(LOCALE_ARGENTINA);

        formato.setMinimumFractionDigits(0);
        formato.setMaximumFractionDigits(0);

        return formato.format(importe);
    }
}