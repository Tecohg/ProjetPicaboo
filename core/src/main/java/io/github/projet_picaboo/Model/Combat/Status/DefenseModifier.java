package io.github.projet_picaboo.Model.Combat.Status;

/**
 * Modifie la défense du porteur pendant plusieurs tours.
 * Un bonus de 0.3 fait subir 30 % de dégâts en moins, un bonus de -0.3 fait subir 30 % de dégâts en plus.
 */
public class DefenseModifier extends StatusEffect {

    private final float bonus;

    public DefenseModifier(float bonus, int duree) {
        super((bonus >= 0 ? "Defense +" : "Defense -") + Math.round(Math.abs(bonus) * 100) + "%", duree);
        this.bonus = bonus;
    }

    @Override
    public float multiplicateurDegats() {
        return Math.max(0f, 1f - bonus); //jamais négatif : on ne peut pas être soigné par une attaque
    }

    @Override
    public StatusEffect copie() {
        return new DefenseModifier(bonus, getToursRestants());
    }
}
