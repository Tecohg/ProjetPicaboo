package io.github.projet_picaboo.Model.Combat.Effect;

import io.github.projet_picaboo.Model.Combat.Combatant;

/**
 * Retire un statut (ex. "Poison" pour un antidote), sur soi par défaut.
 * Utilisé sur l'ennemi, il peut aussi lui enlever un bonus, comme sa Peau de fer.
 *
 * @author Raphaël FLEURY-DENAIX
 */
public class CleanseEffect implements Effect {

    private final String statut; //le début du nom du statut à retirer
    private final boolean surSoi;

    public CleanseEffect(String statut, boolean surSoi) {
        this.statut = statut;
        this.surSoi = surSoi;
    }

    @Override
    public String apply(Combatant user, Combatant target) {
        Combatant cible = surSoi ? user : target;
        if (cible.retirerStatut(statut)) {
            return statut + " retire de " + cible.getNom();
        }
        return "aucun effet";
    }
}
