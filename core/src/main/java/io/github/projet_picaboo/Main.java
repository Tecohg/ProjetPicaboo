package io.github.projet_picaboo;

import com.badlogic.gdx.Game;

import io.github.projet_picaboo.Loader.EnemyDatabase;
import io.github.projet_picaboo.Screen.GameScreen;

//stoque les données de tous les ecrans puis affiche l'ecran d'explo au lancement
public class Main extends Game {

    private EnemyDatabase enemyDatabase; //les stats des ennemis, lues une fois dans le JSON

    //initialise les éléments au lancement du jeu
    @Override
    public void create() {
        enemyDatabase = new EnemyDatabase("data/monsters.json");
        //creer un nouvel ecran qu'on set sur le main
        setScreen(new GameScreen(this));
    }

    /** @return la base de données des ennemis, utilisée par le systeme de combat */
    public EnemyDatabase getEnemyDatabase() {
        return enemyDatabase;
    }

    //libere la memoire
    @Override
    public void dispose() {
        getScreen().dispose();
    }
}
