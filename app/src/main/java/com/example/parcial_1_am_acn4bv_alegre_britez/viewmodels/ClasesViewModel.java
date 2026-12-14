package com.example.parcial_1_am_acn4bv_alegre_britez.viewmodels;

import androidx.lifecycle.ViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.parcial_1_am_acn4bv_alegre_britez.models.Clase;

import java.util.ArrayList;

public class ClasesViewModel extends ViewModel {

    private final MutableLiveData<ArrayList<Clase>> clases =
            new MutableLiveData<>(new ArrayList<>());

    public void agregarClase(Clase nuevaClase) {

        ArrayList<Clase> listaActual = clases.getValue();

        ArrayList<Clase> lista = listaActual != null
                ? new ArrayList<>(listaActual)
                : new ArrayList<>();

        lista.add(nuevaClase);

        clases.setValue(lista);
    }

    public LiveData<ArrayList<Clase>> getClases() {
        return clases;
    }
}