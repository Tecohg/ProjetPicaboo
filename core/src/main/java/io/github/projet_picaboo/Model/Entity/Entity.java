
package io.github.projet_picaboo.Model.Entity;
public abstract class Entity {
    //variable

    protected float x;
    protected float y;

    //position sur la map? -Raph
    public Entity(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public abstract void update(float delta);

    //getters de position horizontal et vertical
    public float getX() {
        return x;
    }   

    public float getY() {
        return y;
    }
}
