package com.example.parcial_1_am_acn4bv_alegre_britez.activities;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.example.parcial_1_am_acn4bv_alegre_britez.R;
import com.example.parcial_1_am_acn4bv_alegre_britez.models.Post;
import com.example.parcial_1_am_acn4bv_alegre_britez.network.ApiService;
import com.example.parcial_1_am_acn4bv_alegre_britez.network.RetrofitClient;

import android.util.Log;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import androidx.annotation.NonNull;

public class DetalleAlumnoActivity extends AppCompatActivity {

    private TextView tvNombre;
    private TextView tvTelefono;
    private TextView tvModalidad;
    private TextView tvContenidoApi;
    private ImageView imgAlumno;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detalle_alumno);

        inicializarComponentes();
        cargarDatosAlumno();
        cargarImagenAlumno();
        cargarContenidoApi();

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
    }

    private void cargarDatosAlumno() {
        String nombre = getIntent().getStringExtra("nombre");
        String telefono = getIntent().getStringExtra("telefono");
        String modalidad = getIntent().getStringExtra("modalidad");

        tvNombre.setText(nombre);
        tvTelefono.setText(telefono);
        tvModalidad.setText(modalidad);
    }

    private void cargarImagenAlumno() {
        String urlImagen = "https://picsum.photos/300/300";

        Glide.with(this)
                .load(urlImagen)
                .into(imgAlumno);
    }

    private void cargarContenidoApi() {

        ApiService apiService = RetrofitClient.getClient()
                .create(ApiService.class);

        apiService.obtenerPost().enqueue(new Callback<>() {

            @Override
            public void onResponse(@NonNull Call<Post> call, @NonNull Response<Post> response) {

                if (response.isSuccessful() && response.body() != null) {

                    Post post = response.body();

                    tvContenidoApi.setText(
                            getString(
                                    R.string.formato_contenido_api,
                                    post.getTitle(),
                                    post.getBody()
                            )
                    );

                } else {
                    tvContenidoApi.setText(R.string.error_obtener_contenido);
                }
            }

            @Override
            public void onFailure(@NonNull Call<Post> call, @NonNull Throwable t) {
                tvContenidoApi.setText(R.string.error_conexion);
                Log.e("RETROFIT", "Error al consultar la API", t);
            }
        });
    }
}