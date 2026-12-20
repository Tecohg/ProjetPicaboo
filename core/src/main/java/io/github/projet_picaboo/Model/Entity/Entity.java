
package io.github.projet_picaboo.Model.Entity;
public abstract class Entity {

    protected float x;
    protected float y;

    public Entity(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public abstract void update(float delta);

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }
}
