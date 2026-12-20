package com.example.parcial_1_am_acn4bv_alegre_britez.models;

public class Clase {
    private final String id;
    private final String alumno;
    private final String fecha;
    private final String hora;
    private final int duracion;
    private final String tipoClase;
    private final String cancha;
    private final Long importe;
    private final boolean cobrado;
    private final Long fechaCobro;

    public Clase(String alumno, String fecha, String hora, int duracion, String tipoClase, String cancha) {
        this(null, alumno, fecha, hora, duracion, tipoClase, cancha, null, false, null);
    }

    public Clase (String id, String alumno, String fecha, String hora, int duracion, String tipoClase, String cancha, Long importe, boolean cobrado, Long fechaCobro) {
        this.id = id;
        this.alumno = alumno;
        this.fecha = fecha;
        this.hora = hora;
        this.duracion = duracion;
        this.tipoClase = tipoClase;
        this.cancha = cancha;
        this.importe = importe;
        this.cobrado = cobrado;
        this.fechaCobro = fechaCobro;
    }

    public String getId() {
        return id;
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

    public Long getImporte() {
        return importe;
    }

    public boolean isCobrado() {
        return cobrado;
    }

    public Long getFechaCobro() {
        return fechaCobro;
    }
}