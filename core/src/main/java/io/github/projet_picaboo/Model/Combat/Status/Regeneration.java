package io.github.projet_picaboo.Model.Combat.Status;

import io.github.projet_picaboo.Model.Combat.Combatant;

/** Régénération : le porteur récupère des PV au début de chacun de ses tours. */
public class Regeneration extends StatusEffect {

    private final int soin;

    public Regeneration(int soin, int duree) {
        super("Regeneration", duree);
        this.soin = soin;
    }

    @Override
    public String auDebutDuTour(Combatant porteur) {
        int rendus = porteur.heal(soin);
        return porteur.getNom() + " recupere " + rendus + " PV (regeneration)";
    }

    @Override
    public StatusEffect copie() {
        return new Regeneration(soin, getToursRestants());
    }
}
