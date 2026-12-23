package io.github.projet_picaboo.Model.Combat;

/** Défense : les dégâts reçus sont divisés par 2 jusqu'à la prochaine action, et elle rend de l'énergie. */
public class Defend implements CombatAction {

    private final String nom;
    private final int gainEnergie;

    public Defend(String nom, int gainEnergie) {
        this.nom = nom;
        this.gainEnergie = gainEnergie;
    }

    /** Défense sans gain d'énergie, si elle n'est pas définie dans le JSON. */
    public Defend() {
        this("Defendre", 0);
    }

    @Override
    public String getName() { return nom; }

    @Override
    public int getEnergyGain() { return gainEnergie; }

    /** Met l'utilisateur en défense. La cible n'est pas utilisée. */
    @Override
    public void execute(Combatant user, Combatant target) {
        user.setDefending(true);
    }
}
