public class Entrenamiento {

    private String tipo; // gym, cardio, descanso
    private String nivel; // basico, intermedio, avanzado
    private String descripcion;
    private String fecha;

    public Entrenamiento(String tipo, String nivel, String descripcion, String fecha) {
        this.tipo = tipo;
        this.nivel = nivel;
        this.descripcion = descripcion;
        this.fecha = fecha;
    }

    public String getTipo() { return tipo; }
    public String getNivel() { return nivel; }
    public String getDescripcion() { return descripcion; }
    public String getFecha() { return fecha; }
}