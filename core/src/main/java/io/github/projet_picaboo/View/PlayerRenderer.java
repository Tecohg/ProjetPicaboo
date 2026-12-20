package io.github.projet_picaboo.View;

import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.OrthographicCamera;

import io.github.projet_picaboo.Model.Entity.Player;

public class PlayerRenderer {

    private ShapeRenderer shapeRenderer;

    public PlayerRenderer() {
        shapeRenderer = new ShapeRenderer();
    }

    public void render(Player player, OrthographicCamera camera) {

        shapeRenderer.setProjectionMatrix(camera.combined);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        shapeRenderer.setColor(0, 0, 1, 1);

        shapeRenderer.rect(
            player.getX(),
            player.getY(),
            player.getBounds().width,
            player.getBounds().height
        );

        shapeRenderer.end();
    }

    public void dispose() {
        shapeRenderer.dispose();
    }
}
