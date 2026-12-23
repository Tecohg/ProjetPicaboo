package io.github.projet_picaboo.Model.Combat;

/**
 * CombatAction qui redonne des points de vie a l'utilisateur, la cible est celui qui l'execute
 */
public class Heal implements CombatAction {

    private final int puissance;

    public Heal(int puissance) {
        this.puissance = puissance;
    }

    @Override
    public String getName() {
        return "Se soigner";
    }

    /**
     * rends des pv a l'utilisateur sans depassser son maximum
     */
    @Override
    public void execute(Combatant user, Combatant target) {
        user.heal(puissance); //la cible n'est pas utilisée : on se soigne soi-même
    }
}
