package io.github.projet_picaboo.Model.Entity;

/**
 * Tout ce qui a une position sur la carte.
 * Chaque sous-classe a son propre update (polymorphisme).
 * */

public abstract class Entity {
    // variable
    protected float x;
    protected float y;

    /**
     * Place l'entité sur la carte.
     * @param x position horizontale, en pixels
     * @param y position verticale, en pixels (0 est en bas)
     */
    public Entity(float x, float y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Met à jour l'entité, à chaque frame.
     * @param delta temps écoulé depuis la frame précédente, en secondes
     */
    public abstract void update(float delta);

    /** @return la position horizontale, en pixels */
    //getters de position horizontal et vertical
    public float getX() {
        return x;
    }

    /** @return la position verticale, en pixels */
    public float getY() {
        return y;
    }
}
