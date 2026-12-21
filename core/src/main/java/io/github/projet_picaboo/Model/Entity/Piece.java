
package io.github.projet_picaboo.Model.Entity;

public class Piece extends Entity {

    private int valeur;
    private boolean ramassee;

    public Piece(float x, float y, int valeur) {
        super(x, y);
        this.valeur = valeur;
        this.ramassee = false;
    }

    public int getValeur() {
        return valeur;
    }

    public boolean isRamassee() {
        return ramassee;
    }

    public void ramasser() {
        ramassee = true;
    }

    @Override
    public void update(float delta) {
    }
}
