package io.github.projet_picaboo.Model.Entity;

import com.badlogic.gdx.math.Rectangle;

public class Player extends Entity {

    //enum comportant les directions
    public enum Direction {
        DOWN, LEFT, RIGHT, UP
    }
    //variables
    private int experience;
    private int pieces;
    private float vitesse;

    //pour la hitbox/boite de collision ?
    private Rectangle bounds;

    //comporte une des directions de l'enum pour l'affichage du sprite et autre. -Raph
    private Direction direction;

    //sert pour l'animation du perso de passer a idle -> move , sinon ça doit etre utile pour d'autre truc qu'on rajoute
    // dans le cas ou il y a des conditions specifique (bouger ou non). -Raph
    private boolean moving;

    //Constructeur
    public Player(float x, float y, float vitesse) {
        //coordonnées du Player
        super(x, y);

        this.vitesse = vitesse;

        //boite de collision
        this.bounds = new Rectangle(x, y, 16, 16);
        //etats/valeurs
        this.direction = Direction.DOWN;
        this.moving = false;
        this.experience = 0;
        this.pieces = 0;
    }

    //getters

    public float getVitesse() {
        return vitesse;
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public Direction getDirection() {
        return direction;
    }
    public int getExperience() {
        return experience;
    }

    public int getPieces() {
        return pieces;
    }

    //setters
    public void setDirection(Direction direction) {
        this.direction = direction;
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

    // j'imagine qu'il est appelé dans le main ou un autre truc a l'interieur d'un update (je vais chercher) -Raph
    public void move(float dx, float dy) {
        x += dx;
        y += dy;
        bounds.setPosition(x, y);
    }

    @Override
    public void update(float delta) {
    }
}
