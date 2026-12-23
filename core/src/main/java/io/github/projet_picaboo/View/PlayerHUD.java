
package io.github.projet_picaboo.View;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import io.github.projet_picaboo.Model.Entity.Player;

/** Affiche l'expérience et les pièces du joueur en haut à gauche de l'écran. */
public class PlayerHUD {

    private SpriteBatch batch;
    private BitmapFont font;

    /** Prépare le dessin du texte. */
    public PlayerHUD() {
        batch = new SpriteBatch();
        font = new BitmapFont();
    }

    /** Dessine l'expérience et les pièces de ce joueur. */
    public void render(Player player) {
        batch.begin();

        font.draw(batch, "XP : " + player.getExperience(), 20, 460);
        font.draw(batch, "Pieces : " + player.getPieces(), 20, 440);

        batch.end();
    }

    /** Libère la mémoire graphique. */
    public void dispose() {
        batch.dispose();
        font.dispose();
    }
}
