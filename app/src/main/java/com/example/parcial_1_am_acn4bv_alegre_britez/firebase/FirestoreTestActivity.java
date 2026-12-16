package com.example.parcial_1_am_acn4bv_alegre_britez.firebase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.parcial_1_am_acn4bv_alegre_britez.R;
import com.example.parcial_1_am_acn4bv_alegre_britez.firebase.FirestoreManager;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class FirestoreTestActivity extends AppCompatActivity {

    private FirestoreManager firestoreManager;
    private FirebaseFirestore db;
    private TextView tvResultadoPrueba;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_firestore_test);

        firestoreManager = new FirestoreManager();
        db = FirebaseFirestore.getInstance();

        Button btnGuardar = findViewById(R.id.btnGuardarPrueba);
        Button btnLeer = findViewById(R.id.btnLeerPrueba);
        tvResultadoPrueba = findViewById(R.id.tvResultadoPrueba);

        btnGuardar.setOnClickListener(v -> {
            firestoreManager.guardarPrueba(this, "pruebas", "test_1", "Hola Firestore desde prueba");
            tvResultadoPrueba.setText("Se envió escritura a pruebas/test_1");
        });

        btnLeer.setOnClickListener(v -> {
            firestoreManager.leerDocumento(this, "pruebas", "test_1");

            db.collection("pruebas")
                    .document("test_1")
                    .get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            String msg = doc.getString("mensaje");
                            tvResultadoPrueba.setText("Documento leído: " + msg);
                        } else {
                            tvResultadoPrueba.setText("No existe pruebas/test_1");
                        }
                    })
                    .addOnFailureListener(e -> {
                        tvResultadoPrueba.setText("Error: " + e.getMessage());
                        Toast.makeText(this, "Error al leer: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        });
    }
}