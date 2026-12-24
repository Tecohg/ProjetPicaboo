package io.github.projet_picaboo.View;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import io.github.projet_picaboo.Model.Entity.Monster;

/** Dessine les monstres de la carte. L'image de chaque monstre est choisie dans monsters.json. */
public class MonsterRenderer {

    private static final float TAILLE = 32; //taille d'un monstre sur la carte, en pixels

    private final SpriteBatch batch = new SpriteBatch();
    private final Array<Texture> textures = new Array<>();
    //toutes les animations, rangées par monstre et par nom (ex. "slime/idle", "slime/walk")
    private final Map<String, Animation<TextureRegion>> animations = new HashMap<>();
    private float stateTime;

    /** Charge toutes les animations de chaque monstre décrit dans monsters.json. */
    public MonsterRenderer() {
        JsonValue monstres = new JsonReader().parse(Gdx.files.internal("data/monsters.json"));
        for (JsonValue monstre : monstres) {
            Texture texture = new Texture("Sprites/" + monstre.getString("sprite"));
            textures.add(texture);
            int taille = monstre.getInt("frameSize");
            TextureRegion[][] cases = TextureRegion.split(texture, taille, taille);
            for (JsonValue anim : monstre.get("animations")) {
                TextureRegion[] images = Arrays.copyOf(cases[anim.getInt("row")], anim.getInt("frames"));
                animations.put(monstre.name + "/" + anim.name,
                    new Animation<>(anim.getFloat("speed"), images));
            }
        }
    }

    /**
     * Dessine tous les monstres qui ne sont pas vaincus, avec leur animation de repos ("idle").
     * @param monsters les monstres de la carte
     * @param camera la caméra, pour dessiner au bon endroit
     */
    public void render(Array<Monster> monsters, OrthographicCamera camera) {
        stateTime += Gdx.graphics.getDeltaTime();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        for (Monster monster : monsters) {
            Animation<TextureRegion> animation = animations.get(monster.getEnemyId() + "/idle");
            //un monstre vaincu disparaît, un monstre absent du JSON n'a pas d'image
            if (monster.estVaincu() || animation == null) {
                continue;
            }
            batch.draw(animation.getKeyFrame(stateTime, true),
                monster.getX(), monster.getY(), TAILLE, TAILLE);
        }
        batch.end();
    }

    /**
     * @param enemyId identifiant du monstre dans monsters.json
     * @return sa première image de repos, ou null s'il n'en a pas
     */
    public TextureRegion getSprite(String enemyId) {
        Animation<TextureRegion> animation = animations.get(enemyId + "/idle");
        return animation == null ? null : animation.getKeyFrame(0);
    }

    /** Libère la mémoire graphique. */
    public void dispose() {
        batch.dispose();
        for (Texture texture : textures) {
            texture.dispose();
        }
    }
}
