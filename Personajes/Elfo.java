package Personajes;

import Objetos.Arma;

public class Elfo extends BaseDePersonaje {

    public Elfo() {
        // Tienen menos vida (180), pero mucha energía (300) para disparar sin parar
        super("Elfo Explorador", 180, 100, 300, 20, 80, 0, 300);

        this.equiparArma(new Arma("Arco de Madera Élfica", 40, 10, "Un arco ligero con flechas de punta de Erythralis."));

        this.aprenderAtaque(new Ataque("Tiro Perforante", 70, "Fisico", 0, 40));
        this.aprenderAtaque(new Ataque("Lluvia de Flechas", 110, "Fisico", 0, 85));
    }
}