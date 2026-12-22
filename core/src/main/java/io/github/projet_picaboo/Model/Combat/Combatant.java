package io.github.projet_picaboo.Model.Combat;

//represente quelque chose qui peux combattre
public abstract class Combatant {

    private final String nom;
    private final int pvMax;
    private final int attaque;
    private int pv; //change pendant le combat
    private boolean defending; // boolean si le joueur defend ce tour la ou non

    public Combatant(String nom, int pvMax, int attaque) {
        this.nom = nom;
        this.pvMax = pvMax;
        this.attaque = attaque;
        this.pv = pvMax; //le combat commence avec tous les PV
    }

    /**
     * retire des pv sans descendre en dessous de 0
     * @param degats nombre de degats a enlever au combatant
     */
    public void takeDamage(int degats) {
        if (defending) {
            degats = degats / 2;
        }
        pv = Math.max(0, pv - degats);
    }

    /** Active ou désactive la défense. */
    public void setDefending(boolean defending) {
        this.defending = defending;
    }

    /** @return vrai si le combattant se défend */
    public boolean isDefending() {
        return defending;
    }

    /**
     * redonne des p sans depasser maxpv
     * @param soin nombre de points de vie a rendre au combatant
     */
    public void heal(int soin) {
        pv = Math.min(pvMax, pv + soin);
    }

    /**
     * @return true si la vie est a zero (mort) sinon false
     */
    public boolean isKO() {
        return pv == 0;
    }

    /*
    getters
     */
    public String getNom() { return nom; }
    public int getPv() { return pv; }
    public int getPvMax() { return pvMax; }
    public int getAttaque() { return attaque; }
}
