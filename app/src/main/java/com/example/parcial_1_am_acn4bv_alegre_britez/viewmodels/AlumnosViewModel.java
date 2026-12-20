package com.example.parcial_1_am_acn4bv_alegre_britez.viewmodels;

import androidx.lifecycle.ViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.parcial_1_am_acn4bv_alegre_britez.models.Alumno;

import java.util.ArrayList;
import java.util.List;

public class AlumnosViewModel extends ViewModel {

    private final MutableLiveData<ArrayList<Alumno>> alumnos =
            new MutableLiveData<>(new ArrayList<>());

    public AlumnosViewModel() {
        cargarAlumnosIniciales();
    }

    private void cargarAlumnosIniciales() {

        ArrayList<Alumno> lista = new ArrayList<>();

        alumnos.setValue(lista);
    }

    public void agregarAlumno(Alumno alumno) {

        ArrayList<Alumno> listaActual = alumnos.getValue();

        ArrayList<Alumno> lista = listaActual != null
                ? new ArrayList<>(listaActual)
                : new ArrayList<>();

        lista.add(alumno);

        alumnos.setValue(lista);
    }

    public void cargarAlumnos(List<Alumno> alumnosCargados) {

        ArrayList<Alumno> lista = alumnosCargados != null
                ? new ArrayList<>(alumnosCargados)
                : new ArrayList<>();

        alumnos.setValue(lista);
    }

    public LiveData<ArrayList<Alumno>> getAlumnos() {
        return alumnos;
    }
}