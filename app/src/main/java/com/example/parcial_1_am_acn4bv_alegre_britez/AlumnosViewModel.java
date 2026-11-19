package com.example.parcial_1_am_acn4bv_alegre_britez;

import androidx.lifecycle.ViewModel;

import java.util.ArrayList;

public class AlumnosViewModel extends ViewModel {

    private final ArrayList<Alumno> alumnos = new ArrayList<>();

    public void agregarAlumno(Alumno alumno) {
        alumnos.add(alumno);
    }

    public ArrayList<Alumno> getAlumnos() {
        return alumnos;
    }
}
