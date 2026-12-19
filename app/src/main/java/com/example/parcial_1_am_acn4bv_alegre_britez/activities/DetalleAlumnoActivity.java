package com.example.parcial_1_am_acn4bv_alegre_britez.activities;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.example.parcial_1_am_acn4bv_alegre_britez.R;

public class DetalleAlumnoActivity extends AppCompatActivity {

    private TextView tvNombre;
    private TextView tvTelefono;
    private TextView tvModalidad;
    private TextView tvContenidoApi;
    private ImageView imgAlumno;
    private ImageButton btnVolver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detalle_alumno);

        inicializarComponentes();
        configurarEventos();
        cargarDatosAlumno();
        cargarImagenAlumno();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void inicializarComponentes() {
        tvNombre = findViewById(R.id.tvDetalleNombre);
        tvTelefono = findViewById(R.id.tvDetalleTelefono);
        tvModalidad = findViewById(R.id.tvDetalleModalidad);
        tvContenidoApi = findViewById(R.id.tvContenidoApi);
        imgAlumno = findViewById(R.id.imgDetalleAlumno);
        btnVolver = findViewById(R.id.btnVolverDetalle);
    }

    private void configurarEventos() {
        btnVolver.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
    }

    private void cargarDatosAlumno() {
        String nombre = getIntent().getStringExtra("nombre");
        String telefono = getIntent().getStringExtra("telefono");
        String modalidad = getIntent().getStringExtra("modalidad");
        String descripcion = getIntent().getStringExtra("descripcion");

        tvNombre.setText(nombre);
        tvTelefono.setText(telefono);
        tvModalidad.setText(modalidad);

        if (descripcion != null && !descripcion.trim().isEmpty()) {
            tvContenidoApi.setText(descripcion);
        } else {
            tvContenidoApi.setText(R.string.sin_descripcion_alumno);
        }
    }

    private void cargarImagenAlumno() {
        String nombre = getIntent().getStringExtra("nombre");
        String nombreSeguro = (nombre != null && !nombre.trim().isEmpty())
                ? nombre.trim()
                : "Alumno";

        String urlAvatar = "https://ui-avatars.com/api/?name="
                + android.net.Uri.encode(nombreSeguro)
                + "&background=2E7D32&color=FFFFFF&size=300&rounded=true";

        Glide.with(this)
                .load(urlAvatar)
                .placeholder(R.drawable.ic_arrow_back_32)
                .error(R.drawable.ic_arrow_back_32)
                .into(imgAlumno);
    }








    //////////fin/////////
}