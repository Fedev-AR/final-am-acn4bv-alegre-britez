package com.example.parcial_1_am_acn4bv_alegre_britez;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Calendar;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;


public class AgendaActivity extends AppCompatActivity {

    private TextView tvFechaActual;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_agenda);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
//         obtener elemento por id
        tvFechaActual = findViewById(R.id.tvFechaActual);
        cargarFechaEncabezado();
    }

    private void cargarFechaEncabezado() {
        Date hoy = new Date();
        SimpleDateFormat formato = new SimpleDateFormat("d 'de' MMMM", Locale.forLanguageTag("es-ES"));
        String fechaFormateada = formato.format(hoy);

        String[] partes = fechaFormateada.split(" de ");
        if (partes.length == 2) {
            String mesConMayuscula = partes[1].substring(0, 1).toUpperCase() + partes[1].substring(1);
            fechaFormateada = partes[0] + " de " + mesConMayuscula;
        }

        tvFechaActual.setText(fechaFormateada);
        cargarDiasSemana();
    }


    private void cargarDiasSemana() {
        // Array de los contenedores de cada día
        LinearLayout[] contenedoresDias = new LinearLayout[] {
                findViewById(R.id.diaLunes),
                findViewById(R.id.diaMartes),
                findViewById(R.id.diaMiercoles),
                findViewById(R.id.diaJueves),
                findViewById(R.id.diaViernes),
                findViewById(R.id.diaSabado),
                findViewById(R.id.diaDomingo)
        };

        // array de los TextViews que llevan el número de dia
        TextView[] numerosDias = new TextView[] {
                findViewById(R.id.tvNumeroLunes),
                findViewById(R.id.tvNumeroMartes),
                findViewById(R.id.tvNumeroMiercoles),
                findViewById(R.id.tvNumeroJueves),
                findViewById(R.id.tvNumeroViernes),
                findViewById(R.id.tvNumeroSabado),
                findViewById(R.id.tvNumeroDomingo)
        };

        //  Array de los TextViews con el nombre del día
        TextView[] nombresDias = new TextView[] {
                findViewById(R.id.tvNombreLunes),
                findViewById(R.id.tvNombreMartes),
                findViewById(R.id.tvNombreMiercoles),
                findViewById(R.id.tvNombreJueves),
                findViewById(R.id.tvNombreViernes),
                findViewById(R.id.tvNombreSabado),
                findViewById(R.id.tvNombreDomingo)
        };

        // Etiquetas de dias abreviadas para cada columna
        String[] etiquetasDias = new String[] { "Lun", "Mar", "Mie", "Jue", "Vie", "Sab", "Dom" };

        // Datos del día de hoy
        Calendar calHoy = Calendar.getInstance();
        int diaHoy = calHoy.get(Calendar.DAY_OF_MONTH);
        int mesHoy = calHoy.get(Calendar.MONTH);
        int anioHoy = calHoy.get(Calendar.YEAR);

        // barra horizontal inicia el Lunes de la semana actual
        Calendar calSemana = Calendar.getInstance();
        calSemana.setFirstDayOfWeek(Calendar.MONDAY);
        calSemana.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);

        // Recorre los 7 días
        for (int i = 0; i < 7; i++) {
            int numeroDia = calSemana.get(Calendar.DAY_OF_MONTH);
            int mesDia = calSemana.get(Calendar.MONTH);
            int anioDia = calSemana.get(Calendar.YEAR);

            // Asigna  el número como el nombre del día
            if (numerosDias[i] != null) {
                numerosDias[i].setText(String.valueOf(numeroDia));
            }
            if (nombresDias[i] != null) {
                nombresDias[i].setText(etiquetasDias[i]);
            }

            // verifica de dia actual
            boolean esHoy = (numeroDia == diaHoy && mesDia == mesHoy && anioDia == anioHoy);

            if (contenedoresDias[i] != null && numerosDias[i] != null && nombresDias[i] != null) {
                if (esHoy) {
                    // Día actual: Fondo de contraste y textos en blanco
                    contenedoresDias[i].setBackgroundResource(R.drawable.bg_dia_seleccionado);
                    numerosDias[i].setTextColor(Color.WHITE);
                    nombresDias[i].setTextColor(Color.WHITE);
                } else {
                    // Otros días: Fondo transparente y colores del tema
                    contenedoresDias[i].setBackground(null);
                    numerosDias[i].setTextColor(ContextCompat.getColor(this, R.color.primary_text));
                    nombresDias[i].setTextColor(ContextCompat.getColor(this, R.color.secondary_text));
                }
            }

            // Avanza al día siguiente
            calSemana.add(Calendar.DAY_OF_MONTH, 1);
        }
    }

}


