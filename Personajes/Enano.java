package Personajes;

import Objetos.Arma;

public class Enano extends BaseDePersonaje {

    public Enano() {
        // Mucha vida (350), daño físico alto, pero casi cero maná.
        super("Enano Berserker", 350, 0, 250, 100, 150, 0, 200);

        this.equiparArma(new Arma("Martillo de Forja", 65, 0, "Un martillo de guerra pesadísimo capaz de quebrar montañas."));

        this.aprenderAtaque(new Ataque("Golpe Quebra-Huesos", 90, "Fisico", 0, 70));
        this.aprenderAtaque(new Ataque("Furia Enana", 120, "Fisico", 0, 110));
    }
}