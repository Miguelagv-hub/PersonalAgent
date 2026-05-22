package com.example.personalagent;

public class Tarea {

    private int id;

    private String texto;

    private String descripcion;

    private boolean completada;

    private String fecha;

    // =====================================
    // 🔥 CONSTRUCTOR VACÍO
    // =====================================

    public Tarea() {
    }

    // =====================================
    // 🔥 CONSTRUCTOR SQLITE
    // =====================================

    public Tarea(int id,
                 String texto,
                 String descripcion,
                 boolean completada,
                 String fecha) {

        this.id = id;

        this.texto = texto;

        this.descripcion = descripcion;

        this.completada = completada;

        this.fecha = fecha;
    }

    // =====================================
    // 🔥 CONSTRUCTOR SIMPLE
    // =====================================

    public Tarea(String texto,
                 String descripcion,
                 boolean completada,
                 String fecha) {

        this.texto = texto;

        this.descripcion = descripcion;

        this.completada = completada;

        this.fecha = fecha;
    }

    // =====================================
    // 🔹 GETTERS
    // =====================================

    public int getId() {
        return id;
    }

    public String getTexto() {
        return texto;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public boolean isCompletada() {
        return completada;
    }

    public String getFecha() {
        return fecha;
    }

    // =====================================
    // 🔹 SETTERS
    // =====================================

    public void setId(int id) {
        this.id = id;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public void setCompletada(boolean completada) {
        this.completada = completada;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }
}