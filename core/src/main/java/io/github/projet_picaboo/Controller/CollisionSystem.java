
package io.github.projet_picaboo.Controller;

import com.badlogic.gdx.math.Rectangle;
import java.util.List;

/**
 *le systeme de colision pour le joueur, permet de deplacer sa hitbox et de gerer sa collision avec l'environnement
 */

public class CollisionSystem {


    /**
     * dicte si le joueur peux continuer a se deplacer dans une direction
     *
     * @param player l'objet joueur
     * @param dx position du joueur horizontale
     * @param dy position du joueur verticale
     * @param walls regroupe toutes les collisions des murs du jeu
     * @return true ou false (1/0) si le joueur peux continuer a bouger
     */
    public boolean canMove(Rectangle player, float dx, float dy,
                           List<Rectangle> walls) {
        //creer un nouveau rectangle pour la prochaine frame de la taille du joueur
        Rectangle nextPosition = new Rectangle(
            player.x + dx,
            player.y + dy,
            player.width,
            player.height
        );

        //detect si il y a coolision entre les deux rectangles wall et joueur
        for (Rectangle wall : walls) {
            if (nextPosition.overlaps(wall)) {
                return false;
            }
        }

        return true;
    }


    /**
     * permet de detecter si la collision du joueur depasse celle du monstre
     *
     * @param player la collision du joueur
     * @param monster la collision du monstre
     * @return true/false si le joueur est en collision avec un monstre ou non
     */
    public boolean toucheMonstre(Rectangle player, Rectangle monster) {
        return player.overlaps(monster);
    }


}
