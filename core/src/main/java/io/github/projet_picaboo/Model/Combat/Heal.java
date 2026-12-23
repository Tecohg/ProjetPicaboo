package io.github.projet_picaboo.Model.Combat;

/**
 * Soin : l'utilisateur récupère des PV, sans dépasser son maximum.
 * Plusieurs soins (petit, grand...) utilisent cette même classe avec d'autres valeurs.
 */
public class Heal implements CombatAction {

    private final String nom;
    private final int puissance;    //nombre de PV rendus
    private final int coutEnergie;
    private final int gainEnergie;

    public Heal(String nom, int puissance, int coutEnergie, int gainEnergie) {
        this.nom = nom;
        this.puissance = puissance;
        this.coutEnergie = coutEnergie;
        this.gainEnergie = gainEnergie;
    }

    @Override
    public String getName() { return nom; }

    @Override
    public int getEnergyCost() { return coutEnergie; }

    @Override
    public int getEnergyGain() { return gainEnergie; }

    /** Rend des PV à l'utilisateur. La cible n'est pas utilisée. */
    @Override
    public void execute(Combatant user, Combatant target) {
        user.heal(puissance);
    }
}
