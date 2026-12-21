
package io.github.projet_picaboo.Controller;

import io.github.projet_picaboo.Model.Entity.Player;

public class RewardSystem {

    public void donnerRecompense(Player player, int experience, int pieces) {

        player.gagnerExperience(experience);
        player.gagnerPieces(pieces);

        System.out.println("Monstre vaincu !");
        System.out.println("XP gagnee : " + experience);
        System.out.println("Pieces gagnees : " + pieces);
    }
}
