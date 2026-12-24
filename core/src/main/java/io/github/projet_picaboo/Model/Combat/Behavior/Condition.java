package io.github.projet_picaboo.Model.Combat.Behavior;

import io.github.projet_picaboo.Model.Combat.Combatant;

/**
 * Une condition qui doit être vraie pour qu'un monstre puisse choisir une action
 * (ex. "mes PV sont sous 30 %"). Les méthodes static créent chaque sorte de condition.
 *
 * @author Raphaël FLEURY-DENAIX
 */
public interface Condition {

    /**
     * @param moi le monstre qui choisit
     * @param cible le combattant en face
     * @return vrai si la condition est remplie
     */
    boolean estVraie(Combatant moi, Combatant cible);

    /** Vraie si le monstre a ce pourcentage de PV ou moins (0.3 = 30 %). */
    static Condition pvSous(float pourcentage) {
        return (moi, cible) -> moi.getPv() <= moi.getPvMax() * pourcentage;
    }

    /** Vraie si la cible a ce pourcentage de PV ou moins. */
    static Condition pvCibleSous(float pourcentage) {
        return (moi, cible) -> cible.getPv() <= cible.getPvMax() * pourcentage;
    }

    /** Vraie si le monstre a au moins cette énergie. */
    static Condition energieAuMoins(int energie) {
        return (moi, cible) -> moi.getEnergie() >= energie;
    }

    /** Vraie si la cible n'a pas ce statut (pour ne pas reposer un poison déjà là). */
    static Condition cibleSansStatut(String nom) {
        return (moi, cible) -> !cible.hasStatus(nom);
    }

    /** Vraie si le monstre n'a pas ce statut (pour ne pas relancer sa propre régénération). */
    static Condition moiSansStatut(String nom) {
        return (moi, cible) -> !moi.hasStatus(nom);
    }
}
