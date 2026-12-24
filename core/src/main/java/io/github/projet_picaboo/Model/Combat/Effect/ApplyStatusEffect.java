package io.github.projet_picaboo.Model.Combat.Effect;

import io.github.projet_picaboo.Model.Combat.Combatant;
import io.github.projet_picaboo.Model.Combat.Status.StatusEffect;

/** Pose un statut (poison, étourdi...) sur la cible, ou sur soi-même. */
public class ApplyStatusEffect implements Effect {

    private final StatusEffect modele; //le statut à copier à chaque utilisation
    private final boolean surSoi;      //vrai pour une régénération ou un bonus de défense sur soi

    public ApplyStatusEffect(StatusEffect modele, boolean surSoi) {
        this.modele = modele;
        this.surSoi = surSoi;
    }

    @Override
    public String apply(Combatant user, Combatant target) {
        Combatant cible = surSoi ? user : target;
        cible.addStatus(modele.copie());
        return modele.getNom() + " sur " + cible.getNom() + " (" + modele.getToursRestants() + " tours)";
    }
}
