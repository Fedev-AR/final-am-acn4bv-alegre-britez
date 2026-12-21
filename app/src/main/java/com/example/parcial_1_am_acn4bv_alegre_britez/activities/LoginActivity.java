package com.example.parcial_1_am_acn4bv_alegre_britez.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.parcial_1_am_acn4bv_alegre_britez.R;
import com.example.parcial_1_am_acn4bv_alegre_britez.firebase.FirestoreManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;

import android.widget.ImageView;
import com.bumptech.glide.Glide;

public class LoginActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private Button btnRegister;
    private FirebaseAuth auth;
    private FirestoreManager firestoreManager;
    private ImageView imagenFondoLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        auth = FirebaseAuth.getInstance();
        firestoreManager = new FirestoreManager();

        inicializarComponentes();
        cargarImagenFondo();
        configurarEventos();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void inicializarComponentes() {
        imagenFondoLogin = findViewById(R.id.imagenFondoLogin);
        etEmail = findViewById(R.id.emailEditText);
        etPassword = findViewById(R.id.passwordEditText);
        btnLogin = findViewById(R.id.loginButton);
        btnRegister = findViewById(R.id.btnRegister);
    }

    private void cargarImagenFondo() {
        Glide.with(this)
                .load("https://images.pexels.com/photos/5740528/pexels-photo-5740528.jpeg")
                .centerCrop()
                .into(imagenFondoLogin);
    }

    private void configurarEventos() {
        btnRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        btnLogin.setOnClickListener(v -> iniciarSesion());
    }

    private void iniciarSesion() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, R.string.error_credenciales_vacias, Toast.LENGTH_SHORT).show();
            return;
        }

        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, R.string.login_exitoso, Toast.LENGTH_SHORT).show();

                        String uid = auth.getCurrentUser() != null ? auth.getCurrentUser().getUid() : null;
                        if (uid != null) {
                            firestoreManager.obtenerUsuarioPorUid(this, uid, new FirestoreManager.OnUsuarioCargadoListener() {
                                @Override
                                public void onSuccess(DocumentSnapshot doc) {
                                    // Si querés leer algún campo luego, por ejemplo:
                                    // String nombre = doc.getString("nombre");
                                    startActivity(new Intent(LoginActivity.this, MainActivity.class));
                                    finish();
                                }

                                @Override
                                public void onFailure(Exception e) {
                                    startActivity(new Intent(LoginActivity.this, MainActivity.class));
                                    finish();
                                }
                            });
                        } else {
                            startActivity(new Intent(this, MainActivity.class));
                            finish();
                        }
                    } else {
                        Toast.makeText(this, R.string.error_login, Toast.LENGTH_SHORT).show();
                    }
                });
    }















    ///////////////////////////////////////////////////// FIN ///////////////////////////////////////
}