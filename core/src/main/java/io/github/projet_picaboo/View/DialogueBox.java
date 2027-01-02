package io.github.projet_picaboo.View;

import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.Array;
import io.github.projet_picaboo.Model.Dialogue.Choice;
import com.badlogic.gdx.utils.Align;

/**
 * Affiche le texte sur l'écran.
 */
public class DialogueBox {

    /**
     * A QUOI RESSEMBLE LA BOITE
     * Dimensions
     */
    private static final int MARGIN = 20;
    private static final int WIDTH = 600;
    private static final int HEIGHT = 150;
    private static final int PADDING = 15;

    private final ShapeRenderer shapes = new ShapeRenderer();
    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont font = new BitmapFont();
    /**
     * la boîte ne bouge pas avec la caméra
     */
    private final Matrix4 projection = new Matrix4().setToOrtho2D(0, 0, 640, 480);

   /**
     * Affiche un titre et un texte.
     * @param name le nom
     * @param line la réplique
     */
    public void render(String name, String line) {
        shapes.setProjectionMatrix(projection);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        // Un rectangle blanc, puis un noir un peu plus petit : cela fait le contour
        shapes.setColor(Color.WHITE);
        roundedRect(MARGIN, MARGIN, WIDTH, HEIGHT, 16);
        shapes.setColor(Color.BLACK);
        roundedRect(MARGIN + 3, MARGIN + 3, WIDTH - 6, HEIGHT - 6, 13);
        shapes.end();

        batch.setProjectionMatrix(projection);
        batch.begin();
        int x = MARGIN + PADDING;
        int top = MARGIN + HEIGHT - PADDING;
        font.draw(batch, name, x, top);
        // Le dernier "true" active le retour à la ligne automatique
        font.draw(batch, line, x, top - 30, WIDTH - 2 * PADDING, -1, true);
        batch.end();
    }

    /**
     * Affiche les choix sous la réplique.
     * @param choices   choix proposés
     * @param selection numéro du choix surligné
     */
    public void renderChoices(Array<Choice> choices, int selection) {
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(Color.GRAY);
        shapes.rect(MARGIN + PADDING, 90, WIDTH - 2 * PADDING, 2);
        shapes.end();
        batch.begin();
        for (int i = 0; i < choices.size; i++) {
            font.setColor(i == selection ? Color.GREEN : Color.WHITE);
            int pas = choices.size > 3 ? 16 : 20;
            font.draw(batch, choices.get(i).getText(), MARGIN + PADDING, 80 - i * pas);
        }
        font.setColor(Color.WHITE);
        batch.end();
    }

    // Rectangle aux coins arrondis : deux rectangles en croix et un cercle par coin
    private void roundedRect(float x, float y, float width, float height, float radius) {
        shapes.rect(x + radius, y, width - 2 * radius, height);
        shapes.rect(x, y + radius, width, height - 2 * radius);
        shapes.circle(x + radius, y + radius, radius);
        shapes.circle(x + width - radius, y + radius, radius);
        shapes.circle(x + radius, y + height - radius, radius);
        shapes.circle(x + width - radius, y + height - radius, radius);
    }

    /**
     * Affiche un menu centré, qui défile au-delà de quatre options.
     *
     * @param title     titre du menu
     * @param choices   options du menu
     * @param selection numéro de l'option surlignée
     */
    public void renderMenu(String title, Array<Choice> choices, int selection) {
        render(title, ""); // la boîte et le titre

        int top = MARGIN + HEIGHT - PADDING;
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(Color.GRAY);
        shapes.rect(MARGIN + PADDING, top - 22, WIDTH - 2 * PADDING, 2);
        shapes.end();

        int visible = 4;
        // La fenêtre descend quand la sélection dépasse la dernière ligne visible
        int first = Math.max(0, selection - visible + 1);

        batch.begin();
        for (int i = first; i < Math.min(first + visible, choices.size); i++) {
            font.setColor(i == selection ? Color.GREEN : Color.WHITE);
            font.draw(batch, choices.get(i).getText(),
                MARGIN, top - 32 - (i - first) * 22, WIDTH, Align.center, false);
        }
        font.setColor(Color.WHITE);
        if (first > 0) {
            font.draw(batch, "^", MARGIN + WIDTH - 30, top - 32);
        }
        if (first + visible < choices.size) {
            font.draw(batch, "v", MARGIN + WIDTH - 30, top - 98);
        }
        batch.end();
    }

    /**
     * Libère la mémoire graphique.
     */
    public void dispose() {
        shapes.dispose();
        batch.dispose();
        font.dispose();
    }
}
