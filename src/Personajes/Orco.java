package Personajes;

import Objetos.Arma;

public class Orco extends BaseDePersonaje {

    public Orco(){
        super("Orco",500,100,150,20,60,200,200);

        this.equiparArma(new Arma("Hacha de Guerra",40,0,"Hacha creada para Cortar de un solo tajo Animales Vivos"));

        this.aprenderAtaque(new Ataque("Hachazo", 60, TipoDano.FISICO,0,70));
        this.aprenderAtaque(new Ataque("Grito de Guerra", 45, TipoDano.MAGICO,50,0));

    }
    @Override
    protected void evaluarPasivaInicioTurno() {
        if (this.getEnergia() < this.getEnergiaMax()) {
            this.recuperarEnergia(25);
        }
        if (this.getMana() < this.getManaMax()){
            this.recuperarMana(25);
        }
    }


}
