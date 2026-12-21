package io.github.projet_picaboo.View;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.OrthographicCamera;

import io.github.projet_picaboo.Model.Entity.Player;
import io.github.projet_picaboo.Model.Entity.Player.Direction;

public class PlayerRenderer {
    private float playerWidth = 90;
    private float playerHeight = 40;
    private SpriteBatch batch;
    private Texture playerTexture;

    private TextureRegion[][] frames;

    private Animation<TextureRegion> walkDown;
    private Animation<TextureRegion> walkLeft;
    private Animation<TextureRegion> walkRight;
    private Animation<TextureRegion> walkUp;

    private float stateTime;

    public PlayerRenderer() {

        batch = new SpriteBatch();

        playerTexture = new Texture(
            Gdx.files.internal("Spirits/player.png")
        );

        frames = TextureRegion.split(playerTexture, 299, 256);

        walkDown = new Animation<>(0.18f, frames[0][1], frames[0][2]);
        walkLeft = new Animation<>(0.18f, frames[1][1], frames[1][2]);
        walkRight = new Animation<>(0.18f, frames[2][1], frames[2][2]);
        walkUp = new Animation<>(0.18f, frames[3][1], frames[3][2]);
        stateTime = 0;
    }

    public void render(Player player, OrthographicCamera camera) {

        TextureRegion currentFrame;

        if (player.isMoving()) {

            stateTime += Gdx.graphics.getDeltaTime();

            switch (player.getDirection()) {
                case DOWN:
                    currentFrame = walkDown.getKeyFrame(stateTime, true);
                    break;

                case LEFT:
                    currentFrame = walkLeft.getKeyFrame(stateTime, true);
                    break;

                case RIGHT:
                    currentFrame = walkRight.getKeyFrame(stateTime, true);
                    break;

                case UP:
                    currentFrame = walkUp.getKeyFrame(stateTime, true);
                    break;

                default:
                    currentFrame = frames[0][0];
            }

        } else {

            stateTime = 0;

            switch (player.getDirection()) {
                case DOWN:
                    currentFrame = frames[0][1];
                    break;
                case LEFT:
                    currentFrame = frames[1][1];
                    break;
                case RIGHT:
                    currentFrame = frames[2][1];
                    break;
                case UP:
                    currentFrame = frames[3][1];
                    break;
                default:
                    currentFrame = frames[0][1];
            }
        }

        batch.setProjectionMatrix(camera.combined);

        batch.begin();

        batch.draw(
            currentFrame,
            player.getX() - 16,
            player.getY() - 8,
            playerWidth,
            playerHeight
        );

        batch.end();
    }

    public void dispose() {
        batch.dispose();
        playerTexture.dispose();
    }
}
