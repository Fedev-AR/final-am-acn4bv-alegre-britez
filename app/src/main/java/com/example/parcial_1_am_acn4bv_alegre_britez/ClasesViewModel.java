package com.example.parcial_1_am_acn4bv_alegre_britez;

import androidx.lifecycle.ViewModel;

import java.util.ArrayList;

public class ClasesViewModel extends ViewModel {

    private final ArrayList<Clase> clases = new ArrayList<>();

    public void agregarClase(Clase nuevaClase) {
        clases.add(nuevaClase);
    }

    public ArrayList<Clase> getClases() {
        return clases;
    }
}
