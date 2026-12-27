
package io.github.projet_picaboo.Model.Entity;

import com.badlogic.gdx.math.Rectangle;

/** Le joueur sur la carte : position, direction, expérience et pièces. */
public class Player extends Entity {

    private static final float WIDTH = 16;
    private static final float HEIGHT = 16;

    /** Les quatre directions dans lesquelles le joueur peut regarder. */
    public enum Direction {
        DOWN, LEFT, RIGHT, UP
    }

    private int experience;
    private int pieces;
    private float vitesse;
    private final Rectangle bounds;
    private Direction direction;
    private boolean moving;

    /**
     * Crée le joueur, tourné vers le bas, sans expérience ni pièces.
     * @param x position horizontale de départ, en pixels
     * @param y position verticale de départ, en pixels
     * @param vitesse vitesse, en pixels par seconde
     */
    public Player(float x, float y, float vitesse) {
        super(x, y);

        this.vitesse = vitesse;
        this.bounds = new Rectangle(x, y, WIDTH, HEIGHT);
        this.direction = Direction.DOWN;
        this.moving = false;
        this.experience = 0;
        this.pieces = 0;
    }

    /** @return la vitesse, en pixels par seconde */
    public float getVitesse() {
        return vitesse;
    }

    /** Change la vitesse. Une valeur négative ou nulle est ignorée. */
    public void setVitesse(float vitesse) {
        if (vitesse > 0) {
            this.vitesse = vitesse;
        }
    }

    /** @return la zone du joueur, utilisée pour les collisions */
    public Rectangle getBounds() {
        return bounds;
    }

    /** @return la direction dans laquelle le joueur regarde */
    public Direction getDirection() {
        return direction;
    }

    /** @return l'expérience du joueur */
    public int getExperience() {
        return experience;
    }

    /** @return le nombre de pièces du joueur */
    public int getPieces() {
        return pieces;
    }

    /** Tourne le joueur. Une direction null est ignorée. */
    public void setDirection(Direction direction) {
        if (direction != null) {
            this.direction = direction;
        }
    }

    /** Ajoute de l'expérience. Un montant négatif ou nul est ignoré. */
    public void gagnerExperience(int montant) {
        if (montant > 0) {
            experience += montant;
        }
    }

    /** Ajoute des pièces. Un montant négatif ou nul est ignoré. */
    public void gagnerPieces(int montant) {
        if (montant > 0) {
            pieces += montant;
        }
    }

    /** @return true si le joueur se déplace (sert à choisir l'animation) */
    public boolean isMoving() {
        return moving;
    }

    /** Indique si le joueur se déplace. */
    public void setMoving(boolean moving) {
        this.moving = moving;
    }

    /**
     * Déplace le joueur et sa zone de collision. Les murs sont vérifiés avant, par InputController.
     * @param dx déplacement horizontal, en pixels
     * @param dy déplacement vertical, en pixels
     */
    public void move(float dx, float dy) {
        x += dx;
        y += dy;

        bounds.setPosition(x, y);
    }

    //Arnaud
    /** Retire des pièces si le joueur en a assez. @return faux s'il n'a pas assez */
    public boolean depenserPieces(int montant) {
        if (pieces < montant) {
            return false;
        }
        pieces -= montant;
        return true;
    }

    /** Remet l'expérience et les pièces d'une sauvegarde. */
    public void restaurer(int experience, int pieces) {
        this.experience = experience;
        this.pieces = pieces;
    }

    @Override
    public void update(float delta) {
    }
}
