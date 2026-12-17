package com.example.parcial_1_am_acn4bv_alegre_britez.firebase;
import android.content.Context;
import android.widget.Toast;

import com.example.parcial_1_am_acn4bv_alegre_britez.models.Alumno;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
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

    public interface OnUsuarioCargadoListener {
        void onSuccess(DocumentSnapshot documentSnapshot);
        void onFailure(Exception e);
    }
    // usuarios login
    public void obtenerUsuarioPorUid(Context context, String uid, OnUsuarioCargadoListener listener) {
        db.collection("usuarios")
                .document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Toast.makeText(context, "Perfil cargado desde Firestore", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "Usuario autenticado (sin documento aún en Firestore)", Toast.LENGTH_SHORT).show();
                    }
                    if (listener != null) {
                        listener.onSuccess(documentSnapshot);
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Error al leer usuario en Firestore: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    if (listener != null) {
                        listener.onFailure(e);
                    }
                });
    }

    // Registrar ususario
    public interface OnOperacionListener {
        void onSuccess();
        void onFailure(Exception e);
    }

    public void guardarUsuarioNuevo(Context context, String uid, String email, OnOperacionListener listener) {
        Map<String, Object> usuarioData = new HashMap<>();
        usuarioData.put("uid", uid);
        usuarioData.put("email", email);
        usuarioData.put("creadoEn", System.currentTimeMillis());

        db.collection("usuarios")
                .document(uid)
                .set(usuarioData)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(context, "Usuario guardado en Firestore", Toast.LENGTH_SHORT).show();
                    if (listener != null) {
                        listener.onSuccess();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Error al guardar usuario en Firestore: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    if (listener != null) {
                        listener.onFailure(e);
                    }
                });
    }

 // registrar alumno
    public void guardarAlumno(Context context, Alumno alumno, OnOperacionListener listener) {
        Map<String, Object> alumnoData = new HashMap<>();
        alumnoData.put("nombre", alumno.getNombre());
        alumnoData.put("modalidad", alumno.getModalidad());
        alumnoData.put("telefono", alumno.getTelefono());
        alumnoData.put("colorAvatar", alumno.getColorAvatar());
        alumnoData.put("creadoEn", System.currentTimeMillis());

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            alumnoData.put("uidUsuario", currentUser.getUid());
        }

        db.collection("alumnos")
                .add(alumnoData)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(context, "Alumno guardado en Firestore", Toast.LENGTH_SHORT).show();
                    if (listener != null) {
                        listener.onSuccess();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Error al guardar alumno en Firestore: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    if (listener != null) {
                        listener.onFailure(e);
                    }
                });
    }
// asociar alumno a iduser
    public interface OnAlumnosCargadosListener {
        void onSuccess(java.util.List<Alumno> alumnos);
        void onFailure(Exception e);
    }

    public void obtenerAlumnosDelUsuarioActual(Context context, OnAlumnosCargadosListener listener) {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            Toast.makeText(context, "No hay un usuario autenticado para filtrar la agenda", Toast.LENGTH_SHORT).show();
            if (listener != null) {
                listener.onSuccess(new java.util.ArrayList<>());
            }
            return;
        }

        String uid = currentUser.getUid();

        db.collection("alumnos")
                .whereEqualTo("uidUsuario", uid)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    java.util.List<Alumno> lista = new java.util.ArrayList<>();
                    for (com.google.firebase.firestore.DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        String nombre = doc.getString("nombre");
                        String modalidad = doc.getString("modalidad");
                        String telefono = doc.getString("telefono");
                        String colorAvatar = doc.getString("colorAvatar");
                        if (nombre != null) {
                            lista.add(new Alumno(nombre, modalidad, telefono, colorAvatar));
                        }
                    }
                    Toast.makeText(context, "Alumnos cargados: " + lista.size(), Toast.LENGTH_SHORT).show();
                    if (listener != null) {
                        listener.onSuccess(lista);
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(context, "Error al cargar alumnos: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    if (listener != null) {
                        listener.onFailure(e);
                    }
                });
    }






















































































    //////////////////////////////////////////fin////////////////////////////////////////
}
