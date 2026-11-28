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

    public void recibirDano(double danoEntrante, TipoDano tipo) {
        // 1. Pasiva al recibir daño
        double danoFiltrado = evaluarPasivaAlRecibirDano(danoEntrante, tipo);
        if (danoFiltrado <= 0) return;

        // 2. Defensa según el tipo de daño
        double defensaTotal;
        if (tipo == TipoDano.MAGICO) {
            defensaTotal = this.defMagic;
            if (this.escudoOArmaduraEquipada != null) {
                defensaTotal += this.escudoOArmaduraEquipada.getBonoDefMagico();
            }
        } else {
            defensaTotal = this.defFisica;
            if (this.escudoOArmaduraEquipada != null) {
                defensaTotal += this.escudoOArmaduraEquipada.getBonoDefFisico();
            }
        }

        // 3. Mitigación (ahora la fórmula existe en un solo lugar)
        double danoReal = danoFiltrado * (100.0 / (100.0 + defensaTotal));
        danoReal = Math.round(danoReal * 10.0) / 10.0;

        // 4. Aplicar daño
        setVida(this.vida - danoReal);

        String tipoTexto = (tipo == TipoDano.MAGICO) ? "mágico" : "físico";
        System.out.println("🛡️ " + this.nombre + " recibe " + danoReal + " de daño " + tipoTexto
                + ". Vida restante: " + this.vida);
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

            TipoDano tipo = ataqueElegido.getTipo();

            // Daño base: poder del ataque + daño del personaje según el tipo
            double danoTotal = ataqueElegido.getPoder()
                    + (tipo == TipoDano.MAGICO ? this.damageMagic : this.damageFisic);

            // Bono del arma según el tipo
            if (this.armaEquipada != null) {
                danoTotal += (tipo == TipoDano.MAGICO)
                        ? this.armaEquipada.getBonoDanoMagico()
                        : this.armaEquipada.getBonoDanoFisico();
            }

            // Pasiva al atacar (Enano, Vaquero...)
            danoTotal = evaluarPasivaAlAtacar(danoTotal);

            double debilidad = potenciaDeEfecto(TipoEfecto.DEBILIDAD);
            if (debilidad > 0) {
                danoTotal = danoTotal * (1 - debilidad);
                System.out.println("😩 " + this.nombre + " está debilitado: su golpe pierde un "
                        + Math.round(debilidad * 100) + "% de fuerza.");
            }

            objetivo.recibirDano(danoTotal, tipo);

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

    public double potenciaDeEfecto(TipoEfecto tipo) {
        return this.listaEfectos.stream()
                .filter(efecto -> efecto.getTipo() == tipo)
                .mapToDouble(Efecto::getPotencia)
                .max()
                .orElse(0);
    }

    public void quitarEfectos(TipoEfecto tipo) {
        boolean habiaAlguno = this.listaEfectos.removeIf(efecto -> efecto.getTipo() == tipo);

        if (habiaAlguno) {
            System.out.println("✨ " + this.nombre + " se ha curado de " + tipo + ".");
        } else {
            System.out.println(this.nombre + " no tenía ningún efecto de " + tipo + ".");
        }
    }

    public boolean procesarEfectosInicioTurno() {
        boolean estaAturdido = false;

        // 1. Primero quitamos los efectos que ya se agotaron en el turno anterior
        this.listaEfectos.removeIf(efecto -> {
            if (efecto.getDuracionTurnos() <= 0) {
                System.out.println("✨ El efecto [" + efecto.getNombre() + "] ha terminado en " + this.nombre + ".");
                return true;
            }
            return false;
        });

        // 2. Aplicamos los efectos que siguen activos y gastamos un turno de cada uno
        for (Efecto efecto : this.listaEfectos) {

            switch (efecto.getTipo()) {
                case VENENO -> {
                    this.setVida(Math.max(0, this.getVida() - efecto.getPotencia()));
                    System.out.println("🧪 💥 ¡" + this.getNombre() + " sufre " + efecto.getPotencia() + " de daño por veneno! (Vida: " + this.getVida() + ")");
                }
                case ATURDIMIENTO -> {
                    estaAturdido = true;
                    System.out.println("💫 ¡" + this.getNombre() + " está aturdido y no podrá actuar este turno!");
                }
                default -> { } // DEBILIDAD se aplica al atacar; ESCUDO todavía no hace nada
            }

            efecto.reducirDuracion();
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
        setVida(this.vida + cantidad);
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
    public void setVida(double nuevaVida) {
        if (nuevaVida < 0) {
            this.vida = 0;
        } else if (nuevaVida > this.vidaMax) {
            this.vida = vidaMax;
        } else {
            this.vida = nuevaVida;
        }
    }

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