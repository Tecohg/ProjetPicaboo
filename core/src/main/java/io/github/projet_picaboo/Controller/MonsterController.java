
package io.github.projet_picaboo.Controller;

import com.badlogic.gdx.utils.Array;

import io.github.projet_picaboo.Model.Entity.Monster;
import io.github.projet_picaboo.Model.Entity.Player;

public class MonsterController {

    private final CollisionSystem collisionSystem;

    public MonsterController() {
        collisionSystem = new CollisionSystem();
    }


    //cherche un monstre vivant que le joueur touche, return le monstre

    public Monster update(Player player, Array<Monster> monsters) {
        for (Monster monster : monsters) {
            //un monstre vaincu ne peut plus lancer de combat
            if (monster.estVaincu()) {
                continue;
            }
            if (collisionSystem.toucheMonstre(player.getBounds(), monster.getBounds())) {
                return monster;
            }
        }
        return null;
    }
}
