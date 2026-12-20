
package io.github.projet_picaboo.View;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.OrthographicCamera;

import io.github.projet_picaboo.Model.Entity.Player;

public class PlayerRenderer {

    private SpriteBatch batch;
    private Texture playerTexture;
    private Animation<TextureRegion> walkAnimation;
    private float stateTime;

    public PlayerRenderer() {
        batch = new SpriteBatch();

        playerTexture = new Texture(
            Gdx.files.internal("Spirits/player.png")
        );

        TextureRegion[][] frames =
            TextureRegion.split(playerTexture, 512, 256);

        walkAnimation = new Animation<>(
            0.2f,
            frames[0]
        );

        walkAnimation.setPlayMode(Animation.PlayMode.LOOP);

        stateTime = 0;
    }

    public void render(Player player, OrthographicCamera camera) {

        stateTime += Gdx.graphics.getDeltaTime();

        TextureRegion currentFrame =
            walkAnimation.getKeyFrame(stateTime);

        batch.setProjectionMatrix(camera.combined);

        batch.begin();

        batch.draw(
            currentFrame,
            player.getX(),
            player.getY(),
            40,
            40
        );

        batch.end();
    }

    public void dispose() {
        batch.dispose();
        playerTexture.dispose();
    }
}
