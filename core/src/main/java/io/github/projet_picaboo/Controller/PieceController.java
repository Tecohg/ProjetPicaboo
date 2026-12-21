
package io.github.projet_picaboo.Controller;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.math.Rectangle;

import io.github.projet_picaboo.Model.Entity.Player;
import io.github.projet_picaboo.Model.Entity.Piece;

public class PieceController {

    public void update(Player player, Array<Piece> pieces) {

        for (Piece piece : pieces) {

            if (!piece.isRamassee()) {

                Rectangle pieceBounds = new Rectangle(
                    piece.getX(),
                    piece.getY(),
                    16,
                    16
                );

                if (player.getBounds().overlaps(pieceBounds)) {

                    player.gagnerPieces(piece.getValeur());
                    piece.ramasser();

                    System.out.println("Piece ramassee !");
                }
            }
        }
    }
}
