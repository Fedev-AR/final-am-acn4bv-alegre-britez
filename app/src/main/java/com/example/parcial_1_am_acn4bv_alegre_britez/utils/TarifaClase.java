package com.example.parcial_1_am_acn4bv_alegre_britez.utils;

import android.content.Context;

import com.example.parcial_1_am_acn4bv_alegre_britez.R;

public class TarifaClase {
    
    private static final int MINUTOS_POR_HORA = 60;
    
    public static long calcularImporte(Context context, String tipoClase, int duracion) {
        if (duracion <= 0) {
            throw new IllegalArgumentException(context.getString(R.string.error_duracion_invalida));
        }
        
        long tarifaHora;

        if (context.getString(R.string.tipo_individual).equalsIgnoreCase(tipoClase)) {

            tarifaHora = context.getResources().getInteger(R.integer.tarifa_hora_individual);

        } else if (context.getString(R.string.tipo_grupal).equalsIgnoreCase(tipoClase)) {

            tarifaHora = context.getResources().getInteger(R.integer.tarifa_hora_grupal);

        } else {
            throw new IllegalArgumentException(context.getString(R.string.error_tipo_clase_invalido));
        }

        return tarifaHora * duracion / MINUTOS_POR_HORA;
    }
}
