
package io.github.projet_picaboo.Model.Entity;

import com.badlogic.gdx.math.Rectangle;

public class Monster extends Entity {

    private int pointsDeVie;
    private int experience;
    private int pieces;
    private boolean recompenseDonnee;
    private Rectangle bounds;
    private final String enemyId; //CHANGEMENT de SARA : la clé dans monsters.json, ex. "slime"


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

    public Rectangle getBounds() {
        return bounds;
    }

    public int getPointsDeVie() {
        return pointsDeVie;
    }

    public int getExperience() {
        return experience;
    }

    public int getPieces() {
        return pieces;
    }

    public void recevoirDegats(int degats) {
        pointsDeVie -= degats;

        if (pointsDeVie < 0) {
            pointsDeVie = 0;
        }
    }

    public boolean estVaincu() {
        return pointsDeVie <= 0;
    }

    @Override
    public void update(float delta) {
    }

    public boolean isRecompenseDonnee() {
        return recompenseDonnee;
    }

    public void setRecompenseDonnee(boolean recompenseDonnee) {
        this.recompenseDonnee = recompenseDonnee;
    }
}
