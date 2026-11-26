package Personajes;

public class Ataque {
    private String nombre;
    private double poder;
    private TipoDano tipo;
    private double gastoMana;
    private double gastoEnergia;




    public Ataque(String nombre, double poder, TipoDano tipo,double gastoMana,double gastoEnergia) {
            this.nombre = nombre;
            this.poder = poder;
            this.tipo = tipo;
            this.gastoMana = gastoMana;
            this.gastoEnergia = gastoEnergia;
    }

    public String getNombre() {
        return nombre; }
    public double getPoder() {
        return poder; }
    public TipoDano getTipo() {
        return tipo; }
    public double getGastoMana() {
        return gastoMana;
    }
    public double getGastoEnergia() {
        return gastoEnergia;
    }
}
