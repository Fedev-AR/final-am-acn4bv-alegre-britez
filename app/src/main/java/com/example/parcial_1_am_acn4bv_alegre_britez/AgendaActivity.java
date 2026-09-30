package com.example.parcial_1_am_acn4bv_alegre_britez;

import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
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
    }

















}


