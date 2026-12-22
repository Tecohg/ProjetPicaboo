package io.github.projet_picaboo.Model.Combat;

/**
 * C'est une CombatAction qui fait juste des degats simples
 */
public class Attack implements CombatAction {

    @Override
    public String getName() {
        return "Attaquer";
    }

    @Override
    public void execute(Combatant user, Combatant target) {
        target.takeDamage(user.getAttaque());
    }
}
