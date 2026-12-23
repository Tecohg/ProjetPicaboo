package io.github.projet_picaboo.Controller;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

import io.github.projet_picaboo.Model.Combat.Combat;

/**
 * Lit le clavier pendant un combat : navigation dans le menu, choix des actions,
 * et déclenchement du tour de l'ennemi après un court délai.
 */
public class CombatController {

    /** Le menu affiché : le menu principal ou le sous-menu "Action". */
    public enum Menu { MAIN, ACTIONS }

    private static final String[] MAIN_OPTIONS = { "Action", "Defendre", "Item", "Fuir" };
    private static final float ENEMY_DELAY = 1f; //secondes avant que l'ennemi joue, pour lire le message

    private final Combat combat;
    private Menu menu = Menu.MAIN;
    private int selection = 0;      //la case choisie dans le menu affiché
    private float enemyTimer = 0;


    //constructeur
    public CombatController(Combat combat) {
        this.combat = combat;
    }

    /** À appeler à chaque frame. */
    public void update(float delta) {
        switch (combat.getState()) {
            case PLAYER_TURN:
                handleMenu();
                break;
            case ENEMY_TURN:
                enemyTimer += delta;
                if (enemyTimer >= ENEMY_DELAY) {
                    enemyTimer = 0;
                    combat.enemyTurn();
                }
                break;
            default:
                break; //combat terminé : c'est l'écran qui gère la sortie
        }
    }

    //verifie les inputs pour se deplacer dans le menu de combat
    private void handleMenu() {
        int nombre = getOptions().length;
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) {
            selection = (selection + 1) % nombre;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT)) {
            selection = (selection - 1 + nombre) % nombre;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) && menu == Menu.ACTIONS) {
            ouvrir(Menu.MAIN); //retour au menu principal
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            valider();
        }
    }

    //input pour valider la selection et dcp faire l'action
    private void valider() {
        if (menu == Menu.ACTIONS) {
            combat.playerUse(combat.getHeroActions().get(selection));
            ouvrir(Menu.MAIN);
            return;
        }
        switch (selection) {
            case 0: ouvrir(Menu.ACTIONS); break;   //Action
            case 1: combat.playerDefend(); break;  //Defendre
            case 2: break;                          //Item : pas encore disponible
            case 3: combat.playerFlee(); break;    //Fuir
            default: break;
        }
    }


    //ouvre le menu en entrée
    private void ouvrir(Menu nouveauMenu) {
        menu = nouveauMenu;
        selection = 0;
    }

    /** @return les noms des cases du menu affiché */
    public String[] getOptions() {
        if (menu == Menu.MAIN) {
            return MAIN_OPTIONS;
        }
        String[] noms = new String[combat.getHeroActions().size()];
        for (int i = 0; i < noms.length; i++) {
            noms[i] = combat.getHeroActions().get(i).getName();
        }
        return noms;
    }


    /**
     * @param i le numéro de la case
     * @return son coût en énergie (0 dans le menu principal)
     */
    public int getCoutEnergie(int i) {
        if (menu == Menu.MAIN) {
            return 0;
        }
        return combat.getHeroActions().get(i).getEnergyCost();
    }

    /**
     * @param i le numéro de la case
     * @return vrai si cette case peut être choisie maintenant
     */
    public boolean estDisponible(int i) {
        if (menu == Menu.MAIN) {
            return i != 2; //la case Item n'est pas encore disponible
        }
        return combat.getHero().hasEnergy(getCoutEnergie(i));
    }

    //getters
    public Menu getMenu() { return menu; }
    public int getSelection() { return selection; }
}
