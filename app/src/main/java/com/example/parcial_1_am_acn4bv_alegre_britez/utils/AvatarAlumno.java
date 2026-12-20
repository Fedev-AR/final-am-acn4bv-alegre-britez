package com.example.parcial_1_am_acn4bv_alegre_britez.utils;

import android.content.Context;
import android.graphics.Color;

import androidx.core.content.ContextCompat;

import com.example.parcial_1_am_acn4bv_alegre_britez.R;

import java.util.Locale;

public final class AvatarAlumno {

    private AvatarAlumno() {
    }

    public static String obtenerIniciales(Context context, String nombre) {

        if (nombre == null || nombre.trim().isEmpty()) {
            return context.getString(R.string.iniciales_alumno_predeterminadas);
        }

        String[] partes = nombre.trim().split("\\s+");

        if (partes.length == 1) {
            return partes[0]
                    .substring(0, Math.min(2, partes[0].length()))
                    .toUpperCase(Locale.ROOT);
        }

        return ("" + partes[0].charAt(0) + partes[1].charAt(0))
                .toUpperCase(Locale.ROOT);
    }

    public static int obtenerColor(Context context, String colorHex) {

        if (colorHex != null) {
            try {
                return Color.parseColor(colorHex);
            } catch (IllegalArgumentException e) {

            }
        }

        return ContextCompat.getColor(
                context,
                R.color.fondo_chip_activo
        );
    }
}