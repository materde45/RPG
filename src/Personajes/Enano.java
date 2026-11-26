package Personajes;

import Objetos.Arma;

public class Enano extends BaseDePersonaje {

    public Enano() {
        // Mucha vida (350), daño físico alto, pero casi cero maná.
        super("Enano Berserker", 350, 0, 250, 100, 150, 0, 200);

        this.equiparArma(new Arma("Martillo de Forja", 65, 0, "Un martillo de guerra pesadísimo capaz de quebrar montañas."));

        this.aprenderAtaque(new Ataque("Golpe Quebra-Huesos", 90, TipoDano.FISICO, 0, 70));
        this.aprenderAtaque(new Ataque("Furia Enana", 120, TipoDano.FISICO, 0, 110));
    }

    @Override
    protected double evaluarPasivaAlAtacar(double danoCalculado) {
        // Furia Berserker: +50% de daño si la vida cae al 30% o menos
        if (this.getVida() <= (this.getVidaMax() * 0.30)) {
            System.out.println("🔥 ¡[Pasiva Enano] La Furia Berserker potencia el golpe (+50% Daño)!");
            return danoCalculado * 1.5;
        }
        return danoCalculado;
    }
    @Override
    protected void evaluarPasivaInicioTurno() {
        // Meditación Arcana: Regenera maná al inicio del turno
        if (this.getEnergia() < this.getEnergiaMax()) { // Suponiendo 200 como máximo
            this.recuperarEnergia(50);
        }
    }
}