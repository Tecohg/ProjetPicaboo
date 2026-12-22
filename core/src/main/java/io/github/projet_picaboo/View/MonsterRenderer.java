
package io.github.projet_picaboo.View;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Array;

import io.github.projet_picaboo.Model.Entity.Monster;

public class MonsterRenderer {

    private final ShapeRenderer shapeRenderer;

    public MonsterRenderer() {
        shapeRenderer = new ShapeRenderer();
    }

    public void render(Array<Monster> monsters,
                       com.badlogic.gdx.graphics.OrthographicCamera camera) {

        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(Color.RED);

        for (Monster monster : monsters) {
            if (monster.estVaincu()) {
                continue;
            }
            shapeRenderer.rect(
                monster.getX(),
                monster.getY(),
                32,
                32
            );
        }

        shapeRenderer.end();
    }

    public void dispose() {
        shapeRenderer.dispose();
    }
}
