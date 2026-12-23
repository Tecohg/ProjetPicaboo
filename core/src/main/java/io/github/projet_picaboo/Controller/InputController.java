
package io.github.projet_picaboo.Controller;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Rectangle;

import java.util.List;

import io.github.projet_picaboo.Model.Entity.Player;
import io.github.projet_picaboo.Model.Entity.Player.Direction;
import io.github.projet_picaboo.View.PlayerRenderer;

/** Lit le clavier et déplace le joueur, sauf si un mur le bloque. */
public class InputController {

    private Player player;
    private CollisionSystem collisionSystem;
    private List<Rectangle> walls;
    private PlayerRenderer playerRenderer;

    /**
     * @param player le joueur à déplacer
     * @param walls les murs de la carte
     * @param playerRenderer donne les touches lues dans player.json
     */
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

    /**
     * Lit les touches, tourne le joueur et le déplace si aucun mur ne bloque.
     * @param delta temps écoulé depuis la frame précédente, en secondes
     */
    public void update(float delta) {

        playerRenderer.verifierTouches();

        float dx = 0;
        float dy = 0;

        float vitesse = player.getVitesse() * delta;

        // Récupération des touches depuis le JSON
        int up = playerRenderer.getControlKey("up");
        int down = playerRenderer.getControlKey("down");
        int left = playerRenderer.getControlKey("left");
        int right = playerRenderer.getControlKey("right");

        if (left != -1 && Gdx.input.isKeyPressed(left)) {
            dx -= vitesse;
            player.setDirection(Direction.LEFT);
        }

        if (right != -1 && Gdx.input.isKeyPressed(right)) {
            dx += vitesse;
            player.setDirection(Direction.RIGHT);
        }

        if (up != -1 && Gdx.input.isKeyPressed(up)) {
            dy += vitesse;
            player.setDirection(Direction.UP);
        }

        if (down != -1 && Gdx.input.isKeyPressed(down)) {
            dy -= vitesse;
            player.setDirection(Direction.DOWN);
        }

        // Normaliser le déplacement diagonal
        if (dx != 0 && dy != 0) {
            dx *= 0.7071f;
            dy *= 0.7071f;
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
