package io.github.projet_picaboo;


import com.badlogic.gdx.Game;
import io.github.projet_picaboo.Screen.GameScreen;

//--------------------Sarah--------------------------
// import io.github.projet_picaboo.Loader.MonsterLoader;

//---------------------------------------------------

/** {@link com.badlogic.gdx.ApplicationListener} test */
public class Main extends Game {

    //initialise les éléments au lancement du jeu
    @Override
    public void create() {
        //creer un nouvel ecran qu'on set sur le main
        setScreen(new GameScreen(this));
    }
    //libere la memoire
    @Override
    public void dispose() {
        getScreen().dispose();
    }
}
