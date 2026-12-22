package io.github.projet_picaboo.Model.Combat;

//represente quelque chose qui peux combattre
public abstract class Combatant {

    private final String nom;
    private final int pvMax;
    private final int attaque;
    private int pv; //change pendant le combat

    public Combatant(String nom, int pvMax, int attaque) {
        this.nom = nom;
        this.pvMax = pvMax;
        this.attaque = attaque;
        this.pv = pvMax; //le combat commence avec tous les PV
    }

    //retire de la vie
    public void takeDamage(int degats) {
        pv = Math.max(0, pv - degats);
    }

    //donne des points de vies
    public void heal(int soin) {
        pv = Math.min(pvMax, pv + soin);
    }

    //combatant mort ou non
    public boolean isKO() {
        return pv == 0;
    }

    public String getNom() { return nom; }
    public int getPv() { return pv; }
    public int getPvMax() { return pvMax; }
    public int getAttaque() { return attaque; }
}
