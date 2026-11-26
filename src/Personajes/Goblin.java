package Personajes;

import Objetos.Arma;

public class Goblin extends BaseDePersonaje{

    public Goblin(){
        super("Goblin",150,70,70,0,70,0,150);

        double probabilidad = Math.random();

        if(probabilidad < 0.70){
            this.equiparArma(new Arma("Daga Simple",60,0,"Una Daga Simple, Parece algo oxidada"));

            this.aprenderAtaque(new Ataque("Salto y Regreso", 50, TipoDano.FISICO,0,25));
            this.aprenderAtaque(new Ataque("Sangrado", 40, TipoDano.FISICO,0,30));
        }else {
            this.equiparArma(new Arma("Ballesta Simple",50,0,"Un Arco simple, Parece que lo Usaban como Palillo de dientes"));

            this.aprenderAtaque(new Ataque("Tiro Directo",80,TipoDano.FISICO,0,70));
            this.aprenderAtaque(new Ataque("Disparo Triple",100,TipoDano.FISICO,0,70));
        }
    }

    @Override
    protected void evaluarPasivaInicioTurno(){
        if (this.getEnergia() < this.getEnergiaMax()){
            this.recuperarEnergia(25);
        }
    }

}
