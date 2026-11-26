package Objetos;

public class EscudosYArmaduras {
    private String nombre;
    private double bonoDefFisico;
    private double bonoDefMagico;
    private String descripcion;

    public EscudosYArmaduras(String nombre, double bonoDefFisico, double bonoDefMagico, String descripcion) {
        this.nombre = nombre;
        this.bonoDefFisico = bonoDefFisico;
        this.bonoDefMagico = bonoDefMagico;
        this.descripcion = descripcion;
    }

    public String getNombre() {
        return nombre;
    }

    public double getBonoDefFisico() {
        return bonoDefFisico;
    }

    public double getBonoDefMagico() {
        return bonoDefMagico;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
