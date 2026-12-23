
package io.github.projet_picaboo.Controller;

import com.badlogic.gdx.math.Rectangle;
import java.util.List;

/** Vérifie les collisions : joueur contre murs, joueur contre monstre. */
public class CollisionSystem {

    /**
     * Vérifie si le joueur peut se déplacer sans toucher un mur.
     * @param player la zone du joueur
     * @param dx déplacement horizontal voulu
     * @param dy déplacement vertical voulu
     * @param walls les murs de la carte
     * @return true si aucun mur ne bloque
     */
    public boolean canMove(Rectangle player, float dx, float dy,
                           List<Rectangle> walls) {

        if (player == null) {
            return false;
        }

        Rectangle nextPosition = new Rectangle(
            player.x + dx,
            player.y + dy,
            player.width,
            player.height
        );

        if (walls == null) {
            return true;
        }

        for (Rectangle wall : walls) {
            if (wall != null && nextPosition.overlaps(wall)) {
                return false;
            }
        }

        return true;
    }

    /** @return true si aucun mur ne bloque ce déplacement horizontal */
    public boolean canMoveX(Rectangle player, float dx,
                            List<Rectangle> walls) {
        return canMove(player, dx, 0, walls);
    }

    /** @return true si aucun mur ne bloque ce déplacement vertical */
    public boolean canMoveY(Rectangle player, float dy,
                            List<Rectangle> walls) {
        return canMove(player, 0, dy, walls);
    }

    /** @return true si le joueur touche le monstre */
    public boolean toucheMonstre(Rectangle player, Rectangle monster) {

        if (player == null || monster == null) {
            return false;
        }

        return player.overlaps(monster);
    }
}
