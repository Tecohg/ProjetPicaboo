package io.github.projet_picaboo.Model.Combat.Effect;

import io.github.projet_picaboo.Model.Combat.Combatant;

/** Rend de l'énergie à l'utilisateur, sans dépasser son maximum. */
public class EnergyEffect implements Effect {

    private final int quantite;

    public EnergyEffect(int quantite) {
        this.quantite = quantite;
    }

    @Override
    public String apply(Combatant user, Combatant target) {
        int avant = user.getEnergie();
        user.gainEnergy(quantite);
        return "+" + (user.getEnergie() - avant) + " EN";
    }
}
