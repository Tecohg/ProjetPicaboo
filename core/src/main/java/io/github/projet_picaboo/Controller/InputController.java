package io.github.projet_picaboo.Controller;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Rectangle;
import java.util.List;

import io.github.projet_picaboo.Model.Entity.Player;

public class InputController {

    private Player player;
    private CollisionSystem collisionSystem;
    private List<Rectangle> walls;

    public InputController(Player player, List<Rectangle> walls) {
        this.player = player;
        this.walls = walls;
        this.collisionSystem = new CollisionSystem();
    }

    public void update(float delta) {

        float dx = 0;
        float dy = 0;

        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            dx -= player.getVitesse() * delta;
        }

        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            dx += player.getVitesse() * delta;
        }

        if (Gdx.input.isKeyPressed(Input.Keys.UP)) {
            dy += player.getVitesse() * delta;
        }

        if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            dy -= player.getVitesse() * delta;
        }

        if (collisionSystem.canMove(player.getBounds(), dx, dy, walls)) {
            player.move(dx, dy);
        }
    }
}
