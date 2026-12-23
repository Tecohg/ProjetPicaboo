package io.github.projet_picaboo.Model.Combat;

/** Défense : l'utilisateur subit deux fois moins de dégâts jusqu'à sa prochaine action. */
public class Defend implements CombatAction {
    @Override
    public String getName() {
        return "Defendre";
    }

    /**
     * Dans ce cas execute ne vise que user, et le mets en mode defense ce qui reduit les degats
     * @param user l'hote
     * @param target la cible
     */
    @Override
    public void execute(Combatant user, Combatant target) {
        user.setDefending(true);
    }
}
