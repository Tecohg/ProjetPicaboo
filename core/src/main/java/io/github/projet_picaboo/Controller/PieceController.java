package io.github.projet_picaboo.Controller;

import java.util.List;

import io.github.projet_picaboo.Model.Entity.Piece;
import io.github.projet_picaboo.Model.Entity.Player;

public class PieceController {

    public void update(Player player, List<Piece> pieces) {

        for (Piece piece : pieces) {

            if (!piece.isRamassee()
                && player.getBounds().contains(piece.getX(), piece.getY())) {

                player.gagnerPieces(piece.getValeur());
                piece.ramasser();

                System.out.println("Piece ramassee !");
            }
        }
    }
}
