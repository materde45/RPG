package Personajes;

import Objetos.Arma;

public class Vaquero extends BaseDePersonaje{
    public Vaquero(){
        super("Vaquero",200,100,200,50,100,0,200);

        this.equiparArma(new Arma("Revolver Magico",1,1,"Un Revolver que Destella Magia Por su piedra de Erythralis"));

        this.aprenderAtaque(new Ataque("Tiro Certero",150,"Magico",0,70));
        this.aprenderAtaque(new Ataque("Disparo Doble",100,"Magico",0,100));
    }
}
