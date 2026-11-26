package Motor;

import Personajes.BaseDePersonaje;
import Objetos.Cofres;
import java.util.List;
import java.util.Scanner;
import java.util.Random;

public class Pelear {

    // =======================================================================
    // MÉTODO AUXILIAR NUEVO: lee un número de forma segura.
    // Si el jugador escribe texto que no es un número, lo descarta y
    // vuelve a preguntar en vez de dejar que el programa se caiga.
    // =======================================================================
    private int leerNumero(Scanner teclado) {
        while (!teclado.hasNextInt()) {
            System.out.print("Eso no es un número. Intenta de nuevo: ");
            teclado.next(); // descarta la entrada inválida
        }
        return teclado.nextInt();
    }

    // =======================================================================
    // 1. MÉTODO DE EXPLORACIÓN: Decide qué ocurre al avanzar en la mazmorra
    // =======================================================================
    public void encontrarPelea(BaseDePersonaje jugador) {
        Random generador = new Random();
        int eventoAleatorio = generador.nextInt(100) + 1; // Número del 1 al 100

        // 40% de probabilidad de encontrar un grupo de enemigos (1 al 40)
        if (eventoAleatorio <= 40) {
            // Genera una cantidad aleatoria de enemigos (entre 1 y 3)
            int cantidad = generador.nextInt(3) + 1;

            // Usamos tu generador para crear el grupo
            List<BaseDePersonaje> grupoEnemigos = GeneradorEnemigos.generarGrupoEnemigos(cantidad);

            System.out.println("\n ⚠️ ¡Cuidado, " + jugador.getNombre() + "! ¡Te han emboscado " + grupoEnemigos.size() + " enemigos!");

            iniciarCombateGrupal(jugador, grupoEnemigos);

            // 30% de probabilidad de encontrar un Cofre (41 al 70)
        } else if (eventoAleatorio <= 70) {
            System.out.println("\n 🌟 Mientras caminas, notas algo brillante a lo lejos...");
            Cofres cofreEncontrado = new Cofres();
            cofreEncontrado.saquearCofre(jugador); // Añade el botín a tu inventario

            // 30% de probabilidad de que no pase nada (71 al 100)
        } else {
            System.out.println("\n 🍃 El camino está despejado. Continúas tu aventura sin problemas.");
        }
    }

    // =======================================================================
    // 2. MOTOR DE COMBATE: Gestiona los turnos del jugador y los enemigos
    // =======================================================================
    public void iniciarCombateGrupal(BaseDePersonaje jugador, List<BaseDePersonaje> enemigos) {
        Scanner teclado = new Scanner(System.in);

        System.out.println("===================================");
        System.out.println("   ¡INICIA EL COMBATE GRUPAL!      ");
        System.out.println("===================================");

        while (jugador.getVida() > 0 && !enemigos.isEmpty()) {

            // ---------------------------------------------------------------
            // -- 1. PREPARACIÓN Y TURNO DEL JUGADOR
            // ---------------------------------------------------------------
            System.out.println("\n--- TU TURNO ---");

            // Activamos las pasivas de clase y los venenos/aturdimientos antes de movernos
            jugador.prepararInicioDeTurno();
            boolean jugadorAturdido = jugador.procesarEfectosInicioTurno();

            // Si el jugador murió por envenenamiento al inicio del turno
            if (jugador.getVida() <= 0) {
                System.out.println("💀 Has sucumbido a tus heridas pasivas...");
                break;
            }

            boolean turnoJugadorCompletado = false;

            while (!turnoJugadorCompletado && !jugadorAturdido) {
                System.out.println("Tu Vida: " + jugador.getVida() + " | Maná: " + jugador.getMana() + " | Energía: " + jugador.getEnergia());

                System.out.println("\nEnemigos vivos:");
                for (int i = 0; i < enemigos.size(); i++) {
                    System.out.println(" - " + (i + 1) + ". " + enemigos.get(i).getNombre() + " (Vida: " + enemigos.get(i).getVida() + ")");
                }

                System.out.println("\n¿Qué deseas hacer?");
                System.out.println("1. Atacar");
                System.out.println("2. Abrir Mochila");

                System.out.print("Elige una opción: ");
                int opcion = leerNumero(teclado);

                if (opcion == 1) { // --- OPCIÓN ATACAR ---
                    System.out.println("\nTus ataques:");
                    for (int i = 0; i < jugador.getListaAtaques().size(); i++) {
                        System.out.println((i + 1) + ". " + jugador.getListaAtaques().get(i).getNombre() +
                                " (Maná: " + jugador.getListaAtaques().get(i).getGastoMana() +
                                ", Energía: " + jugador.getListaAtaques().get(i).getGastoEnergia() + ")");
                    }
                    System.out.print("Elige tu ataque: ");
                    int indiceAtaque = leerNumero(teclado) - 1;

                    // ---- VALIDACIÓN NUEVA: evita gastar el turno con un ataque inexistente ----
                    if (indiceAtaque < 0 || indiceAtaque >= jugador.getListaAtaques().size()) {
                        System.out.println("Ataque inválido. Intenta de nuevo.");
                        continue; // vuelve al inicio del while sin gastar el turno
                    }

                    System.out.println("\n¿A quién deseas atacar?");
                    for (int i = 0; i < enemigos.size(); i++) {
                        System.out.println((i + 1) + ". " + enemigos.get(i).getNombre() + " (Vida: " + enemigos.get(i).getVida() + ")");
                    }
                    System.out.print("Elige tu objetivo: ");
                    int objetivoSeleccionado = leerNumero(teclado) - 1;

                    if (objetivoSeleccionado >= 0 && objetivoSeleccionado < enemigos.size()) {
                        BaseDePersonaje objetivo = enemigos.get(objetivoSeleccionado);
                        jugador.usarAtaque(indiceAtaque, objetivo); // Esto dispara las pasivas de daño automáticamente

                        // Si el enemigo muere
                        if (objetivo.getVida() <= 0) {
                            System.out.println("💀 ¡Has derrotado al " + objetivo.getNombre() + "!");
                            enemigos.remove(objetivo);
                            jugador.recibirExperiencia(30.0); // Otorga XP
                        }
                        turnoJugadorCompletado = true;
                    } else {
                        System.out.println("Objetivo inválido. Intenta de nuevo.");
                    }

                } else if (opcion == 2) { // --- OPCIÓN MOCHILA ---
                    System.out.println("\n--- MOCHILA ---");
                    if (jugador.getInventario().isEmpty()) {
                        System.out.println("¡Tu mochila está vacía! Cierras la bolsa rápidamente.");
                    } else {
                        for (int i = 0; i < jugador.getInventario().size(); i++) {
                            System.out.println((i + 1) + ". " + jugador.getInventario().get(i).getNombre());
                        }
                        int opcionCancelar = jugador.getInventario().size() + 1;
                        System.out.println(opcionCancelar + ". Cancelar y volver");

                        System.out.print("Elige la poción a usar (o cancelar): ");
                        int indicePocion = leerNumero(teclado) - 1;

                        if (indicePocion == opcionCancelar - 1) {
                            System.out.println("Cierras la mochila.");
                        } else if (indicePocion >= 0 && indicePocion < jugador.getInventario().size()) {
                            jugador.usarPocion(indicePocion);
                            turnoJugadorCompletado = true;
                        } else {
                            System.out.println("Opción inválida.");
                        }
                    }
                } else {
                    System.out.println("Opción inválida. Intenta de nuevo.");
                }
            } // Fin del while (!turnoJugadorCompletado)

            if (jugadorAturdido) {
                System.out.println("Pierdes tu turno debido al aturdimiento.");
            }

            // Validamos si ganamos antes de que ataquen los enemigos
            if (enemigos.isEmpty()) {
                System.out.println("\n🏆 ¡Has derrotado a todo el grupo de enemigos!");
                break; // Termina el combate
            }

            // ---------------------------------------------------------------
            // --- 2. TURNO DE LOS ENEMIGOS
            // ---------------------------------------------------------------
            System.out.println("\n--- TURNO DE LOS ENEMIGOS ---");

            for (int i = 0; i < enemigos.size(); i++) {
                BaseDePersonaje enemigoActual = enemigos.get(i);

                if (jugador.getVida() <= 0) break; // Si el jugador ya murió, frenamos el bucle

                System.out.println("\n[" + enemigoActual.getNombre() + " se prepara para actuar]");

                // === NUEVO: PASIVA DE ÁREA (EJ. AURA DEL DRAGÓN) ===
                enemigoActual.ejecutarPasivaDeArea(jugador);

                // Si la pasiva de área mató al jugador, salimos del combate
                if (jugador.getVida() <= 0) {
                    System.out.println("💀 No pudiste soportar el daño pasivo del enemigo...");
                    break;
                }

                // Los enemigos también sufren venenos y usan pasivas al inicio de su turno
                enemigoActual.prepararInicioDeTurno();
                boolean enemigoAturdido = enemigoActual.procesarEfectosInicioTurno();

                // Si el enemigo muere por veneno antes de atacar
                if (enemigoActual.getVida() <= 0) {
                    System.out.println("💀 El " + enemigoActual.getNombre() + " ha muerto por los efectos continuos.");
                    enemigos.remove(i);
                    jugador.recibirExperiencia(30.0);
                    i--; // Ajustamos el índice porque eliminamos un monstruo de la lista
                    continue; // Pasa al siguiente enemigo
                }

                if (!enemigoAturdido) {
                    // LLAMADA A TU INTELIGENCIA ARTIFICIAL
                    AccionCombate decision = IAEnemigo.decidirAccion(enemigoActual, jugador);

                    switch (decision) {
                        case PANIQUEARSE:
                            System.out.println("😨 El " + enemigoActual.getNombre() + " está aterrorizado y pierde el turno.");
                            break;

                        case CURARSE:
                            if (!enemigoActual.getInventario().isEmpty()) {
                                System.out.println("🧪 El " + enemigoActual.getNombre() + " se cura.");
                                enemigoActual.usarPocion(0);
                            } else {
                                enemigoActual.usarAtaque(0, jugador); // Falla en curarse, ataca normal
                            }
                            break;

                        case ATAQUE_ESPECIAL:
                            if (enemigoActual.getListaAtaques().size() > 1) {
                                enemigoActual.usarAtaque(1, jugador); // Usa el segundo ataque
                            } else {
                                enemigoActual.usarAtaque(0, jugador);
                            }
                            break;

                        case ATAQUE_BASICO:
                        default:
                            enemigoActual.usarAtaque(0, jugador); // Usa el primer ataque
                            break;
                    }
                } else {
                    System.out.println("El " + enemigoActual.getNombre() + " está aturdido y no puede moverse.");
                }
            } // Fin del turno de los enemigos

            // Comprobación de muerte del jugador al final de la ronda
            if (jugador.getVida() <= 0) {
                System.out.println("\n💀 Has caído en batalla... FIN DEL JUEGO.");
                break;
            }
        }
    }
}