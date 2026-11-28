import Objetos.Pocion;
import Personajes.BaseDePersonaje;
import Personajes.Goblin;
import Personajes.Guerrero;

/** Prueba de la debilidad: el Guerrero ataca antes, durante y después del efecto. */
public class PruebaDebilidad {

    public static void main(String[] args) {
        BaseDePersonaje heroe = new Guerrero();

        System.out.println("\n========== ATAQUE NORMAL ==========");
        heroe.usarAtaque(0, new Goblin());

        System.out.println("\n========== BEBE LA POCIÓN DEBILITANTE ==========");
        heroe.recogerPocion(new Pocion(10, "Brebaje Turbio", 0, 0, 0, false, false, 0.30));
        heroe.usarPocion(0);

        for (int turno = 1; turno <= 4; turno++) {
            System.out.println("\n========== TURNO " + turno + " ==========");
            heroe.procesarEfectosInicioTurno();
            heroe.prepararInicioDeTurno();       // recupera energía para poder atacar
            heroe.usarAtaque(0, new Goblin());   // un Goblin nuevo cada vez, con vida llena
        }

        System.out.println("\nEsperado: turnos 1 a 3 con 30% menos de daño; turno 4 normal y aviso de fin.");
    }
}
