package Personajes;

public class XP {
    double experienciaActual;
    double maxExperiencia;
    double num1;
    int nivel;

    public XP(double maxExperienciaInicial) {
        this.nivel = 1;
        this.experienciaActual = 0;
        this.maxExperiencia = maxExperienciaInicial;
    }

    public void ganarXp(double cantidad) {
        this.experienciaActual += cantidad;
        System.out.println("✨ Has ganado " + cantidad + " de XP.");

        while (this.experienciaActual >= this.maxExperiencia) {
            subirDeNivel();
        }
    }

    private void subirDeNivel() {
        this.nivel++;
        num1 += 30;
        this.experienciaActual -= this.maxExperiencia;

        this.maxExperiencia += num1;

        System.out.println("🎉 ¡Subiste al Nivel " + this.nivel + "!");
        System.out.println("   Próximo nivel requiere: " + this.maxExperiencia + " XP.");
    }
}
