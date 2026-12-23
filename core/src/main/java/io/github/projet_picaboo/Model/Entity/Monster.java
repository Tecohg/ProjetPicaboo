
package io.github.projet_picaboo.Model.Entity;

import com.badlogic.gdx.math.Rectangle;

/** Un monstre visible sur la carte. Le toucher lance un combat. */
public class Monster extends Entity {

    private int pointsDeVie;
    private int experience;
    private int pieces;
    private boolean recompenseDonnee;
    private Rectangle bounds;
    private final String enemyId;

    /**
     * Crée un monstre sur la carte.
     * @param x position horizontale, en pixels
     * @param y position verticale, en pixels
     * @param pointsDeVie points de vie sur la carte (à 0, il disparaît)
     * @param experience expérience donnée par RewardSystem
     * @param pieces pièces données par RewardSystem
     * @param enemyId la clé du monstre dans monsters.json, ex. "slime"
     */
    public Monster(float x, float y, int pointsDeVie,
                   int experience, int pieces, String enemyId) {
        super(x, y);
        this.pointsDeVie = pointsDeVie;
        this.experience = experience;
        this.pieces = pieces;
        this.enemyId = enemyId;
        this.recompenseDonnee = false;
        this.bounds = new Rectangle(x, y, 32, 32);
    }

    /** @return la clé de ce monstre dans monsters.json */
    public String getEnemyId() { return enemyId; }

    /** @return la zone du monstre : la toucher lance le combat */
    public Rectangle getBounds() {
        return bounds;
    }

    /** @return les points de vie restants sur la carte */
    public int getPointsDeVie() {
        return pointsDeVie;
    }

    /** @return l'expérience donnée par RewardSystem */
    public int getExperience() {
        return experience;
    }

    /** @return les pièces données par RewardSystem */
    public int getPieces() {
        return pieces;
    }

    /** Enlève des points de vie, sans descendre sous 0. */
    public void recevoirDegats(int degats) {
        pointsDeVie -= degats;

        if (pointsDeVie < 0) {
            pointsDeVie = 0;
        }
    }

    /** @return true si le monstre n'a plus de points de vie */
    public boolean estVaincu() {
        return pointsDeVie <= 0;
    }

    @Override
    public void update(float delta) {
    }

    /** @return true si la récompense a déjà été donnée */
    public boolean isRecompenseDonnee() {
        return recompenseDonnee;
    }

    /** Retient si la récompense a été donnée, pour ne pas la donner deux fois. */
    public void setRecompenseDonnee(boolean recompenseDonnee) {
        this.recompenseDonnee = recompenseDonnee;
    }
}
