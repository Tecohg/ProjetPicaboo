
package io.github.projet_picaboo.Controller;

import com.badlogic.gdx.utils.Array;

import io.github.projet_picaboo.Model.Entity.Monster;
import io.github.projet_picaboo.Model.Entity.Player;

/** Détecte quand le joueur touche un monstre. */
public class MonsterController {

    private final CollisionSystem collisionSystem;

    /** Prépare le contrôleur, avec son propre CollisionSystem. */
    public MonsterController() {
        collisionSystem = new CollisionSystem();
    }

    /**
     * Cherche un monstre non vaincu que le joueur touche.
     * @param player le joueur
     * @param monsters les monstres de la carte
     * @return le monstre touché, ou null s'il n'y en a aucun
     */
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
