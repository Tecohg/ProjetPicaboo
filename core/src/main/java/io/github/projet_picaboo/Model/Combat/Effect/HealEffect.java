package io.github.projet_picaboo.Model.Combat.Effect;

import io.github.projet_picaboo.Model.Combat.Combatant;

/** Soin immédiat : l'utilisateur récupère des PV. */
public class HealEffect implements Effect {

    private final int soin;

    public HealEffect(int soin) {
        this.soin = soin;
    }

    @Override
    public String apply(Combatant user, Combatant target) {
        return "+" + user.heal(soin) + " PV";
    }
}
