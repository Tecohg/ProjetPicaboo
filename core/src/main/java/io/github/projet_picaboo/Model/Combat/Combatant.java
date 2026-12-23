package io.github.projet_picaboo.Model.Combat;

//represente quelque chose qui peux combattre
public abstract class Combatant {

    private final String nom;
    private final int pvMax;
    private final int attaque;
    private int pv; //change pendant le combat
    private final int energieMax;

    private int energie; //comence a 0 au debut de chaques combats
    private boolean defending; // boolean si le joueur defend ce tour la ou non


    public Combatant(String nom, int pvMax,int attaque, int energieMax) {
        this.nom = nom;
        this.pvMax = pvMax;
        this.energieMax= energieMax;
        this.attaque = attaque;
        this.pv = pvMax; //le combat commence avec tous les PV
        this.energie=0;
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

    /** Ajoute de l'énergie, sans dépasser le maximum. */
    public void gainEnergy(int quantite) {
        energie = Math.min(energieMax, energie + quantite);
    }

    /** Retire de l'énergie, sans descendre sous 0. */
    public void spendEnergy(int quantite) {
        energie = Math.max(0, energie - quantite);
    }

    /** @return vrai si le combattant a assez d'énergie pour payer ce coût */
    public boolean hasEnergy(int cout) {
        return energie >= cout;
    }

    /**
     * verifie si un combatant a zero de vie
     * @return true si la vie est a zero, false sinon
     */
    public boolean isKO() {
        return pv == 0;
    }

    /** Prépare un nouveau combat : l'énergie repart de 0 et la défense est retirée. */
    public void debutCombat() {
        energie = 0;
        defending = false;
    }
    /*
    getters
     */
    public String getNom() { return nom; }
    public int getPv() { return pv; }
    public int getPvMax() { return pvMax; }
    public int getAttaque() { return attaque; }

    public int getEnergie() { return energie; }
    public int getEnergieMax() { return energieMax; }
}
