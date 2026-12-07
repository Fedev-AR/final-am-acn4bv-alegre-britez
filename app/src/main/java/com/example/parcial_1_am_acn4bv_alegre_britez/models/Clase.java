package com.example.parcial_1_am_acn4bv_alegre_britez.models;

public class Clase {
    private String alumno;
    private String fecha;
    private String hora;
    private int duracion;
    private String tipoClase;
    private String cancha;

    public Clase (String alumno, String fecha, String hora, int duracion, String tipoClase, String cancha) {
        this.alumno = alumno;
        this.fecha = fecha;
        this.hora = hora;
        this.duracion = duracion;
        this.tipoClase = tipoClase;
        this.cancha = cancha;
    }

    public String getAlumno() {
        return alumno;
    }

    public String getFecha() {
        return fecha;
    }

    public String getHora() {
        return hora;
    }

    public int getDuracion() {
        return duracion;
    }

    public String getTipoClase() {
        return tipoClase;
    }

    public String getCancha() {
        return cancha;
    }
}