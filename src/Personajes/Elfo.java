package Personajes;

import Objetos.Arma;

public class Elfo extends BaseDePersonaje {

    public Elfo() {
        // Tienen menos vida (180), pero mucha energía (300) para disparar sin parar
        super("Elfo Explorador", 180, 100, 300, 20, 80, 0, 300);

        this.equiparArma(new Arma("Arco de Madera Élfica", 40, 10, "Un arco ligero con flechas de punta de Erythralis."));

        this.aprenderAtaque(new Ataque("Tiro Perforante", 70,TipoDano.FISICO, 0, 40));
        this.aprenderAtaque(new Ataque("Lluvia de Flechas", 110, TipoDano.FISICO, 0, 85));
    }

    @Override
    protected double evaluarPasivaAlRecibirDano(double danoEntrante, TipoDano tipoDano) {
        // Agilidad Élfica: 25% de probabilidad de esquivar ataques físicos
        if (tipoDano == TipoDano.FISICO && Math.random() < 0.25) {
            System.out.println("💨 ¡[Pasiva Elfo] Movimiento ágil: Has esquivado el ataque por completo!");
            return 0; // Al retornar 0, anula el daño
        }
        return danoEntrante;
    }
    @Override
    protected void evaluarPasivaInicioTurno(){
        if (this.getEnergia() < getEnergiaMax()){
            this.recuperarEnergia(20);
        }
    }
}