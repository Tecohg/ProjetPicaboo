
package io.github.projet_picaboo.View;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import io.github.projet_picaboo.Model.Entity.Player;

public class PlayerHUD {

    private SpriteBatch batch;
    private BitmapFont font;

    public PlayerHUD() {
        batch = new SpriteBatch();
        font = new BitmapFont();
    }

    public void render(Player player) {
        batch.begin();

        font.draw(batch, "XP : " + player.getExperience(), 20, 460);
        font.draw(batch, "Pieces : " + player.getPieces(), 20, 440);

        batch.end();
    }

    public void dispose() {
        batch.dispose();
        font.dispose();
    }
}
