
package io.github.projet_picaboo.Controller;

import com.badlogic.gdx.utils.Array;

import io.github.projet_picaboo.Model.Entity.Monster;
import io.github.projet_picaboo.Model.Entity.Player;

public class MonsterController {

    private CollisionSystem collisionSystem;

    public MonsterController() {
        collisionSystem = new CollisionSystem();
    }

    public void update(Player player, Array<Monster> monsters) {

        for (Monster monster : monsters) {

            if (collisionSystem.toucheMonstre(
                player.getBounds(),
                monster.getBounds())) {

                System.out.println("Le joueur touche un monstre !");
            }
        }
    }
}
