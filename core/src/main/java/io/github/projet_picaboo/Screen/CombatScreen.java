package io.github.projet_picaboo.Screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import io.github.projet_picaboo.Main;
import io.github.projet_picaboo.Model.Entity.Monster;
import io.github.projet_picaboo.Model.Combat.Enemy;

import com.badlogic.gdx.Input;

public class CombatScreen extends ScreenAdapter {
    private final Main game; //le jeu(main) permet de changer d'ecran
    private final GameScreen retour; //l'ecran d'exploration sur la map
    private final Monster monstre; //le monstre combattu
    private final SpriteBatch batch; //dessiner le texte
    private final BitmapFont font; //police d'ecriture default de libgdx
    private final Enemy ennemi; //le combattant créé depuis monsters.json

    public CombatScreen(Main game, GameScreen retour, Monster monstre) {
        this.game=game;
        this.retour=retour;
        this.monstre=monstre;
        batch = new SpriteBatch();
        font = new BitmapFont();
        //TEMPORAIRE : en attendant getEnemyId() de Sarah et la propriété "enemy" de Sara
        //ennemi = game.getEnemyDatabase().create(monstre.getEnemyId());
        ennemi = game.getEnemyDatabase().create("slime");
    }

    @Override
    public void render(float delta) {
        //couleur de fond test pour l'ecran de combat
        ScreenUtils.clear(0.25f,0.05f,0.1f,1f);

        batch.begin();
        //affiche du texte pour l'interface de combat, on changeras plus tard (arnaud feras)
        font.draw(batch, "COMBAT !",280,300);

        //affiche  le nom et pv de l'enemi
        if (ennemi != null) {
            font.draw(batch, ennemi.getNom() + " : " + ennemi.getPv() + "/" + ennemi.getPvMax() + " PV", 250, 250);
        } else {
            font.draw(batch, "Ennemi inconnu (verifier 'enemy' dans Tiled)", 180, 250);
        }
        //test
        font.draw(batch, "Echap : gagner (test)",240,200);
        batch.end();

        //detecte si echap est appuyé
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            //test faire perdre tt les hp du monstre
            monstre.recevoirDegats(monstre.getPointsDeVie());
            //remetre l'ecran d'exploration
            game.setScreen(retour);
            //plus besoin de l'ecran de combat:
            dispose();
        }
    }
    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
    }

}
