package Personajes;

import Objetos.Arma;
import Objetos.EscudosYArmaduras;

public class Esqueletos extends BaseDePersonaje{
    public Esqueletos(){
        super("Esqueleto",350,0,0,0,100,250,0);
        this.equiparArmaduraOEscudo(new EscudosYArmaduras("Armadura Basica",250,250,"Armadura basica"));
        this.equiparArmaduraOEscudo(new EscudosYArmaduras("Escudo de Acero",150,50,"Escudo resistente y pesado"));
        this.equiparArma(new Arma("Espada Larga", 20, 0, "Una espada de acero brillante."));
    
        this.aprenderAtaque(new Ataque("Corte feroz",40,TipoDano.FISICO,50,0));
    }
    @Override
    protected void evaluarPasivaInicioTurno() {
        // Energía del inframundo: Regenera maná al inicio del turno
        if (this.getMana() < getManaMax()) {
            this.recuperarMana(50);
        }
    }

    @Override
    public void recibirDamageFisico(double dano) {
        super.recibirDamageFisico(dano); // Ejecuta el cálculo de daño normal de la clase base
        evaluarResurreccion();
    }

    @Override
    public void recibirDamageMagic(double dano) {
        super.recibirDamageMagic(dano); // Ejecuta el cálculo de daño mágico normal
        evaluarResurreccion();
    }

    // Método encapsulado para evitar repetir la lógica de revivir
    private void evaluarResurreccion() {
        if (this.getVida() <= 0) {
            double probabilidad = Math.random();
            if (probabilidad < 0.30) {
                this.setVida(350); // O idealmente this.setVida(this.getVidaMax());
                System.out.println("\n💀 ¡Los huesos se ensamblan de nuevo! El Esqueleto se levanta con toda su vida.");
            }
        }
    

    }
}
