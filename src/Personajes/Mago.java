package Personajes;

public class Mago extends BaseDePersonaje {


    public Mago(){
        super("Mago",100,200,100,50,10,200,0);

    this.aprenderAtaque(new Ataque("Bola de Fuego", 60, TipoDano.MAGICO,50,0));
    this.aprenderAtaque(new Ataque("Rayo de Escarcha", 45, TipoDano.MAGICO,50,0));

    }
    @Override
    protected void evaluarPasivaInicioTurno() {
        // Meditación Arcana: Regenera maná al inicio del turno
        if (this.getMana() < getManaMax()) { // Suponiendo 200 como máximo
            this.recuperarMana(15);
            System.out.println("✨ [Pasiva Mago] Meditación Arcana restaura 15 puntos de Maná.");
        }
    }
}
