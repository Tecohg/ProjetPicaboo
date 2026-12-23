package io.github.projet_picaboo.Model.Combat;

/**
 * cette classe permet a un npc ou un monstre d'etre un enemy pour le combat
 */
public class Enemy extends Combatant {
    /*
    variables
     */
    private final int experience;
    private final int pieces;

    public Enemy(String nom, int pvMax, int attaque, int experience, int pieces) {
        super(nom, pvMax, attaque, 0); //les ennemis n'utilisent pas encore l'énergie ce qui changeras quand enemy behavior existeras
        this.experience = experience;
        this.pieces = pieces;
    }

    /**
     * @return l'experience a donner au joueur quand l'enemi meurt
     */
    public int getExperience() { return experience; }

    /**
     * @return l'argent a donner au joueur quand l'enemi meurt
     */
    public int getPieces() { return pieces; }
}
