package io.github.projet_picaboo;

import com.badlogic.gdx.Game;
import io.github.projet_picaboo.Loader.ActionDatabase;
import io.github.projet_picaboo.Loader.EnemyDatabase;
import io.github.projet_picaboo.Loader.HeroLoader;
import io.github.projet_picaboo.Model.Combat.Hero;
import io.github.projet_picaboo.Screen.GameScreen;

//stocke les données de tous les écrans puis affiche l'écran d'exploration au lancement
public class Main extends Game {

    private EnemyDatabase enemyDatabase;   //les stats des ennemis, lues une fois dans le JSON
    private ActionDatabase actionDatabase; //les actions de combat, lues une fois dans le JSON
    private ActionDatabase itemDatabase;   //les objets, au même format que les actions
    private Hero hero;                     //le héros, le même pour tous les combats

    //initialise les éléments au lancement du jeu
    @Override
    public void create() {
        hero = new HeroLoader().load("data/hero.json");
        actionDatabase = new ActionDatabase("data/actions.json");
        itemDatabase = new ActionDatabase("data/items.json");
        enemyDatabase = new EnemyDatabase("data/monsters.json", actionDatabase);
        //crée un nouvel écran qu'on met sur le main
        setScreen(new GameScreen(this));
    }

    /** @return la base de données des ennemis, utilisée par le système de combat */
    public EnemyDatabase getEnemyDatabase() {
        return enemyDatabase;
    }

    /** @return la base de données des actions de combat */
    public ActionDatabase getActionDatabase() {
        return actionDatabase;
    }

    /** @return la base de données des objets */
    public ActionDatabase getItemDatabase() {
        return itemDatabase;
    }

    /** @return le héros, partagé par tous les combats */
    public Hero getHero() {
        return hero;
    }

    //libère la mémoire
    @Override
    public void dispose() {
        getScreen().dispose();
    }
}
