package io.github.projet_picaboo.Model.Combat.Behavior;

import io.github.projet_picaboo.Model.Combat.CombatAction;
import io.github.projet_picaboo.Model.Combat.Combatant;

import java.util.List;

/**
 * Une action que le monstre peut choisir, avec son poids (sa chance d'être tirée)
 * et les conditions qui doivent être vraies pour qu'elle soit proposée.
 *
 * @author Raphaël FLEURY-DENAIX
 */
public class BehaviorChoice {

    private final CombatAction action;
    private final int poids;
    private final List<Condition> conditions;

    public BehaviorChoice(CombatAction action, int poids, List<Condition> conditions) {
        this.action = action;
        this.poids = poids;
        this.conditions = conditions;
    }

    /** @return vrai si le monstre a assez d'énergie et que toutes les conditions sont vraies */
    public boolean estPossible(Combatant moi, Combatant cible) {
        if (!moi.hasEnergy(action.getEnergyCost())) {
            return false;
        }
        for (Condition condition : conditions) {
            if (!condition.estVraie(moi, cible)) {
                return false;
            }
        }
        return true;
    }

    public CombatAction getAction() { return action; }
    public int getPoids() { return poids; }
}
