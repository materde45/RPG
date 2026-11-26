package Personajes;

public class Efecto {
    private String nombre;
    private TipoEfecto tipo; // "VENENO", "ATURDIMIENTO", "ESCUDO", "DEBILIDAD"
    private int duracionTurnos;
    private double potencia; // Cantidad de daño por turno, reducción de stat, etc.

    public Efecto(String nombre, TipoEfecto tipo, int duracionTurnos, double potencia) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.duracionTurnos = duracionTurnos;
        this.potencia = potencia;
    }

    public String getNombre() { return nombre; }
    public TipoEfecto getTipo() { return tipo; }
    public int getDuracionTurnos() { return duracionTurnos; }
    public double getPotencia() { return potencia; }

    public void reducirDuracion() {
        this.duracionTurnos--;
    }
}