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

public class DetalleAlumnoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detalle_alumno);

        String nombre = getIntent().getStringExtra("nombre");
        String telefono = getIntent().getStringExtra("telefono");
        String modalidad = getIntent().getStringExtra("modalidad");

        TextView tvNombre = findViewById(R.id.tvDetalleNombre);
        TextView tvTelefono = findViewById(R.id.tvDetalleTelefono);
        TextView tvModalidad = findViewById(R.id.tvDetalleModalidad);

        ImageView imgAlumno = findViewById(R.id.imgDetalleAlumno);

        String urlImagen = "https://picsum.photos/300/300";

        Glide.with(this)
                .load(urlImagen)
                .into(imgAlumno);

        TextView tvContenidoApi = findViewById(R.id.tvContenidoApi);

        ApiService apiService = RetrofitClient.getClient()
                .create(ApiService.class);

        apiService.obtenerPost().enqueue(new Callback<Post>() {

            @Override
            public void onResponse(Call<Post> call, Response<Post> response) {

                if (response.isSuccessful() && response.body() != null) {

                    Post post = response.body();

                    tvContenidoApi.setText(
                            post.getTitle() + "\n\n" + post.getBody()
                    );

                } else {
                    tvContenidoApi.setText(R.string.error_obtener_contenido);
                }
            }

            @Override
            public void onFailure(Call<Post> call, Throwable t) {

                tvContenidoApi.setText(R.string.error_conexion);
                Log.e("RETROFIT", "Error al consultar la API", t);
            }
        });

        tvNombre.setText(nombre);
        tvTelefono.setText(telefono);
        tvModalidad.setText(modalidad);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}