package io.github.projet_picaboo.View;

import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;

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
    private static final int HEIGHT = 110;
    private static final int PADDING = 15;

    private final ShapeRenderer shapes = new ShapeRenderer();
    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont font = new BitmapFont();
    /**
     * la boîte ne bouge pas avec la caméra
     */
    private final Matrix4 projection = new Matrix4().setToOrtho2D(0, 0, 640, 480);

   /**
     * Le fond
     * @param name le nom
     * @param line la réplique
     */
    public void render(String name, String line) {
        shapes.setProjectionMatrix(projection);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(Color.BLACK);
        shapes.rect(MARGIN, MARGIN, WIDTH, HEIGHT);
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
     * Libère ce qui doit l'être
     */
    public void dispose() {
        shapes.dispose();
        batch.dispose();
        font.dispose();
    }
}
