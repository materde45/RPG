package Personajes;


import Objetos.Arma;

public class Nigromante extends BaseDePersonaje {
    public Nigromante(){

        super("Nigromante",1,1,1,1,1,1,1);

        this.equiparArma(new Arma("Libro de Hechizos",1,150,"Libro Que Tiene sus Hechizos y Potencia su Magia"));

        this.aprenderAtaque(new Ataque("Elevacion de muertos",200,TipoDano.MAGICO,100,1));
    }
}
