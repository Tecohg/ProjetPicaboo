package io.github.projet_picaboo.View;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Align;
import io.github.projet_picaboo.Controller.CombatController;
import io.github.projet_picaboo.Model.Combat.Combat;
import io.github.projet_picaboo.Model.Combat.Combatant;
import io.github.projet_picaboo.Model.Combat.Status.StatusEffect;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Matrix4;

/**
 * Vue de l'écran de combat (le « V » du MVC) : dessine le titre du tour, les combattants
 * avec leurs barres de vie, le dernier message et les cases du menu.
 * Elle ne fait que lire le {@link Combat} et le {@link CombatController} : elle ne modifie jamais le combat.
 */
public class CombatView {

    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont font = new BitmapFont();
    private final ShapeRenderer shapes = new ShapeRenderer();

    //Arnaud
    private TextureRegion heroSprite;
    private TextureRegion enemySprite;
    private final Matrix4 projection = new Matrix4();
    private float zone; // largeur occupée par l'interface

    /**
     * Choisit les images des combattants. La vue ne les libère pas.
     *
     * @param hero  image du héros
     * @param enemy image de l'ennemi
     */
    public void setSprites(TextureRegion hero, TextureRegion enemy) {
        heroSprite = hero;
        enemySprite = enemy;
    }

    /**
     * Dessine tout l'écran de combat. À appeler à chaque frame.
     * Les formes (barres de vie, cases) sont dessinées d'abord, puis les textes par-dessus.
     *
     * @param combat     le combat à afficher (combattants, PV, état, message)
     * @param controller le contrôleur, pour savoir quel menu est ouvert et quelle case est choisie
     */
    public void render(Combat combat, CombatController controller) {
        float largeur = Gdx.graphics.getWidth();
        zone = CombatController.isToutLeBas() ? largeur : largeur / 2;
        float moitie = zone;
        float droite = moitie - 40 - largeurBarre(); // colonne de l'ennemi
        font.getData().setScale(1.4f);
        projection.setToOrtho2D(0, 0, largeur, Gdx.graphics.getHeight());
        shapes.setProjectionMatrix(projection);
        batch.setProjectionMatrix(projection);
        String[] options = controller.getOptions();
        boolean tourJoueur = combat.getState() == Combat.State.PLAYER_TURN;

        //formes : barres de vie et cases du menu
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        dessinerBarre(combat.getHero(), 40, 330);
        dessinerBarre(combat.getEnemy(), droite, 330);
        dessinerEnergie(combat.getHero(), 40, 290);
        dessinerEnergie(combat.getEnemy(), droite, 290);
        int premiere = controller.getPremiereCase();
        for (int k = 0; k < CombatController.CASES_PAR_PAGE && premiere + k < options.length; k++) {
            int i = premiere + k; //le numéro de la case dans la liste complète
            boolean choisie = tourJoueur && i == controller.getSelection();
            if (choisie) {
                shapes.setColor(Color.GOLDENROD);
            } else if (controller.estDisponible(i)) {
                shapes.setColor(Color.DARK_GRAY);
            } else {
                shapes.setColor(0.18f, 0.18f, 0.18f, 1f); //case grisée
            }
            shapes.rect(caseX(k), 40, pasCase() - 10, 50); //k : la position à l'écran
        }
        shapes.end();

        //textes
        batch.begin();
        //Ajout des Sprites
        if (heroSprite != null) {
            batch.draw(heroSprite, 40, 110, 96, 96);
        }
        if (enemySprite != null) {
            batch.draw(enemySprite, droite, 110, 96, 96);
        }
        //Fin de l'ajout des sprites
        font.draw(batch, titre(combat), 0, 450, moitie, Align.center, false);
        font.draw(batch, combat.getHero().getNom(), 40, 400);
        font.draw(batch, combat.getHero().getPv() + "/" + combat.getHero().getPvMax() + " PV", 40, 320);
        font.draw(batch, combat.getHero().getEnergie() + "/" + combat.getHero().getEnergieMax() + " EN", 40, 280);
        font.draw(batch, combat.getEnemy().getEnergie() + "/" + combat.getEnemy().getEnergieMax() + " EN", droite, 280);
        font.draw(batch, combat.getEnemy().getNom(), droite, 400);
        font.draw(batch, combat.getEnemy().getPv() + "/" + combat.getEnemy().getPvMax() + " PV", droite, 320);
        font.draw(batch, combat.getMessage(), 40, 260, moitie - 80, Align.left, true); //revient à la ligne après 560 px
        dessinerStatuts(combat.getHero(), 40, 380);
        dessinerStatuts(combat.getEnemy(), droite, 380);
        for (int k = 0; k < CombatController.CASES_PAR_PAGE && premiere + k < options.length; k++) {
            int i = premiere + k;
            font.setColor(controller.estDisponible(i) ? Color.WHITE : Color.GRAY);
            font.draw(batch, options[i], caseX(k) + 12, 75);
            int cout = controller.getCoutEnergie(i);
            if (cout > 0) {
                font.draw(batch, cout + " EN", caseX(k) + 12, 55); //le coût, sous le nom
            }
        }
        font.setColor(Color.WHITE);
        //des flèches s'il y a d'autres pages
        if (premiere > 0) {
            font.draw(batch, "<", 6, 72);
        }
        if (premiere + CombatController.CASES_PAR_PAGE < options.length) {
            font.draw(batch, ">", moitie  - 14, 72);
        }
        font.setColor(Color.WHITE);
        batch.end();
    }

    /**
     * Dessine une barre de vie : un fond gris, et une partie verte proportionnelle aux PV restants.
     *
     * @param c le combattant dont on affiche les PV
     * @param x la position horizontale de la barre, en pixels de la fenêtre
     * @param y la position verticale de la barre, en pixels de la fenêtre
     */
    private void dessinerBarre(Combatant c, float x, float y) {
        shapes.setColor(Color.DARK_GRAY);
        shapes.rect(x, y, largeurBarre(), 16);
        shapes.setColor(Color.FOREST);
        shapes.rect(x, y, largeurBarre() * c.getPv() / c.getPvMax(), 16);
    }

    /** Barre d'énergie : fond gris, partie bleue proportionnelle à l'énergie actuelle. */
    private void dessinerEnergie(Combatant c, float x, float y) {
        shapes.setColor(Color.DARK_GRAY);
        shapes.rect(x, y, largeurBarre(), 10);
        if (c.getEnergieMax() > 0) {
            shapes.setColor(Color.ROYAL);
            shapes.rect(x, y, largeurBarre() * c.getEnergie() / c.getEnergieMax(), 10);
        }
    }

    /** Écrit les statuts du combattant et leurs tours restants, ex. "Poison (2)  Etourdi (1)". */
    private void dessinerStatuts(Combatant c, float x, float y) {
        StringBuilder texte = new StringBuilder();
        for (StatusEffect statut : c.getStatuts()) {
            texte.append(statut.getNom()).append(" (").append(statut.getToursRestants()).append(")  ");
        }
        font.draw(batch, texte.toString(), x, y);
    }

    /** @return vrai si la zone est trop étroite pour quatre cases alignées */
    private boolean petiteFenetre() {
        return zone < 500;
    }

    /** @return l'écart entre deux cases voisines */
    private float pasCase() {
        return (zone - 30) / (petiteFenetre() ? 2 : 4);
    }

    /** @return la largeur des barres : 17,5 % de la fenêtre */
    private float largeurBarre() {
        return Gdx.graphics.getWidth() * 0.175f;
    }

    /** @return la position horizontale de la case i */
    private float caseX(int i) {
        return 20 + i * pasCase();
    }

    /**
     * @param combat le combat en cours
     * @return le titre affiché en haut de l'écran selon l'état du combat (tour du joueur, victoire...)
     */
    private String titre(Combat combat) {
        switch (combat.getState()) {
            case PLAYER_TURN: return "Tour du joueur";
            case ENEMY_TURN:  return "Tour de " + combat.getEnemy().getNom();
            case VICTORY:     return "Victoire !";
            case DEFEAT:      return "Defaite...";
            default:          return "Fuite";
        }
    }


    /** Libère la mémoire graphique (pinceaux et police). À appeler quand l'écran de combat se ferme. */
    public void dispose() {
        batch.dispose();
        font.dispose();
        shapes.dispose();
    }
}
