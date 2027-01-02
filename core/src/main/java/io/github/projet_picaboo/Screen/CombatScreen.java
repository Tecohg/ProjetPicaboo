package io.github.projet_picaboo.Screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.utils.ScreenUtils;
import io.github.projet_picaboo.Controller.CombatController;
import io.github.projet_picaboo.Main;
import io.github.projet_picaboo.Model.Combat.*;
import io.github.projet_picaboo.Model.Entity.Monster;
import io.github.projet_picaboo.View.CombatView;
import io.github.projet_picaboo.Controller.ValidationInput;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import io.github.projet_picaboo.Loader.DropLoader;

/**
 * Écran de combat, affiché quand le joueur touche un monstre.
 * Il relie les règles du combat (Combat), le clavier (CombatController) et l'affichage (CombatView).
 * À la fin du combat, il ramène le joueur sur la carte.
 *
 * @author Raphaël
 */
public class CombatScreen extends ScreenAdapter {

    private final Main game;            //le jeu, permet de changer d'écran
    private final GameScreen retour;    //l'écran de la carte, pour y revenir
    private final Monster monstre;      //le monstre de la carte qui a lancé le combat
    private final Combat combat;        //les règles du combat
    private final CombatController controller; //lit le clavier
    private final CombatView view;      //dessine l'écran

    /**
     * Prépare le combat contre le monstre touché.
     * Les stats de l'ennemi viennent de monsters.json.
     *
     * @param game le jeu, qui donne le héros et les stats des ennemis
     * @param retour l'écran de la carte, où on revient après le combat
     * @param monstre le monstre de la carte qui a lancé le combat
     */
    public CombatScreen(Main game, GameScreen retour, Monster monstre) {
        this.game = game;
        this.retour = retour;
        this.monstre = monstre;

        //l'ennemi est choisi dans Tiled (propriété "enemy"), ses stats viennent de monsters.json
        Enemy ennemi = game.getEnemyDatabase().create(monstre.getEnemyId());
        if (ennemi == null) {
            ennemi = new Enemy("Inconnu", 1, 0, 0, 0); //évite un crash si l'identifiant est faux
        }

        Hero hero = game.getHero();
        //le sous-menu "Action" : les actions du héros, créées depuis actions.json
        List<CombatAction> actions = new ArrayList<>();
        for (String id : hero.getActionIds()) {
            CombatAction action = game.getActionDatabase().create(id);
            if (action != null) {
                actions.add(action);
            }
        }
        if (actions.isEmpty()) {
            actions.add(EffectAction.attaqueDeBase()); //au moins une attaque, pour que le combat reste jouable
        }

        //la case "Defendre", elle aussi définie dans actions.json
        CombatAction defense = game.getActionDatabase().create("defend");
        if (defense == null) {
            defense = EffectAction.defenseDeBase();
        }

        //les objets de l'inventaire du héros, créés depuis items.json
        Map<String, CombatAction> objets = new LinkedHashMap<>();
        for (String id : hero.getInventaire().keySet()) {
            CombatAction objet = game.getItemDatabase().create(id);
            if (objet != null) {
                objets.put(id, objet);
            }
        }

        combat = new Combat(hero, ennemi, actions, defense, objets);
        controller = new CombatController(combat);
        view = new CombatView();
        //affichage Sprites
        view.setSprites(retour.getHeroSprite(), retour.getMonsterSprite(monstre));
    }

    /**
     * Fait avancer le combat et le dessine, à chaque frame.
     * Quand le combat est fini, Entrée ramène sur la carte.
     *
     * @param delta le temps écoulé depuis la frame précédente, en secondes
     */
    @Override
    public void render(float delta) {
        //on regarde si le combat était déjà fini AVANT la mise à jour,
        //sinon le Entrée qui donne le dernier coup ferait aussi quitter l'écran tout de suite
        boolean etaitFini = combat.isOver();

        controller.update(delta);
        ScreenUtils.clear(0f, 0f, 0f, 1f);
        retour.renderCombatBackground(monstre);
        view.render(combat, controller);

        if (etaitFini && ValidationInput.isPressed()) {
            finir();
        }
    }

    /**
     * Applique le résultat du combat, puis revient sur la carte.
     * En cas de victoire, le monstre disparaît et le joueur gagne de l'XP et des pièces.
     * En cas de défaite ou de fuite, le monstre reste, mais ne relance pas de combat
     * tant que le joueur le touche encore.
     */
    private void finir() {
        switch (combat.getState()) {
            case VICTORY:
                monstre.recevoirDegats(monstre.getPointsDeVie()); //le monstre disparaît de la carte
                retour.getPlayer().gagnerExperience(combat.getEnemy().getExperience());
                retour.getPlayer().gagnerPieces(combat.getEnemy().getPieces());
                for (String objet : new DropLoader().roll("data/monsters.json", monstre.getEnemyId())) {
                    boolean connu = game.getItemDatabase().create(objet) != null;
                    if (connu) {
                        combat.getHero().ajouterObjet(objet, 1);
                    }
                }
                break;
            case DEFEAT:
                combat.getHero().heal(combat.getHero().getPvMax()); //le héros récupère tous ses PV
                retour.ignorer(monstre);
                break;
            case FLED:
                retour.ignorer(monstre);
                break;
            default:
                break;
        }
        game.setScreen(retour);
        dispose(); //l'écran de combat ne sert plus
    }

    /** Libère la mémoire utilisée par l'affichage du combat. */
    @Override
    public void dispose() {
        view.dispose();
    }
}
