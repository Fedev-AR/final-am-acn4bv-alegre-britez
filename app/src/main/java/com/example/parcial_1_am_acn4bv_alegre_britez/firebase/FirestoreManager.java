package com.example.parcial_1_am_acn4bv_alegre_britez.firebase;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import com.example.parcial_1_am_acn4bv_alegre_britez.R;
import com.example.parcial_1_am_acn4bv_alegre_britez.models.Alumno;
import com.example.parcial_1_am_acn4bv_alegre_britez.models.Clase;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestoreException;

import com.example.parcial_1_am_acn4bv_alegre_britez.utils.FechaClase;

public class FirestoreManager {

    private static final String TAG = "FirestoreManager";
    private final FirebaseFirestore db;

    public FirestoreManager() {
        this.db = FirebaseFirestore.getInstance();
    }

    public interface OnCobroRegistradoListener {

        void onSuccess(long fechaCobro);

        void onFailure(Exception e);
    }

    public void guardarPrueba(Context context, String coleccion, String docId, String mensaje) {
        Map<String, Object> datos = new HashMap<>();
        datos.put("mensaje", mensaje);
        datos.put("timestamp", System.currentTimeMillis());

        db.collection(coleccion)
                .document(docId)
                .set(datos)
                .addOnSuccessListener(unused ->
                        Toast.makeText(
                                context,
                                R.string.fs_guardado_prueba_ok,
                                Toast.LENGTH_SHORT
                        ).show())
                .addOnFailureListener(e ->
                        Toast.makeText(
                                context,
                                context.getString(R.string.fs_error_guardar_generico, e.getMessage()),
                                Toast.LENGTH_LONG
                        ).show());
    }

    public void leerDocumento(Context context, String coleccion, String docId) {
        db.collection(coleccion)
                .document(docId)
                .get()
                .addOnSuccessListener((DocumentSnapshot doc) -> {
                    if (doc.exists()) {
                        String texto = doc.getString("mensaje");
                        Toast.makeText(
                                context,
                                context.getString(R.string.fs_documento_leido, texto),
                                Toast.LENGTH_SHORT
                        ).show();
                    } else {
                        Toast.makeText(
                                context,
                                R.string.fs_documento_no_existe,
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(
                                context,
                                context.getString(R.string.fs_error_leer_generico, e.getMessage()),
                                Toast.LENGTH_LONG
                        ).show());
    }

    public interface OnUsuarioCargadoListener {
        void onSuccess(DocumentSnapshot documentSnapshot);
        void onFailure(Exception e);
    }

    public void obtenerUsuarioPorUid(Context context, String uid, OnUsuarioCargadoListener listener) {
        obtenerUsuarioPorUid(context, uid, false, listener);
    }

    public void obtenerUsuarioPorUid(Context context,
                                     String uid,
                                     boolean mostrarToast,
                                     OnUsuarioCargadoListener listener) {
        db.collection("usuarios")
                .document(uid)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (mostrarToast && context != null) {
                        int resId = documentSnapshot.exists()
                                ? R.string.fs_perfil_cargado
                                : R.string.fs_usuario_sin_documento;
                        Toast.makeText(context, resId, Toast.LENGTH_SHORT).show();
                    }
                    if (listener != null) {
                        listener.onSuccess(documentSnapshot);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error al leer usuario en Firestore", e);
                    if (context != null) {
                        Toast.makeText(
                                context,
                                context.getString(R.string.fs_error_leer_usuario, e.getMessage()),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                    if (listener != null) {
                        listener.onFailure(e);
                    }
                });
    }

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
                    Toast.makeText(
                            context,
                            R.string.fs_usuario_guardado,
                            Toast.LENGTH_SHORT
                    ).show();
                    if (listener != null) {
                        listener.onSuccess();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error al guardar usuario en Firestore", e);
                    Toast.makeText(
                            context,
                            context.getString(R.string.fs_error_guardar_usuario, e.getMessage()),
                            Toast.LENGTH_LONG
                    ).show();
                    if (listener != null) {
                        listener.onFailure(e);
                    }
                });
    }

    public void guardarAlumno(Context context, Alumno alumno, OnOperacionListener listener) {
        Map<String, Object> alumnoData = new HashMap<>();
        alumnoData.put("nombre", alumno.getNombre());
        alumnoData.put("modalidad", alumno.getModalidad());
        alumnoData.put("telefono", alumno.getTelefono());
        alumnoData.put("colorAvatar", alumno.getColorAvatar());
        alumnoData.put("creadoEn", System.currentTimeMillis());
        alumnoData.put("descripcion", alumno.getDescripcion() != null ? alumno.getDescripcion() : "");

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            alumnoData.put("uidUsuario", currentUser.getUid());
        }

        db.collection("alumnos")
                .add(alumnoData)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(
                            context,
                            R.string.fs_alumno_guardado,
                            Toast.LENGTH_SHORT
                    ).show();
                    if (listener != null) {
                        listener.onSuccess();
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error al guardar alumno en Firestore", e);
                    Toast.makeText(
                            context,
                            context.getString(R.string.fs_error_guardar_alumno, e.getMessage()),
                            Toast.LENGTH_LONG
                    ).show();
                    if (listener != null) {
                        listener.onFailure(e);
                    }
                });
    }

    public interface OnAlumnosCargadosListener {
        void onSuccess(List<Alumno> alumnos);
        void onFailure(Exception e);
    }

    public void obtenerAlumnosDelUsuarioActual(Context context, OnAlumnosCargadosListener listener) {
        obtenerAlumnosDelUsuarioActual(context, false, listener);
    }

    public void obtenerAlumnosDelUsuarioActual(Context context,
                                               boolean mostrarToast,
                                               OnAlumnosCargadosListener listener) {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            if (mostrarToast && context != null) {
                Toast.makeText(
                        context,
                        R.string.fs_sin_usuario_filtrar_agenda,
                        Toast.LENGTH_SHORT
                ).show();
            }
            if (listener != null) {
                listener.onSuccess(new ArrayList<>());
            }
            return;
        }

        String uid = currentUser.getUid();

        db.collection("alumnos")
                .whereEqualTo("uidUsuario", uid)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Alumno> lista = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        String nombre = doc.getString("nombre");
                        String modalidad = doc.getString("modalidad");
                        String telefono = doc.getString("telefono");
                        String colorAvatar = doc.getString("colorAvatar");
                        String descripcion = doc.getString("descripcion");

                        if (nombre != null) {
                            lista.add(new Alumno(nombre, modalidad, telefono, colorAvatar, descripcion));
                        }
                    }
                    Log.d(TAG, "Alumnos cargados: " + lista.size());
                    if (mostrarToast && context != null) {
                        Toast.makeText(
                                context,
                                context.getString(R.string.fs_alumnos_cargados, lista.size()),
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                    if (listener != null) {
                        listener.onSuccess(lista);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error al cargar alumnos", e);
                    if (context != null) {
                        Toast.makeText(
                                context,
                                context.getString(R.string.fs_error_cargar_alumnos, e.getMessage()),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                    if (listener != null) {
                        listener.onFailure(e);
                    }
                });
    }

    public interface OnClasesCargadasListener {
        void onSuccess(List<Clase> clases);
        void onFailure(Exception e);
    }

    public interface OnClaseGuardadaListener {
        void onSuccess(String id);
        void onFailure(Exception e);
    }

    public void guardarClase(Context context, Clase clase, OnClaseGuardadaListener listener) {
        Map<String, Object> claseData = new HashMap<>();

        claseData.put("alumno", clase.getAlumno());
        claseData.put("fecha", clase.getFecha());
        claseData.put("hora", clase.getHora());
        claseData.put("duracion", clase.getDuracion());
        claseData.put("tipoClase", clase.getTipoClase());
        claseData.put("cancha", clase.getCancha());
        claseData.put("importe", clase.getImporte());
        claseData.put("cobrado", clase.isCobrado());
        claseData.put("fechaCobro", clase.getFechaCobro());
        claseData.put("creadoEn", System.currentTimeMillis());

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser != null) {
            claseData.put("uidUsuario", currentUser.getUid());
        }

        db.collection("clases")
                .add(claseData)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(
                            context,
                            R.string.fs_clase_guardada,
                            Toast.LENGTH_SHORT
                    ).show();
                    if (listener != null) {
                        listener.onSuccess(documentReference.getId());
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error al guardar clase en Firestore", e);
                    Toast.makeText(
                            context,
                            context.getString(R.string.fs_error_guardar_clase, e.getMessage()),
                            Toast.LENGTH_LONG
                    ).show();
                    if (listener != null) {
                        listener.onFailure(e);
                    }
                });
    }

    public void obtenerClasesDelUsuarioActual(Context context, OnClasesCargadasListener listener) {
        obtenerClasesDelUsuarioActual(context, false, listener);
    }

    public void obtenerClasesDelUsuarioActual(Context context,
                                              boolean mostrarToast,
                                              OnClasesCargadasListener listener) {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            if (mostrarToast && context != null) {
                Toast.makeText(
                        context,
                        R.string.fs_sin_usuario_cargar_agenda,
                        Toast.LENGTH_SHORT
                ).show();
            }
            if (listener != null) {
                listener.onSuccess(new ArrayList<>());
            }
            return;
        }

        String uid = currentUser.getUid();

        db.collection("clases")
                .whereEqualTo("uidUsuario", uid)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<Clase> lista = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        String alumno = doc.getString("alumno");
                        String fecha = doc.getString("fecha");
                        String hora = doc.getString("hora");
                        Long duracionLong = doc.getLong("duracion");
                        int duracion = duracionLong != null ? duracionLong.intValue() : 0;
                        String tipoClase = doc.getString("tipoClase");
                        String cancha = doc.getString("cancha");
                        String id = doc.getId();
                        Long importe = doc.getLong("importe");
                        Boolean cobrado = doc.getBoolean("cobrado");
                        Long fechaCobro = doc.getLong("fechaCobro");

                        if (alumno != null && fecha != null && hora != null) {
                            lista.add(new Clase(
                                    id,
                                    alumno,
                                    fecha,
                                    hora,
                                    duracion,
                                    tipoClase != null ? tipoClase : "",
                                    cancha != null ? cancha : "",
                                    importe,
                                    Boolean.TRUE.equals(cobrado),
                                    fechaCobro
                            ));
                        }
                    }
                    Log.d(TAG, "Clases cargadas: " + lista.size());
                    if (mostrarToast && context != null) {
                        Toast.makeText(
                                context,
                                context.getString(R.string.fs_clases_cargadas, lista.size()),
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                    if (listener != null) {
                        listener.onSuccess(lista);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error al cargar clases", e);
                    if (context != null) {
                        Toast.makeText(
                                context,
                                context.getString(R.string.fs_error_cargar_clases, e.getMessage()),
                                Toast.LENGTH_LONG
                        ).show();
                    }
                    if (listener != null) {
                        listener.onFailure(e);
                    }
                });
    }

    public void registrarCobro(Context context,
                               Clase clase,
                               OnCobroRegistradoListener listener) {

        FirebaseUser currentUser =
                FirebaseAuth.getInstance().getCurrentUser();

        if (currentUser == null) {

            listener.onFailure(new IllegalStateException(
                    context.getString(R.string.error_registrar_cobro)
            ));

            return;
        }

        if (clase.getId() == null || clase.getId().trim().isEmpty()) {

            listener.onFailure(new IllegalArgumentException(
                    context.getString(R.string.error_clase_sin_id)
            ));

            return;
        }

        String uid = currentUser.getUid();

        DocumentReference referencia = db.collection("clases")
                .document(clase.getId());

        long fechaCobro = System.currentTimeMillis();

        db.runTransaction(transaction -> {

            DocumentSnapshot documento = transaction.get(referencia);

            if (!documento.exists()) {

                throw new FirebaseFirestoreException(
                        context.getString(R.string.error_clase_sin_id),
                        FirebaseFirestoreException.Code.NOT_FOUND
                );
            }

            if (!uid.equals(documento.getString("uidUsuario"))) {

                throw new FirebaseFirestoreException(
                        context.getString(R.string.error_registrar_cobro),
                        FirebaseFirestoreException.Code.PERMISSION_DENIED
                );
            }

            if (Boolean.TRUE.equals(documento.getBoolean("cobrado"))) {

                throw new FirebaseFirestoreException(
                        context.getString(R.string.error_clase_ya_cobrada),
                        FirebaseFirestoreException.Code.FAILED_PRECONDITION
                );
            }

            Long importe = documento.getLong("importe");

            if (importe == null || importe <= 0) {

                throw new FirebaseFirestoreException(
                        context.getString(R.string.error_clase_sin_importe),
                        FirebaseFirestoreException.Code.FAILED_PRECONDITION
                );
            }

            Long duracion = documento.getLong("duracion");

            Clase claseActual = new Clase(
                    documento.getId(),
                    documento.getString("alumno"),
                    documento.getString("fecha"),
                    documento.getString("hora"),
                    duracion != null ? duracion.intValue() : 0,
                    documento.getString("tipoClase"),
                    documento.getString("cancha"),
                    importe,
                    false,
                    null
            );

            if (!FechaClase.estaFinalizada(claseActual)) {

                throw new FirebaseFirestoreException(
                        context.getString(R.string.error_clase_no_finalizada),
                        FirebaseFirestoreException.Code.FAILED_PRECONDITION
                );
            }

            Map<String, Object> datosCobro = new HashMap<>();

            datosCobro.put("cobrado", true);
            datosCobro.put("fechaCobro", fechaCobro);

            transaction.update(referencia, datosCobro);

            return fechaCobro;

        }).addOnSuccessListener(fecha -> {

            listener.onSuccess(fecha);

        }).addOnFailureListener(e -> {

            listener.onFailure(e);
        });
    }



    ////////////////////fin/////////////
}
