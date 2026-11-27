import Datos.BaseDeDatos;

import java.nio.file.Path;
import java.util.List;

/** Ejemplo de uso: crea una partida, juega un poco, guarda y vuelve a cargar. */
public class Main {
    public static void main(String[] args) throws Exception {
        try (BaseDeDatos db = new BaseDeDatos("partidas.db")) {
            db.crearTablas(Path.of("schema.sql"));

            // --- Nueva partida ---
            long partida = db.nuevaPartida("Slot 1");
            long heroe = db.crearPersonaje(partida, "Aria", 100, 50, 80);
            long mago  = db.crearPersonaje(partida, "Thorn", 70, 120, 60);

            long pocion = db.registrarObjeto("Poción de vida", "pocion", "Recupera 30 de vida");
            long espada = db.registrarObjeto("Espada de hierro", "arma", "Daño +5");

            db.agregarObjeto(heroe, pocion, 3);
            db.agregarObjeto(heroe, espada, 1);
            db.agregarObjeto(heroe, pocion, 2);   // ahora tiene 5 pociones

            // --- Pasa algo en el juego: combate y uso de una poción ---
            db.quitarObjeto(heroe, pocion, 1);
            db.marcarEvento(partida, "jefe_bosque_derrotado");

            List<BaseDeDatos.Personaje> grupo = db.personajesDePartida(partida);
            var aria  = grupo.get(0);
            var thorn = grupo.get(1);
            grupo = List.of(
                    new BaseDeDatos.Personaje(aria.id(), aria.nombre(), 65, aria.vidaMax(),
                            aria.mana(), aria.manaMax(), 40, aria.energiaMax()),
                    new BaseDeDatos.Personaje(thorn.id(), thorn.nombre(), thorn.vida(), thorn.vidaMax(),
                            30, thorn.manaMax(), thorn.energia(), thorn.energiaMax()));

            // --- Guardar ---
            db.guardarTodo(partida, 2, "camino_a_la_ciudad", grupo);

            // --- Cargar (lo que harías en la pantalla de "Continuar") ---
            var progreso = db.cargarProgreso(partida);
            System.out.println("Capítulo " + progreso.capitulo() + " - " + progreso.mision()
                    + " (guardado: " + progreso.ultimoGuardado() + ")");
            System.out.println("¿Jefe del bosque derrotado? " + db.eventoOcurrido(partida, "jefe_bosque_derrotado"));

            for (var p : db.personajesDePartida(partida)) {
                System.out.printf("%s  Vida %d/%d  Maná %d/%d  Energía %d/%d%n",
                        p.nombre(), p.vida(), p.vidaMax(), p.mana(), p.manaMax(), p.energia(), p.energiaMax());
                for (var item : db.verMochila(p.id())) {
                    System.out.println("   - " + item.nombre() + " x" + item.cantidad());
                }
            }
        }
    }

}

