package io.github.projet_picaboo.Model.Combat.Status;

import io.github.projet_picaboo.Model.Combat.Combatant;

/** Poison : le porteur perd des PV au début de chacun de ses tours, sans que la défense le protège. */
public class Poison extends StatusEffect {

    private final int degats;

    public Poison(int degats, int duree) {
        super("Poison", duree);
        this.degats = degats;
    }

    @Override
    public String auDebutDuTour(Combatant porteur) {
        porteur.perdrePv(degats);
        return porteur.getNom() + " perd " + degats + " PV (poison)";
    }

    @Override
    public StatusEffect copie() {
        return new Poison(degats, getToursRestants());
    }
}
