
package io.github.projet_picaboo.Controller;

import io.github.projet_picaboo.Model.Entity.Player;
import io.github.projet_picaboo.Model.Entity.Monster;

public class RewardSystem {

    public void donnerRecompense(Player player, Monster monster) {

        if (monster.estVaincu() && !monster.isRecompenseDonnee()) {

            player.gagnerExperience(monster.getExperience());
            player.gagnerPieces(monster.getPieces());

            monster.setRecompenseDonnee(true);

            System.out.println("Monstre vaincu !");
            System.out.println("Experience gagnee : " + monster.getExperience());
            System.out.println("Pieces gagnees : " + monster.getPieces());
        }
    }
}
