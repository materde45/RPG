package Motor;


import Objetos.Pocion;
import Personajes.BaseDePersonaje;

import java.awt.*;

public class IAEnemigo {

    public static AccionCombate decidirAccion(BaseDePersonaje enemigo, BaseDePersonaje jugador) {
        // Acceso directo a tu objeto sistemaExperiencia
        int diferenciaNivel = enemigo.sistemaExperiencia.nivel - jugador.sistemaExperiencia.nivel;

        // Uso de getVida() y getVidaMax()
        double porcentajeVidaEnemigo = enemigo.getVida() / enemigo.getVidaMax();
        double porcentajeVidaJugador = jugador.getVida() / jugador.getVidaMax();

        // CASO 1: Enemigo muy inferior (-10 niveles)
        if (diferenciaNivel <= -10) {
            int rng = (int) (Math.random() * 100);
            if (rng < 25) return AccionCombate.PANIQUEARSE;
            return AccionCombate.ATAQUE_BASICO;
        }

        // CASO 2: Enemigo muy superior (+10 niveles)
        if (diferenciaNivel >= 10) {
            if (porcentajeVidaJugador <= 0.30 && enemigo.getMana() >= 20) {
                return AccionCombate.ATAQUE_ESPECIAL;
            }
            // Verifica si su inventario no está vacío
            if (porcentajeVidaEnemigo <= 0.25 && !enemigo.getInventario().isEmpty()) {
                return AccionCombate.CURARSE;
            }
            return AccionCombate.ATAQUE_ESPECIAL;
        }

        // CASO 3: Duelo Equilibrado
        if (porcentajeVidaEnemigo < 0.30 && !enemigo.getInventario().isEmpty()) {
            return AccionCombate.CURARSE;
        }

        return (Math.random() > 0.4 && enemigo.getMana() >= 15)
                ? AccionCombate.ATAQUE_ESPECIAL
                : AccionCombate.ATAQUE_BASICO;
    }
    public void LeerAtaques(BaseDePersonaje jugador){
        for (int i = 0; i < jugador.getListaAtaques().size(); i++) {


            String nombreAtaque = jugador.getListaAtaques().get(i).getNombre();
            double costoMana = jugador.getListaAtaques().get(i).getGastoMana();
            double costoEnergia = jugador.getListaAtaques().get(i).getGastoEnergia();
            double costoDano = jugador.getListaAtaques().get(i).getPoder();

        }
    }
}