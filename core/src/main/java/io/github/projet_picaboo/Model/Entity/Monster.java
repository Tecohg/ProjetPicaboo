
package io.github.projet_picaboo.Model.Entity;

public class Monster extends Entity {

    //variables
    private int pointsDeVie;
    private int experience;
    private int pieces;
    private boolean recompenseDonnee;
    //constructeur
    public Monster(float x, float y, int pointsDeVie,
                   int experience, int pieces) {
        super(x, y);
        this.pointsDeVie = pointsDeVie;
        this.experience = experience;
        this.pieces = pieces;
        this.recompenseDonnee = false;
    }
    //getters
    public int getPointsDeVie() {
        return pointsDeVie;
    }

    public int getExperience() {
        return experience;
    }

    public int getPieces() {
        return pieces;
    }

    //Setter et état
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


    //faudrat m'expliquer a quoi ça sert -Raph
    public boolean isRecompenseDonnee() {
        return recompenseDonnee;
    }

    public void setRecompenseDonnee(boolean recompenseDonnee) {
        this.recompenseDonnee = recompenseDonnee;
    }
}
