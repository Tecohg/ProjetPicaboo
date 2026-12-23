
package io.github.projet_picaboo.View;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.utils.Array;

import io.github.projet_picaboo.Model.Entity.Monster;

/** Dessine les monstres de la carte. Ils ont tous la même image pour le moment. */
public class MonsterRenderer {

    private SpriteBatch batch;
    private Texture monsterTexture;
    private TextureRegion[][] frames;

    private Animation<TextureRegion> idle;
    private Animation<TextureRegion> walkRight;
    private Animation<TextureRegion> attack1;
    private Animation<TextureRegion> attack2;
    private Animation<TextureRegion> damaged;
    private Animation<TextureRegion> death;

    private float stateTime;

    private float monsterWidth = 32;
    private float monsterHeight = 32;

    /** Charge l'image du monstre et la découpe en animations. */
    public MonsterRenderer() {

        batch = new SpriteBatch();

        monsterTexture = new Texture(
            Gdx.files.internal("Sprites/BloodMonster_A.png")
        );

        frames = TextureRegion.split(monsterTexture, 100, 100);

        idle = new Animation<>(0.2f,
            frames[0][0], frames[0][1], frames[0][2],
            frames[0][3], frames[0][4], frames[0][5]);

        walkRight = new Animation<>(0.12f,
            frames[1][0], frames[1][1], frames[1][2],
            frames[1][3], frames[1][4], frames[1][5],
            frames[1][6], frames[1][7]);

        attack1 = new Animation<>(0.12f,
            frames[2][0], frames[2][1], frames[2][2],
            frames[2][3], frames[2][4], frames[2][5],
            frames[2][6], frames[2][7]);

        attack2 = new Animation<>(0.12f,
            frames[3][0], frames[3][1], frames[3][2],
            frames[3][3], frames[3][4], frames[3][5],
            frames[3][6], frames[3][7]);

        damaged = new Animation<>(0.15f,
            frames[4][0], frames[4][1],
            frames[4][2], frames[4][3]);

        death = new Animation<>(0.15f,
            frames[5][0], frames[5][1],
            frames[5][2], frames[5][3]);

        stateTime = 0;
    }

    /**
     * Dessine tous les monstres qui ne sont pas vaincus.
     * @param monsters les monstres de la carte
     * @param camera la caméra, pour dessiner au bon endroit
     */
    public void render(Array<Monster> monsters,
                       OrthographicCamera camera) {

        stateTime += Gdx.graphics.getDeltaTime();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        for (Monster monster : monsters) {
            //un monstre vaincu disparaît de la carte
            if (monster.estVaincu()) {
                continue;
            }

            TextureRegion currentFrame =
                idle.getKeyFrame(stateTime, true);

            batch.draw(
                currentFrame,
                monster.getX(),
                monster.getY(),
                monsterWidth,
                monsterHeight
            );
        }

        batch.end();
    }

    /** Libère la mémoire graphique. */
    public void dispose() {
        batch.dispose();
        monsterTexture.dispose();
    }
}
