package io.github.projet_picaboo.View;

import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import io.github.projet_picaboo.Model.Entity.*;

/**
 * Place le Sprite des PNJ sur la carte, ou bien un carré bleu.
 */
public class NpcRenderer {

    /**
     * Taille en pixels des PNJ
     */
    private static final int SIZE = 32;

    private final ShapeRenderer shapes = new ShapeRenderer();

    /**
     * Dessine un carré bleu à la position de chaque PNJ
     * @param camera camera du joueur
     * @param entities dessine les PNJ
     */
    public void render(Camera camera, Iterable<? extends Entity> entities) {
        shapes.setProjectionMatrix(camera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(Color.BLUE);
        for (Entity entity : entities) {
            if (entity instanceof NPC) {
                shapes.rect(entity.getX(), entity.getY(), SIZE, SIZE);
            }
        }
        shapes.end();
    }

    /**
     * Libère ce qui doit l'être
     */
    public void dispose() {
        shapes.dispose();
    }
}
