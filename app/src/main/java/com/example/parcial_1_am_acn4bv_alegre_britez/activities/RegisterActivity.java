package com.example.parcial_1_am_acn4bv_alegre_britez.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.parcial_1_am_acn4bv_alegre_britez.R;
import com.example.parcial_1_am_acn4bv_alegre_britez.firebase.FirestoreManager;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import android.widget.ImageView;
import com.bumptech.glide.Glide;


public class RegisterActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnRegister;
    private ImageButton btnVolver;
    private FirebaseAuth auth;
    private FirestoreManager firestoreManager;
    private ImageView imagenFondoRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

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
        imagenFondoRegister = findViewById(R.id.imagenFondoRegister);
        etEmail = findViewById(R.id.emailEditText);
        etPassword = findViewById(R.id.passwordEditText);
        btnRegister = findViewById(R.id.registerButton);
        btnVolver = findViewById(R.id.btnVolver);
    }

    private void cargarImagenFondo() {
        Glide.with(this)
                .load("https://images.pexels.com/photos/5740528/pexels-photo-5740528.jpeg")
                .centerCrop()
                .into(imagenFondoRegister);
    }

    private void configurarEventos() {
        btnVolver.setOnClickListener(v -> finish());
        btnRegister.setOnClickListener(v -> registrarUsuario());
    }

    private void registrarUsuario() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, R.string.error_credenciales_vacias,
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            etPassword.setError(getString(R.string.error_password_longitud));
            etPassword.requestFocus();
            return;
        }

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, R.string.registro_exitoso,
                                Toast.LENGTH_SHORT).show();

                        FirebaseUser currentUser = auth.getCurrentUser();
                        String uid = currentUser != null ? currentUser.getUid() : null;

                        if (uid != null) {
                            firestoreManager.guardarUsuarioNuevo(this, uid, email, new FirestoreManager.OnOperacionListener() {
                                @Override
                                public void onSuccess() {
                                    startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                                    finish();
                                }

                                @Override
                                public void onFailure(Exception e) {
                                    startActivity(new Intent(RegisterActivity.this, LoginActivity.class));
                                    finish();
                                }
                            });
                        } else {
                            startActivity(new Intent(this, LoginActivity.class));
                            finish();
                        }
                    } else {
                        String errorMsg = task.getException() != null
                                ? task.getException().getMessage()
                                : getString(R.string.error_desconocido);

                        Toast.makeText(this,
                                getString(R.string.error_registro, errorMsg),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }




































    /////////////////fin/////////////////////
}