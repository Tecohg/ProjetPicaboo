package io.github.projet_picaboo.Model.Combat;

/** Le joueur pendant un combat. Ses stats viennent de data/hero.json. */
public class Hero extends Combatant {

    private final int puissanceSoin; //PV rendus par l'action "Se soigner"

    public Hero(String nom, int pvMax, int attaque, int puissanceSoin) {
        super(nom, pvMax, attaque);
        this.puissanceSoin = puissanceSoin;
    }

    /** @return les PV rendus par un soin */
    public int getPuissanceSoin() {
        return puissanceSoin;
    }
}
