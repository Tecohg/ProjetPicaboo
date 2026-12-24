package io.github.projet_picaboo.View;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.ObjectMap;

import io.github.projet_picaboo.Model.Entity.Entity;
import io.github.projet_picaboo.Model.Entity.NPC;

/**
 * Dessine les PNJ de la carte. Si l'image d'un PNJ est décrite dans npcs.json, il est animé.
 * Sinon, son image est affichée telle quelle.
 */
public class NpcRenderer {

    private static final int SIZE = 32; //taille d'un PNJ sur la carte, en pixels
    private static final float PAS = 0.1f; //durée de chaque image de la boucle, en secondes

    private final SpriteBatch batch = new SpriteBatch();
    private final Array<Texture> textures = new Array<>();
    private final ObjectMap<String, Animation<TextureRegion>> animations = new ObjectMap<>();
    private final JsonValue descriptions; //le contenu de npcs.json
    private float stateTime;

    /** Lit npcs.json. Les images sont chargées plus tard, quand un PNJ en a besoin. */
    public NpcRenderer() {
        descriptions = new JsonReader().parse(Gdx.files.internal("data/npcs.json"));
    }

    /**
     * Dessine chaque PNJ à sa position.
     * @param camera la caméra du joueur
     * @param entities les entités de la carte (seuls les PNJ sont dessinés)
     */
    public void render(Camera camera, Iterable<? extends Entity> entities) {
        stateTime += Gdx.graphics.getDeltaTime();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        for (Entity entity : entities) {
            if (entity instanceof NPC) {
                String path = ((NPC) entity).getSpritePath();
                // Chaque image n'est chargée qu'une seule fois
                if (!animations.containsKey(path)) {
                    animations.put(path, charger(path));
                }
                batch.draw(animations.get(path).getKeyFrame(stateTime, true),
                    entity.getX(), entity.getY(), SIZE, SIZE);
            }
        }
        batch.end();
    }

    /** Charge une image. Ses animations sont mises bout à bout, dans l'ordre de npcs.json. */
    private Animation<TextureRegion> charger(String path) {
        Texture texture = new Texture(path);
        textures.add(texture);
        JsonValue description = descriptions.get(path.replace("Sprites/", ""));
        if (description == null) {
            return new Animation<>(PAS, new TextureRegion(texture)); //image fixe
        }

        int taille = description.getInt("frameSize");
        TextureRegion[][] cases = TextureRegion.split(texture, taille, taille);
        Array<TextureRegion> boucle = new Array<>();
        for (JsonValue anim : description.get("animations")) {
            int nombre = Math.round(anim.getFloat("duration") / PAS);
            for (int i = 0; i < nombre; i++) {
                //l'image à montrer à cet instant de l'animation
                int image = (int) ((i + 0.5f) * PAS / anim.getFloat("speed")) % anim.getInt("frames");
                boucle.add(cases[anim.getInt("row")][image]);
            }
        }
        return new Animation<>(PAS, boucle);
    }

    /** Libère la mémoire graphique. */
    public void dispose() {
        batch.dispose();
        for (Texture texture : textures) {
            texture.dispose();
        }
    }
}
