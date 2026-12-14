package com.example.parcial_1_am_acn4bv_alegre_britez.models;

public class Alumno {
    private final String nombre;
    private final String modalidad;
    private final String telefono;
    private final String colorAvatar;

    public Alumno(String nombre, String modalidad, String telefono, String colorAvatar) {
        this.nombre = nombre;
        this.modalidad = modalidad;
        this.telefono = telefono;
        this.colorAvatar = colorAvatar;
    }

    public String getNombre() {
        return nombre;
    }

    public String getModalidad() {
        return modalidad;
    }

    public String getTelefono() {
        return telefono;
    }

    public String getColorAvatar() {
        return colorAvatar;
    }
}
