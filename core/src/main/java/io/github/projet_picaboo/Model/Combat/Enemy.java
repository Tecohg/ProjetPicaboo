package io.github.projet_picaboo.Model.Combat;

import io.github.projet_picaboo.Model.Combat.Behavior.MonsterBehavior;

/**
 * Un ennemi du combat. Il a de l'énergie comme le héros, et un comportement
 * qui choisit son action à chaque tour.
 */
public class Enemy extends Combatant {

    private final int experience;
    private final int pieces;
    private final MonsterBehavior comportement;

    public Enemy(String nom, int pvMax, int attaque, int energieMax, int experience, int pieces, MonsterBehavior comportement) {
        super(nom, pvMax, attaque, energieMax);
        this.experience = experience;
        this.pieces = pieces;
        this.comportement = comportement;
    }

    /** Un ennemi sans énergie ni comportement : il fait toujours l'attaque de base. */
    public Enemy(String nom, int pvMax, int attaque, int experience, int pieces) {
        this(nom, pvMax, attaque, 0, experience, pieces, MonsterBehavior.attaqueSeule());
    }

    /** @return l'expérience à donner au joueur quand l'ennemi meurt */
    public int getExperience() { return experience; }

    /** @return l'argent à donner au joueur quand l'ennemi meurt */
    public int getPieces() { return pieces; }

    /** @return ce qui décide de l'action de l'ennemi à chaque tour */
    public MonsterBehavior getComportement() { return comportement; }
}
