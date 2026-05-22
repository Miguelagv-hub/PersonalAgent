package com.example.personalagent;

public class Tarea {

    private int id;

    private String texto;

    private boolean completada;

    private String fecha;

    // 🔥 CONSTRUCTOR VACÍO
    public Tarea() {
    }

    // 🔥 CONSTRUCTOR SQLITE
    public Tarea(int id,
                 String texto,
                 boolean completada,
                 String fecha) {

        this.id = id;
        this.texto = texto;
        this.completada = completada;
        this.fecha = fecha;
    }

    // 🔥 CONSTRUCTOR ANTIGUO
    public Tarea(String texto,
                 boolean completada,
                 String fecha) {

        this.texto = texto;
        this.completada = completada;
        this.fecha = fecha;
    }

    // 🔹 GETTERS

    public int getId() {
        return id;
    }

    public String getTexto() {
        return texto;
    }

    public boolean isCompletada() {
        return completada;
    }

    public String getFecha() {
        return fecha;
    }

    // 🔹 SETTERS

    public void setId(int id) {
        this.id = id;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public void setCompletada(boolean completada) {
        this.completada = completada;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }
}