import Objetos.Pocion;
import Personajes.BaseDePersonaje;
import Personajes.Guerrero;

/**
 * Prueba del veneno y el antídoto, sin depender de cofres aleatorios.
 * Se ejecuta aparte para no tocar el Main del juego.
 */
public class PruebaAntidoto {

    public static void main(String[] args) {
        BaseDePersonaje heroe = new Guerrero();

        // ===== PRUEBA 1: el antídoto detiene el veneno =====
        System.out.println("\n========== PRUEBA 1: veneno + antídoto ==========");
        System.out.println("Vida inicial: " + heroe.getVida());

        heroe.recogerPocion(crearPocionEnvenenada());
        heroe.usarPocion(0);

        pasarTurno(heroe, 1);   // aquí SÍ debe recibir daño por veneno

        heroe.recogerPocion(crearAntidoto());
        heroe.usarPocion(0);

        pasarTurno(heroe, 2);   // desde aquí NO debe recibir daño
        pasarTurno(heroe, 3);

        System.out.println("\nResultado esperado: solo 1 golpe de veneno.");
        System.out.println("Vida final: " + heroe.getVida());

        // ===== PRUEBA 2: antídoto sin estar envenenado =====
        System.out.println("\n========== PRUEBA 2: antídoto sin veneno ==========");
        heroe.recogerPocion(crearAntidoto());
        heroe.usarPocion(0);    // debe decir que no tenía ningún efecto de VENENO
    }

    private static void pasarTurno(BaseDePersonaje personaje, int numeroTurno) {
        System.out.println("\n--- Turno " + numeroTurno + " ---");
        personaje.procesarEfectosInicioTurno();
        System.out.println("Vida: " + personaje.getVida());
    }

    private static Pocion crearPocionEnvenenada() {
        return new Pocion(9, "Poción Sospechosa", 0, 0, 0, true, false, 0);
    }

    private static Pocion crearAntidoto() {
        return new Pocion(3, "Antídoto", 0, 0, 0, false, true, 0);
    }
}