package io.github.projet_picaboo.Model.Entity;

import com.badlogic.gdx.math.Rectangle;

public class Player extends Entity {

    public enum Direction {
        DOWN, LEFT, RIGHT, UP
    }
    private int experience;
    private int pieces;
    private float vitesse;
    private Rectangle bounds;
    private Direction direction;
    private boolean moving;

    public Player(float x, float y, float vitesse) {
        super(x, y);

        this.vitesse = vitesse;
        this.bounds = new Rectangle(x, y, 16, 16);
        this.direction = Direction.DOWN;
        this.moving = false;
        this.experience = 0;
        this.pieces = 0;
    }

    public float getVitesse() {
        return vitesse;
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }


    public int getExperience() {
        return experience;
    }

    public int getPieces() {
        return pieces;
    }

    public void gagnerExperience(int montant) {
        experience += montant;
    }

    public void gagnerPieces(int montant) {
        pieces += montant;
    }

    public boolean isMoving() {
        return moving;
    }

    public void setMoving(boolean moving) {
        this.moving = moving;
    }

    public void move(float dx, float dy) {
        x += dx;
        y += dy;
        bounds.setPosition(x, y);
    }

    @Override
    public void update(float delta) {
    }
}
