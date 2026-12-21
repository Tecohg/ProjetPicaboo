
package io.github.projet_picaboo.Model.Entity;

public class Piece extends Entity {
    //variables
    private int valeur;
    private boolean ramassee;

    //constructeur
    public Piece(float x, float y, int valeur) {
        super(x, y);
        this.valeur = valeur;
        this.ramassee = false;
    }


    //getters
    public int getValeur() {
        return valeur;
    }

    //verifie si la piece à déja été ramassée j'imagine -Raph
    public boolean isRamassee() {
        return ramassee;
    }

    //setter
    public void ramasser() {
        ramassee = true;
    }

    @Override
    public void update(float delta) {
    }
}
