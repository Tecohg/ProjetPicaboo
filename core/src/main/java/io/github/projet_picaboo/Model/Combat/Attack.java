package io.github.projet_picaboo.Model.Combat;

//attaque basique qui fait juste baisser la vie de l'enemie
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
