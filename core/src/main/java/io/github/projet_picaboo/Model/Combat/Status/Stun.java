package io.github.projet_picaboo.Model.Combat.Status;

/** Étourdi : le porteur passe son tour tant que le statut dure. */
public class Stun extends StatusEffect {

    public Stun(int duree) {
        super("Etourdi", duree);
    }

    @Override
    public boolean empecheDAgir() {
        return true;
    }

    @Override
    public StatusEffect copie() {
        return new Stun(getToursRestants());
    }
}
