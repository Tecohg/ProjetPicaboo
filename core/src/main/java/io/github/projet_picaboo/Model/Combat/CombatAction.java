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

    /**
     * execute une CombatAction, par le combatant qui agit sur le combatan visé
     * @param user combatant qui agit
     * @param target combatant visé
     */
    void execute(Combatant user, Combatant target);
}
