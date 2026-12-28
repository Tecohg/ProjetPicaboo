package io.github.projet_picaboo.Model.Entity;

import com.badlogic.gdx.math.Rectangle;

/**
 * Un monstre visible sur la carte. Le toucher lance un combat.
 * Ses stats de combat et ses récompenses viennent de monsters.json, grâce à sa propriété "enemy" dans Tiled.
 */
public class Monster extends Entity {

    private int pointsDeVie;
    private final Rectangle bounds;
    private final String enemyId;

    /**
     * Crée un monstre sur la carte.
     *
     * @param x position horizontale, en pixels
     * @param y position verticale, en pixels
     * @param pointsDeVie points de vie sur la carte (à 0, il disparaît)
     * @param enemyId la clé du monstre dans monsters.json, ex. "slime"
     */
    public Monster(float x, float y, int pointsDeVie, String enemyId) {
        super(x, y);
        this.pointsDeVie = pointsDeVie;
        this.enemyId = enemyId;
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

    /** Enlève des points de vie, sans descendre sous 0. */
    public void recevoirDegats(int degats) {
        pointsDeVie = Math.max(0, pointsDeVie - degats);
    }

    /** @return vrai si le monstre n'a plus de points de vie */
    public boolean estVaincu() {
        return pointsDeVie <= 0;
    }

    @Override
    public void update(float delta) {
    }
}
