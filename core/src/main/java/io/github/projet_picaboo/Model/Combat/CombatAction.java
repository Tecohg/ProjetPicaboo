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

    /** @return faux si l'action ne doit pas être proposée en combat */
    default boolean isUsableInCombat() {
        return true;
    }

    /**
     * Exécute l'action, par le combattant qui agit, sur le combattant visé.
     *
     * @param user le combattant qui agit
     * @param target le combattant visé
     * @return ce qui s'est passé, pour le message du combat (ex. "14 degats")
     */
    String execute(Combatant user, Combatant target);
}
