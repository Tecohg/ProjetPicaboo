package io.github.projet_picaboo.Model.Combat;

/**
 * Attaque : la cible perd l'attaque de l'utilisateur multipliée par une puissance.
 * Plusieurs attaques (légère, lourde...) utilisent cette même classe avec d'autres valeurs.
 */
public class Attack implements CombatAction {

    private final String nom;
    private final float puissance;  //1.0 = l'attaque normale de l'utilisateur
    private final int coutEnergie;
    private final int gainEnergie;

    public Attack(String nom, float puissance, int coutEnergie, int gainEnergie) {
        this.nom = nom;
        this.puissance = puissance;
        this.coutEnergie = coutEnergie;
        this.gainEnergie = gainEnergie;
    }

    /** Attaque de base, utilisée par les ennemis. */
    public Attack() {
        this("Attaquer", 1f, 0, 0);
    }

    @Override
    public String getName() { return nom; }

    @Override
    public int getEnergyCost() { return coutEnergie; }

    @Override
    public int getEnergyGain() { return gainEnergie; }

    /** La cible perd l'attaque de l'utilisateur multipliée par la puissance, arrondie. */
    @Override
    public void execute(Combatant user, Combatant target) {
        target.takeDamage(Math.round(user.getAttaque() * puissance));
    }
}
