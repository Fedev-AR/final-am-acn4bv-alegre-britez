package com.example.parcial_1_am_acn4bv_alegre_britez.viewmodels;

import androidx.lifecycle.ViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.parcial_1_am_acn4bv_alegre_britez.models.Alumno;

import java.util.ArrayList;

public class AlumnosViewModel extends ViewModel {

    private final MutableLiveData<ArrayList<Alumno>> alumnos =
            new MutableLiveData<>(new ArrayList<>());

    public AlumnosViewModel() {
        cargarAlumnosIniciales();
    }

    private void cargarAlumnosIniciales() {

        ArrayList<Alumno> lista = new ArrayList<>();

        lista.add(new Alumno("Tomás Roldán", "Individual", "11 2345-6789", "#4DD0E1"));
        lista.add(new Alumno("Sofía Pérez", "Individual", "11 3456-7890", "#FFD54F"));
        lista.add(new Alumno("Mateo Gómez", "Individual", "11 4567-8901", "#FF8A80"));
        lista.add(new Alumno("Lucía Vázquez", "Grupal", "11 5678-9012", "#81D4FA"));
        lista.add(new Alumno("Francisco Costa", "Grupal", "11 6789-0123", "#7986CB"));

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

    public LiveData<ArrayList<Alumno>> getAlumnos() {
        return alumnos;
    }
}