package Personajes;

import Objetos.EscudosYArmaduras;
import Personajes.XP;
import Objetos.Arma;
import Objetos.Pocion;
import java.util.ArrayList;
import java.util.List;

public abstract class BaseDePersonaje {

    private final String nombre;
    private double vida;
    private double damageMagic;
    private double damageFisic;
    private double defFisica;
    private double defMagic;
    private double mana;
    private double energia;
    private double vidaMax;
    private double manaMax;
    private double energiaMax;
    private final List<Ataque> listaAtaques;
    private final List<Pocion> inventario;
    private Arma armaEquipada;
    private EscudosYArmaduras escudoOArmaduraEquipada;
    private int puntosDeExperiencia;
    public XP sistemaExperiencia;
    private final List<Efecto> listaEfectos;


    public BaseDePersonaje(String nombre, double vida, double defMagic, double defFisica, double damageMagic, double damageFisic, double mana, double energia) {
        this.nombre = nombre;
        this.vida = vida;
        this.defMagic = defMagic;
        this.defFisica = defFisica;
        this.damageMagic = damageMagic;
        this.damageFisic = damageFisic;
        this.mana = mana;
        this.energia = energia;
        this.vidaMax = vida;
        this.manaMax = mana;
        this.energiaMax = energia;
        this.sistemaExperiencia = new XP(100.0);

        this.listaAtaques = new ArrayList<>();
        this.inventario = new ArrayList<>();
        this.listaEfectos = new ArrayList<>();
    }

    public void recibirExperiencia(double cantidadObtenida) {
        // Guardamos en qué nivel estamos antes de sumar la XP
        int nivelAntes = this.sistemaExperiencia.nivel;

        // Le pasamos la XP al motor que creaste
        this.sistemaExperiencia.ganarXp(cantidadObtenida);

        // Si el nivel de ahora es mayor al de antes, ¡subimos de nivel!
        if (this.sistemaExperiencia.nivel > nivelAntes) {
            aplicarMejorasDeNivel();
        }
    }

    private void aplicarMejorasDeNivel() {
        this.vidaMax += 20;
        this.manaMax += 10;

        this.vida = this.vidaMax;
        this.mana = this.manaMax;
        this.energia = this.energiaMax;

        System.out.println("💪 ¡Tus estadísticas han aumentado y tu salud se ha restaurado por completo!");
    }

    public void aprenderAtaque(Ataque nuevoAtaque) {
        this.listaAtaques.add(nuevoAtaque);
    }

    public void recibirDamageMagic(double danoEntrante) {
        // 1. Pasiva al recibir daño mágico
        double danoFiltrado = evaluarPasivaAlRecibirDano(danoEntrante, TipoDano.MAGICO);
        if (danoFiltrado <= 0) return; // Si la pasiva esquivó o anuló todo el daño

        // 2. Calcular defensa total (Base + Armadura/Escudo)
        double defensaTotal = this.defMagic;
        if (this.escudoOArmaduraEquipada != null) {
            defensaTotal += this.escudoOArmaduraEquipada.getBonoDefMagico();
        }

        // 3. Reducción porcentual basada en la Defensa Mágica Total
        double multiplicadorMitigacion = 100.0 / (100.0 + defensaTotal);
        double danoReal = danoFiltrado * multiplicadorMitigacion;

        // Redondeamos a un decimal para que la consola se vea más limpia
        danoReal = Math.round(danoReal * 10.0) / 10.0;

        // 4. Aplicar daño a la vida
        this.vida -= danoReal;
        if (this.vida < 0) this.vida = 0;

        System.out.println("🛡️ " + this.nombre + " mitiga parte del impacto mágico y recibe " + danoReal + " de daño. Vida restante: " + this.vida);
    }

    public void recibirDamageFisico(double danoEntrante) {
        // 1. Pasiva al recibir daño físico
        double danoFiltrado = evaluarPasivaAlRecibirDano(danoEntrante, TipoDano.FISICO);
        if (danoFiltrado <= 0) return;

        // 2. Calcular defensa total (Base + Armadura/Escudo)
        double defensaTotal = this.defFisica;
        if (this.escudoOArmaduraEquipada != null) {
            defensaTotal += this.escudoOArmaduraEquipada.getBonoDefFisico();
        }

        // 3. Reducción porcentual basada en la Defensa Física Total
        double multiplicadorMitigacion = 100.0 / (100.0 + defensaTotal);
        double danoReal = danoFiltrado * multiplicadorMitigacion;

        danoReal = Math.round(danoReal * 10.0) / 10.0;

        // 4. Aplicar daño a la vida
        this.vida -= danoReal;
        if (this.vida < 0) this.vida = 0;

        System.out.println("🛡️ " + this.nombre + " mitiga el golpe y recibe " + danoReal + " de daño físico. Vida restante: " + this.vida);
    }

    public void usarAtaque(int indiceAtaque, BaseDePersonaje objetivo) {

        // ---- Evita que el juego se caiga si el índice no existe ----
        if (indiceAtaque < 0 || indiceAtaque >= this.listaAtaques.size()) {
            System.out.println("Ese ataque no existe.");
            return;
        }

        Ataque ataqueElegido = this.listaAtaques.get(indiceAtaque);
        System.out.println("\n ¡" + this.nombre + " usa " + ataqueElegido.getNombre() + "!");

        if (this.mana >= ataqueElegido.getGastoMana() && this.energia >= ataqueElegido.getGastoEnergia()) {

            this.mana -= ataqueElegido.getGastoMana();
            this.energia -= ataqueElegido.getGastoEnergia();

            // ----------------- ATAQUE MÁGICO -----------------
            if (ataqueElegido.getTipo() == TipoDano.MAGICO) {

                double danoTotal = this.damageMagic + ataqueElegido.getPoder();

                if (this.armaEquipada != null) {
                    danoTotal += this.armaEquipada.getBonoDanoMagico();
                }

                danoTotal = evaluarPasivaAlAtacar(danoTotal);
                objetivo.recibirDamageMagic(danoTotal);

                // ----------------- ATAQUE FÍSICO -----------------
            } else if (ataqueElegido.getTipo() == TipoDano.FISICO) {

                double danoTotal = this.damageFisic + ataqueElegido.getPoder();

                if (this.armaEquipada != null) {
                    danoTotal += this.armaEquipada.getBonoDanoFisico();
                }

                danoTotal = evaluarPasivaAlAtacar(danoTotal);
                objetivo.recibirDamageFisico(danoTotal);
            }

        } else if (this.mana < ataqueElegido.getGastoMana()) {
            System.out.println(this.nombre + " falló al hacer su ataque, no le queda Maná");
        } else if (this.energia < ataqueElegido.getGastoEnergia()) {
            System.out.println(this.nombre + " falló su ataque, se ha quedado sin energía");
        }
    }

    public void aplicarEfecto(Efecto nuevoEfecto) {
        this.listaEfectos.add(nuevoEfecto);
        System.out.println("⚠️ ¡" + this.getNombre() + " ahora sufre de [" + nuevoEfecto.getNombre() + "] durante " + nuevoEfecto.getDuracionTurnos() + " turnos!");
    }

    public boolean procesarEfectosInicioTurno() {
        boolean estaAturdido = false;
        List<Efecto> efectosFinalizados = new ArrayList<>();

        for (Efecto efecto : this.listaEfectos) {

            switch (efecto.getTipo()) {
                case VENENO -> {
                    double nuevaVida = this.getVida() - efecto.getPotencia();
                    this.setVida(Math.max(0, nuevaVida));
                    System.out.println("🧪 💥 ¡" + this.getNombre() + " sufre " + efecto.getPotencia() + " de daño por veneno! (Vida: " + this.getVida() + ")");
                }
                case ATURDIMIENTO -> {
                    estaAturdido = true;
                    System.out.println("💫 ¡" + this.getNombre() + " está aturdido y no podrá actuar este turno!");
                }
                default -> { } // ESCUDO y DEBILIDAD todavía no hacen nada aquí
            }

            // Reducimos el contador de turnos del efecto
            efecto.reducirDuracion();
            if (efecto.getDuracionTurnos() <= 0) {
                efectosFinalizados.add(efecto);
            }
        }

        // Limpiamos los efectos que ya expiraron
        for (Efecto exp : efectosFinalizados) {
            this.listaEfectos.remove(exp);
            System.out.println("✨ El efecto [" + exp.getNombre() + "] ha terminado en " + this.getNombre() + ".");
        }

        return estaAturdido; // Devuelve true si el personaje pierde su turno por aturdimiento
    }

    public void equiparArma(Arma nuevaArma) {
        this.armaEquipada = nuevaArma;
        System.out.println(this.nombre + " se ha equipado " + nuevaArma.getNombre() + "!");
        System.out.println("   " + nuevaArma.getDescripcion());
    }

    public void equiparArmaduraOEscudo(EscudosYArmaduras nuevaAoE) {
        this.escudoOArmaduraEquipada = nuevaAoE;
        System.out.println(this.nombre + " se ha equipado " + nuevaAoE.getNombre() + "!");
        System.out.println("   " + nuevaAoE.getDescripcion());
    }

    public void recogerPocion(Pocion nuevaPocion) {
        this.inventario.add(nuevaPocion);
        System.out.println(this.nombre + " ha guardado " + nuevaPocion.getNombre() + " en su mochila.");
    }

    public void recuperarVida(double cantidad) {
        this.vida += cantidad;
        if (this.vida > this.vidaMax) this.vida = this.vidaMax;
        System.out.println(this.nombre + " recupera vida. Actual: " + this.vida + "/" + this.vidaMax);
    }

    public void recuperarMana(double cantidad) {
        this.mana += cantidad;
        if (this.mana > this.manaMax) this.mana = this.manaMax;
        System.out.println(this.nombre + " recupera Maná. Actual: " + this.mana + "/" + this.manaMax);
    }

    public void recuperarEnergia(double cantidad) {
        this.energia += cantidad;
        if (this.energia > this.energiaMax) this.energia = this.energiaMax;
        System.out.println(this.nombre + " recupera Energía. Actual: " + this.energia + "/" + this.energiaMax);
    }

    public void usarPocion(int indicePocion) {
        if (indicePocion >= 0 && indicePocion < this.inventario.size()) {
            Pocion pocionElegida = this.inventario.get(indicePocion);
            pocionElegida.aplicarEfecto(this);
            this.inventario.remove(indicePocion);
        } else {
            System.out.println("No tienes ninguna poción en ese bolsillo.");
        }
    }

    // ==================== GANCHOS PARA PASIVAS ====================

    // Modifica el daño de ataque antes de enviarlo
    protected double evaluarPasivaAlAtacar(double danoCalculado) {
        return danoCalculado;
    }

    // Modifica el daño recibido (físico o mágico)
    protected double evaluarPasivaAlRecibirDano(double danoEntrante, TipoDano tipoDano) {
        return danoEntrante;
    }

    // Ejecuta efectos automáticos al arrancar el turno (ej. regenerar maná)
    protected void evaluarPasivaInicioTurno() {
        // Vacío por defecto
    }

    public void ejecutarPasivaDeArea(BaseDePersonaje objetivo) {
        // Por defecto no hace nada.
        // Solo los personajes especiales (como el Dragón) sobreescribirán esto.
    }

    // Método central que invoca Pelear.java al inicio del turno
    public void prepararInicioDeTurno() {
        this.evaluarPasivaInicioTurno();
    }

    public String getNombre() { return nombre; }

    public double getVida() { return vida; }
    public void setVida(double vida) { this.vida = vida; }

    public double getDamageMagic() { return damageMagic; }
    public void setDamageMagic(double damageMagic) { this.damageMagic = damageMagic; }

    public double getDamageFisic() { return damageFisic; }
    public void setDamageFisic(double damageFisic) { this.damageFisic = damageFisic; }

    public double getDefFisica() { return defFisica; }
    public void setDefFisica(double defFisica) { this.defFisica = defFisica; }

    public double getDefMagic() { return defMagic; }
    public void setDefMagic(double defMagic) { this.defMagic = defMagic; }

    public List<Ataque> getListaAtaques() { return listaAtaques; }

    public double getMana() { return mana; }
    public double getManaMax() { return manaMax; }

    public double getEnergia() { return energia; }
    public double getEnergiaMax() { return energiaMax; }

    public List<Pocion> getInventario() { return inventario; }

    public double getVidaMax() { return vidaMax; }
    public void setVidaMax(double vidaMax) { this.vidaMax = vidaMax; }
}