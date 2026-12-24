package io.github.projet_picaboo;

import com.badlogic.gdx.Game;
import io.github.projet_picaboo.Loader.ActionDatabase;
import io.github.projet_picaboo.Loader.EnemyDatabase;
import io.github.projet_picaboo.Loader.HeroLoader;
import io.github.projet_picaboo.Model.Combat.Hero;
import io.github.projet_picaboo.Screen.GameScreen;

//stoque les données de tous les ecrans puis affiche l'ecran d'explo au lancement
public class Main extends Game {

    private EnemyDatabase enemyDatabase; //les stats des ennemis, lues une fois dans le JSON
    private ActionDatabase actionDatabase; //les actions de combat, lues une fois dans le JSON
    private Hero hero; //le héros, le même pour tous les combats

    //initialise les éléments au lancement du jeu
    @Override
    public void create() {
        hero = new HeroLoader().load("data/hero.json");
        actionDatabase = new ActionDatabase("data/actions.json");
        enemyDatabase = new EnemyDatabase("data/monsters.json", actionDatabase);
        //creer un nouvel ecran qu'on set sur le main
        setScreen(new GameScreen(this));
    }

    /** @return la base de données des ennemis, utilisée par le systeme de combat */
    public EnemyDatabase getEnemyDatabase() {
        return enemyDatabase;
    }

    /** @return la base de données des actions de combat */
    public ActionDatabase getActionDatabase() {
        return actionDatabase;
    }

    //libere la memoire
    @Override
    public void dispose() {
        getScreen().dispose();
    }

    /** @return le héros, partagé par tous les combats */
    public Hero getHero() {
        return hero;
    }
}
