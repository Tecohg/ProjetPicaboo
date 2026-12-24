package io.github.projet_picaboo.Model.Combat.Effect;

import io.github.projet_picaboo.Model.Combat.Combatant;

/** Dégâts : la cible perd l'attaque de l'utilisateur multipliée par une puissance. */
public class DamageEffect implements Effect {

    private final float puissance;

    public DamageEffect(float puissance) {
        this.puissance = puissance;
    }

    @Override
    public String apply(Combatant user, Combatant target) {
        int subis = target.takeDamage(Math.round(user.getAttaque() * puissance));
        return subis + " degats";
    }
}
