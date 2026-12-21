
package io.github.projet_picaboo.Model.Entity;

public class Monster extends Entity {

    private int pointsDeVie;
    private int experience;
    private int pieces;

    public Monster(float x, float y, int pointsDeVie,
                   int experience, int pieces) {
        super(x, y);
        this.pointsDeVie = pointsDeVie;
        this.experience = experience;
        this.pieces = pieces;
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
}
