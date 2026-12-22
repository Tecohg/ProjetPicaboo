
package io.github.projet_picaboo.Controller;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Rectangle;

import java.util.List;

import io.github.projet_picaboo.Model.Entity.Player;
import io.github.projet_picaboo.Model.Entity.Player.Direction;
import io.github.projet_picaboo.View.PlayerRenderer;

public class InputController {

    private Player player;
    private CollisionSystem collisionSystem;
    private List<Rectangle> walls;
    private PlayerRenderer playerRenderer;

    public InputController(
        Player player,
        List<Rectangle> walls,
        PlayerRenderer playerRenderer
    ) {
        this.player = player;
        this.walls = walls;
        this.playerRenderer = playerRenderer;
        this.collisionSystem = new CollisionSystem();
    }

    public void update(float delta) {

        // Vérifier les touches configurées dans le JSON
        playerRenderer.verifierTouches();

        float dx = 0;
        float dy = 0;

        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            dx -= player.getVitesse() * delta;
            player.setDirection(Direction.LEFT);
        }

        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            dx += player.getVitesse() * delta;
            player.setDirection(Direction.RIGHT);
        }

        if (Gdx.input.isKeyPressed(Input.Keys.UP)) {
            dy += player.getVitesse() * delta;
            player.setDirection(Direction.UP);
        }

        if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) {
            dy -= player.getVitesse() * delta;
            player.setDirection(Direction.DOWN);
        }

        boolean moving = dx != 0 || dy != 0;

        if (moving && collisionSystem.canMove(
            player.getBounds(), dx, dy, walls)) {

            player.move(dx, dy);
            player.setMoving(true);

        } else {
            player.setMoving(false);
        }
    }
}
