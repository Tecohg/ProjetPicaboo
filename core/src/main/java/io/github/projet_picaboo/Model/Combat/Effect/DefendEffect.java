package io.github.projet_picaboo.Model.Combat.Effect;

import io.github.projet_picaboo.Model.Combat.Combatant;

/** Défense : l'utilisateur subit deux fois moins de dégâts jusqu'à sa prochaine action. */
public class DefendEffect implements Effect {

    @Override
    public String apply(Combatant user, Combatant target) {
        user.setDefending(true);
        return "se protege";
    }
}
