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
     * execute une CombatAction, par l'hote sur la cible
     * @param user l'hote
     * @param target la cible
     */
    void execute(Combatant user, Combatant target);
}
