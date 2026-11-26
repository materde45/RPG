package Personajes;

import Objetos.Arma;

public class Vaquero extends BaseDePersonaje{
    public Vaquero(){
        super("Vaquero",200,100,200,50,100,0,200);

        this.equiparArma(new Arma("Revolver Magico",1,1,"Un Revolver que Destella Magia Por su piedra de Erythralis"));

        this.aprenderAtaque(new Ataque("Tiro Certero",150,TipoDano.MAGICO,0,70));
        this.aprenderAtaque(new Ataque("Disparo Doble",100,TipoDano.MAGICO,0,100));
    }

    @Override
    protected void evaluarPasivaInicioTurno(){
        if (this.getEnergia() < this.getEnergiaMax()){
            this.recuperarEnergia(50);
        }
    }
    @Override
    protected double evaluarPasivaAlAtacar(double danoCalculado) {
        if (this.getVida() <= (this.getVidaMax() * 0.50)) {
            System.out.println("🔥 ¡[Pasiva Vaquero] Disparo Certero potencia el golpe!(250%)");
            return danoCalculado * 2.5;
        }
        return danoCalculado;
    }
}
