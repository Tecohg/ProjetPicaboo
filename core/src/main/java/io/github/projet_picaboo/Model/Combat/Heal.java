package io.github.projet_picaboo.Model.Combat;

//soin basique
public class Heal implements CombatAction {

    private final int puissance;

    public Heal(int puissance) {
        this.puissance = puissance;
    }

    @Override
    public String getName() {
        return "Se soigner";
    }

    @Override
    public void execute(Combatant user, Combatant target) {
        user.heal(puissance); //la cible n'est pas utilisée : on se soigne soi-même
    }
}
