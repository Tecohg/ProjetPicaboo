
package io.github.projet_picaboo.Controller;

import com.badlogic.gdx.math.Rectangle;
import java.util.List;

public class CollisionSystem {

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

    public boolean canMoveX(Rectangle player, float dx,
                            List<Rectangle> walls) {
        return canMove(player, dx, 0, walls);
    }

    public boolean canMoveY(Rectangle player, float dy,
                            List<Rectangle> walls) {
        return canMove(player, 0, dy, walls);
    }

    public boolean toucheMonstre(Rectangle player, Rectangle monster) {

        if (player == null || monster == null) {
            return false;
        }

        return player.overlaps(monster);
    }
}
