package Personajes;

import Objetos.Arma;
import java.util.Random;

public class Dragon extends BaseDePersonaje {

    public Dragon() {
        // Vida enorme (1000), mucho maná y energía. Es un Jefe.
        super("Dragón de las Cumbres", 1000, 500, 400, 150, 200, 300, 250);

        double probabilidad = Math.random();

        if (probabilidad < 0.50) {
            // Dragón Físico
            this.equiparArma(new Arma("Garras Escamosas", 50, 0, "Garras afiladas como espadas."));
            this.aprenderAtaque(new Ataque("Coletazo Brutal", 120, "Fisico", 0, 80));
            this.aprenderAtaque(new Ataque("Mordida Desgarradora", 150, "Fisico", 0, 100));
        } else {
            // Dragón Corrompido por Erythralis
            this.equiparArma(new Arma("Escamas de Erythralis", 0, 60, "Cristales rojos incrustados en su piel que irradian poder mágico."));
            this.aprenderAtaque(new Ataque("Aliento de Cristal Fuego", 200, "Magico", 150, 0));
            this.aprenderAtaque(new Ataque("Rugido Sónico", 90, "Magico", 80, 0));
        }
    }
}