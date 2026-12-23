package io.github.projet_picaboo.Model.Combat;

/**
 * represente une action possible pendant le combat, on peux en creer des nouvelles
 * en implémentant une nouvelle classe
 **/
public interface CombatAction {

    /**
     * @return le nom de l'action
     */
    String getName();

    /** @return l'énergie qu'il faut pour utiliser l'action (0 par défaut) */
    default int getEnergyCost() {
        return 0;
    }

    /** @return l'énergie gagnée en utilisant l'action (0 par défaut) */
    default int getEnergyGain() {
        return 0;
    }

    /**
     * execute une CombatAction, par le combatant qui agit sur le combatan visé
     * @param user combatant qui agit
     * @param target combatant visé
     */
    void execute(Combatant user, Combatant target);
}
