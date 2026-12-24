package io.github.projet_picaboo.Model.Combat.Effect;

import io.github.projet_picaboo.Model.Combat.Combatant;

/**
 * Un effet immédiat d'une action : des dégâts, un soin, une défense, ou un statut posé.
 * Une action peut combiner plusieurs effets.
 */
public interface Effect {

    /**
     * Applique l'effet.
     *
     * @param user le combattant qui agit
     * @param target le combattant visé
     * @return ce qui s'est passé, pour le message du combat (ex. "14 degats")
     */
    String apply(Combatant user, Combatant target);
}
