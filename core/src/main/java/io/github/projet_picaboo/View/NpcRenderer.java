package io.github.projet_picaboo.View;

import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ObjectMap;
import io.github.projet_picaboo.Model.Entity.*;

/**
 * Place le Sprite des PNJ sur la carte, ou bien un carré bleu.
 */
public class NpcRenderer {

    /**
     * Taille en pixels des PNJ
     */
    private static final int SIZE = 32;

    private final SpriteBatch batch = new SpriteBatch();
    private final ObjectMap<String, Texture> textures = new ObjectMap<>();

    /**
     * Dessine un carré bleu à la position de chaque PNJ
     * @param camera camera du joueur
     * @param entities dessine les PNJ
     */
    public void render(Camera camera, Iterable<? extends Entity> entities) {
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        for (Entity entity : entities) {
            if (entity instanceof NPC) {
                String path = ((NPC) entity).getSpritePath();
                // Chaque image n'est chargée qu'une seule fois
                if (!textures.containsKey(path)) {
                    textures.put(path, new Texture(path));
                }
                batch.draw(textures.get(path), entity.getX(), entity.getY(), SIZE, SIZE);
            }
        }
        batch.end();
    }

    /**
     * Libère ce qui doit l'être
     */
   public void dispose() {
        batch.dispose();
        for (Texture texture : textures.values()) {
            texture.dispose();
        }
    }
}
