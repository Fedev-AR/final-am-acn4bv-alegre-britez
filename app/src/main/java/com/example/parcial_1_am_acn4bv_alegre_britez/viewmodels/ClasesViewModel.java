package com.example.parcial_1_am_acn4bv_alegre_britez.viewmodels;

import android.widget.ArrayAdapter;

import androidx.lifecycle.ViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.parcial_1_am_acn4bv_alegre_britez.models.Clase;

import java.util.ArrayList;
import java.util.List;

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

    public void actualizarClase(Clase claseActualizada) {

        ArrayList<Clase> listaActual = clases.getValue();

        if (listaActual == null || claseActualizada.getId() == null) {
            return;
        }

        ArrayList<Clase> lista = new ArrayList<>(listaActual);

        for (int i = 0; i < lista.size(); i++) {

            Clase clase = lista.get(i);

            if (claseActualizada.getId().equals(clase.getId())) {

                lista.set(i, claseActualizada);

                clases.setValue(lista);

                return;
            }
        }
    }

    public void cargarClases(List<Clase> clasesCargadas) {

        ArrayList<Clase> lista = clasesCargadas != null
                ? new ArrayList<>(clasesCargadas)
                : new ArrayList<>();

        clases.setValue(lista);
    }

    public LiveData<ArrayList<Clase>> getClases() {
        return clases;
    }
}