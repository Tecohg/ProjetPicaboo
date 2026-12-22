package io.github.projet_picaboo.Model.Combat;

//monstre ou npc combattant
public class Enemy extends Combatant {

    private final int experience;
    private final int pieces;

    public Enemy(String nom, int pvMax, int attaque, int experience, int pieces) {
        super(nom, pvMax, attaque);
        this.experience = experience;
        this.pieces = pieces;
    }

    //retourne l'xp donnée par l'enemie
    public int getExperience() { return experience; }

    //retourne les pieces données par l'enemie
    public int getPieces() { return pieces; }
}
