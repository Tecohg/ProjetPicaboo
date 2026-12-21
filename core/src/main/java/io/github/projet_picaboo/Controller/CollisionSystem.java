
package io.github.projet_picaboo.Controller;

import com.badlogic.gdx.math.Rectangle;
import java.util.List;

public class CollisionSystem {

    public boolean canMove(Rectangle player, float dx, float dy,
                           List<Rectangle> walls) {

        Rectangle nextPosition = new Rectangle(
            player.x + dx,
            player.y + dy,
            player.width,
            player.height
        );

        for (Rectangle wall : walls) {
            if (nextPosition.overlaps(wall)) {
                return false;
            }
        }

        return true;
    }




    public boolean toucheMonstre(Rectangle player, Rectangle monster) {
        return player.overlaps(monster);
    }


}
