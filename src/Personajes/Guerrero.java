package Personajes;

import Objetos.Arma;

public class Guerrero extends BaseDePersonaje{


    public Guerrero(){
        super("Guerrero",100,100,200,0,70,70,200);

        this.aprenderAtaque(new Ataque("Corte Feroz", 80, TipoDano.FISICO, 0, 50));
        this.aprenderAtaque(new Ataque("Bola de Fuego", 60, TipoDano.MAGICO, 50, 0));

        this.equiparArma(new Arma("Espada Larga", 20, 0, "Una espada de acero brillante."));
    }

    @Override
    protected void evaluarPasivaInicioTurno() {
        // Meditación Arcana: Regenera maná al inicio del turno
        if (this.getEnergia() < getEnergiaMax()) { // Suponiendo 200 como máximo
            this.recuperarEnergia(25);
        }
    }
}
