package io.github.projet_picaboo.Screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;

import java.util.ArrayList;
import java.util.List;

import io.github.projet_picaboo.Controller.CombatController;
import io.github.projet_picaboo.Main;
import io.github.projet_picaboo.Model.Combat.Attack;
import io.github.projet_picaboo.Model.Combat.Combat;
import io.github.projet_picaboo.Model.Combat.CombatAction;
import io.github.projet_picaboo.Model.Combat.Enemy;
import io.github.projet_picaboo.Model.Combat.Heal;
import io.github.projet_picaboo.Model.Combat.Hero;
import io.github.projet_picaboo.Model.Entity.Monster;
import io.github.projet_picaboo.View.CombatView;

/** Écran de combat : assemble le modèle (Combat), le contrôleur (clavier) et la vue (dessin). */
public class CombatScreen extends ScreenAdapter {

    private final Main game;            //le jeu (main), permet de changer d'ecran
    private final GameScreen retour;    //l'ecran d'exploration sur la map
    private final Monster monstre;      //le monstre de la carte qui a lancé le combat
    private final Combat combat;
    private final CombatController controller;
    private final CombatView view;

    public CombatScreen(Main game, GameScreen retour, Monster monstre) {
        this.game = game;
        this.retour = retour;
        this.monstre = monstre;

        //TEMPORAIRE : en attendant getEnemyId() de Sarah et la propriété "enemy" de Sara
        //Enemy ennemi = game.getEnemyDatabase().create(monstre.getEnemyId());
        Enemy ennemi = game.getEnemyDatabase().create("slime");
        if (ennemi == null) {
            ennemi = new Enemy("Inconnu", 1, 0, 0, 0); //évite un crash si l'identifiant est faux
        }

        Hero hero = game.getHero();
        List<CombatAction> actions = new ArrayList<>(); //le contenu du sous-menu "Action"
        actions.add(new Attack());
        actions.add(new Heal(hero.getPuissanceSoin()));

        combat = new Combat(hero, ennemi, actions);
        controller = new CombatController(combat);
        view = new CombatView();
    }

    @Override
    public void render(float delta) {
        //on regarde AVANT la mise à jour si le combat était fini,
        //pour que le Entrée qui termine le combat ne le quitte pas dans la même frame
        boolean etaitFini = combat.isOver();

        controller.update(delta);
        view.render(combat, controller);

        if (etaitFini && Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            finir();
        }
    }

    /** Applique le résultat du combat sur la carte, puis y retourne. */
    private void finir() {
        switch (combat.getState()) {
            case VICTORY:
                monstre.recevoirDegats(monstre.getPointsDeVie()); //le monstre disparaît de la carte
                retour.getPlayer().gagnerExperience(combat.getEnemy().getExperience());
                retour.getPlayer().gagnerPieces(combat.getEnemy().getPieces());
                break;
            case DEFEAT:
                //pour l'instant : le héros se relève avec tous ses PV (plus tard : écran de game over)
                combat.getHero().heal(combat.getHero().getPvMax());
                retour.ignorer(monstre);
                break;
            case FLED:
                retour.ignorer(monstre);
                break;
            default:
                break;
        }
        game.setScreen(retour);
        dispose();
    }

    @Override
    public void dispose() {
        view.dispose();
    }
}
