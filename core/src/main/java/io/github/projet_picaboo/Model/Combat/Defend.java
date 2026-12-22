package io.github.projet_picaboo.Model.Combat;

/** Défense : l'utilisateur subit deux fois moins de dégâts jusqu'à sa prochaine action. */
public class Defend implements CombatAction {
    @Override
    public String getName() {
        return "Defendre";
    }

    @Override
    public void execute(Combatant user, Combatant target) {
        user.setDefending(true);
    }
}
