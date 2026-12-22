package io.github.projet_picaboo.View;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;

import io.github.projet_picaboo.Controller.CombatController;
import io.github.projet_picaboo.Model.Combat.Combat;
import io.github.projet_picaboo.Model.Combat.Combatant;

/** Dessine l'écran de combat : titre, combattants et barres de vie, message, menu. Ne modifie rien. */
public class CombatView {

    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont font = new BitmapFont();
    private final ShapeRenderer shapes = new ShapeRenderer();

    public void render(Combat combat, CombatController controller) {
        ScreenUtils.clear(0.12f, 0.08f, 0.15f, 1f);
        String[] options = controller.getOptions();
        boolean tourJoueur = combat.getState() == Combat.State.PLAYER_TURN;

        //formes : barres de vie et cases du menu
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        dessinerBarre(combat.getHero(), 40, 330);
        dessinerBarre(combat.getEnemy(), 400, 330);
        for (int i = 0; i < options.length; i++) {
            boolean choisie = tourJoueur && i == controller.getSelection();
            shapes.setColor(choisie ? Color.GOLDENROD : Color.DARK_GRAY);
            shapes.rect(caseX(i), 40, 130, 50);
        }
        shapes.end();

        //textes
        batch.begin();
        font.draw(batch, titre(combat), 260, 450);
        font.draw(batch, combat.getHero().getNom(), 40, 400);
        font.draw(batch, combat.getHero().getPv() + "/" + combat.getHero().getPvMax() + " PV", 40, 320);
        font.draw(batch, combat.getEnemy().getNom(), 400, 400);
        font.draw(batch, combat.getEnemy().getPv() + "/" + combat.getEnemy().getPvMax() + " PV", 400, 320);
        font.draw(batch, combat.getMessage(), 40, 260);
        for (int i = 0; i < options.length; i++) {
            font.draw(batch, options[i], caseX(i) + 12, 70);
        }
        if (combat.isOver()) {
            font.draw(batch, "Entree : continuer", 250, 150);
        } else if (controller.getMenu() == CombatController.Menu.ACTIONS) {
            font.draw(batch, "Echap : retour", 260, 150);
        }
        batch.end();
    }

    /** Barre de vie : fond gris, partie verte proportionnelle aux PV restants. */
    private void dessinerBarre(Combatant c, float x, float y) {
        shapes.setColor(Color.DARK_GRAY);
        shapes.rect(x, y, 200, 16);
        shapes.setColor(Color.FOREST);
        shapes.rect(x, y, 200f * c.getPv() / c.getPvMax(), 16);
    }

    private float caseX(int i) {
        return 20 + i * 155;
    }

    private String titre(Combat combat) {
        switch (combat.getState()) {
            case PLAYER_TURN: return "Tour du joueur";
            case ENEMY_TURN:  return "Tour de " + combat.getEnemy().getNom();
            case VICTORY:     return "Victoire !";
            case DEFEAT:      return "Defaite...";
            default:          return "Fuite";
        }
    }

    public void dispose() {
        batch.dispose();
        font.dispose();
        shapes.dispose();
    }
}
