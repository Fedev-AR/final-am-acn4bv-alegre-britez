package com.example.parcial_1_am_acn4bv_alegre_britez.firebase;
import android.content.Context;
import android.widget.Toast;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class FirestoreManager {

    private final FirebaseFirestore db;

    public FirestoreManager() {
        this.db = FirebaseFirestore.getInstance();
    }

    public void guardarPrueba(Context context, String coleccion, String docId, String mensaje) {
        Map<String, Object> datos = new HashMap<>();
        datos.put("mensaje", mensaje);
        datos.put("timestamp", System.currentTimeMillis());

        db.collection(coleccion)
                .document(docId)
                .set(datos)
                .addOnSuccessListener(unused ->
                        Toast.makeText(context, "Guardado en Firestore", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(context, "Error al guardar: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    public void leerDocumento(Context context, String coleccion, String docId) {
        db.collection(coleccion)
                .document(docId)
                .get()
                .addOnSuccessListener((DocumentSnapshot doc) -> {
                    if (doc.exists()) {
                        String texto = doc.getString("mensaje");
                        Toast.makeText(context, "Leído: " + texto, Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "El documento no existe", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(context, "Error al leer: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }
}
