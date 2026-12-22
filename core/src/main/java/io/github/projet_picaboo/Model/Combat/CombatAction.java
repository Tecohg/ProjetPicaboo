package io.github.projet_picaboo.Model.Combat;

/**
 * represente une action possible pendant le combat, on peux en creer des nouvelles
 * en implémentant une nouvelle classe
 **/
public interface CombatAction {

    //retourne le nom du combattant
    String getName();

    //applique une action au combattant visé depuis un autre combattant
    void execute(Combatant user, Combatant target);
}
