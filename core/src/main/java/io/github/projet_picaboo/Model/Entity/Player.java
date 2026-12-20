package io.github.projet_picaboo.Model.Entity;.\gradlew.bat :core:compileJava

import com.badlogic.gdx.math.Rectangle;

public class Player extends Entity {

    private float vitesse;
    private Rectangle bounds;

    public Player(float x, float y, float vitesse) {
        super(x, y);
        this.vitesse = vitesse;
        bounds = new Rectangle(x, y, 16, 16); //unité debut
    }

    public float getVitesse() {
        return vitesse;
    }

    public void setVitesse(float vitesse) {
        this.vitesse = vitesse;
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public void move(float dx, float dy) {
        x += dx;
        y += dy;
        bounds.setPosition(x, y);
    }

    @Override
    public void update(float delta) {
        // Le comportement du joueur sera complété ensuite.
    }
}
