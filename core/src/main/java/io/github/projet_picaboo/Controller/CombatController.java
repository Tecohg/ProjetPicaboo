package io.github.projet_picaboo.Controller;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

import io.github.projet_picaboo.Model.Combat.Combat;

import java.util.List;

/**
 * Lit le clavier pendant un combat : navigation dans le menu, choix des actions et des objets,
 * et déclenchement du tour de l'ennemi après un court délai.
 */
public class CombatController {

    /** Le menu affiché : le menu principal, le sous-menu "Action" ou le sous-menu "Item". */
    public enum Menu { MAIN, ACTIONS, ITEMS }

    private static final String[] MAIN_OPTIONS = { "Action", "Defendre", "Item", "Fuir" };
    private static final float ENEMY_DELAY = 1f; //secondes avant que l'ennemi joue, pour lire le message

    private final Combat combat;
    private Menu menu = Menu.MAIN;
    private int selection = 0;      //la case choisie dans le menu affiché
    private float enemyTimer = 0;
    public static final int CASES_PAR_PAGE = 4; //le nombre de cases qui tiennent à l'écran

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

    //vérifie les touches pour se déplacer dans le menu de combat
    private void handleMenu() {
        int nombre = getOptions().length;
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT)) {
            selection = (selection + 1) % nombre;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT)) {
            selection = (selection - 1 + nombre) % nombre;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE) && menu != Menu.MAIN) {
            ouvrir(Menu.MAIN); //retour au menu principal
        }
        if (ValidationInput.isPressed() && estDisponible(selection)) {
            valider();
        }
    }

    //valide la case choisie
    private void valider() {
        if (menu == Menu.ACTIONS) {
            combat.playerUse(combat.getHeroActions().get(selection));
            ouvrir(Menu.MAIN);
            return;
        }
        if (menu == Menu.ITEMS) {
            combat.playerUseItem(combat.getObjetsDisponibles().get(selection));
            ouvrir(Menu.MAIN);
            return;
        }
        switch (selection) {
            case 0: ouvrir(Menu.ACTIONS); break;   //Action
            case 1: combat.playerDefend(); break;  //Defendre
            case 2: ouvrir(Menu.ITEMS); break;     //Item
            case 3: combat.playerFlee(); break;    //Fuir
            default: break;
        }
    }

    //ouvre un menu, avec la première case choisie
    private void ouvrir(Menu nouveauMenu) {
        menu = nouveauMenu;
        selection = 0;
    }

    /** @return les noms des cases du menu affiché */
    public String[] getOptions() {
        if (menu == Menu.ACTIONS) {
            String[] noms = new String[combat.getHeroActions().size()];
            for (int i = 0; i < noms.length; i++) {
                noms[i] = combat.getHeroActions().get(i).getName();
            }
            return noms;
        }
        if (menu == Menu.ITEMS) {
            List<String> ids = combat.getObjetsDisponibles();
            String[] noms = new String[ids.size()];
            for (int i = 0; i < noms.length; i++) {
                String id = ids.get(i);
                noms[i] = combat.getObjet(id).getName() + " x" + combat.getHero().getQuantite(id);
            }
            return noms;
        }
        return MAIN_OPTIONS;
    }

    /**
     * @param i le numéro de la case
     * @return son coût en énergie (0 hors du sous-menu "Action", les objets sont gratuits)
     */
    public int getCoutEnergie(int i) {
        if (menu != Menu.ACTIONS) {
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
            return i != 2 || !combat.getObjetsDisponibles().isEmpty(); //Item grisé si l'inventaire est vide
        }
        if (menu == Menu.ITEMS) {
            return true;
        }
        return combat.getHero().hasEnergy(getCoutEnergie(i));
    }

    public Menu getMenu() { return menu; }
    public int getSelection() { return selection; }

    /** @return le numéro de la première case de la page affichée (0, 4, 8...) */
    public int getPremiereCase() {
        return selection - selection % CASES_PAR_PAGE;
    }

    private static boolean toutLeBas; // static : gardé d'un combat à l'autre

    /** @return vrai si l'interface occupe toute la largeur */
    public static boolean isToutLeBas() {
        return toutLeBas;
    }

    /** Passe du coin à toute la largeur, et inversement. */
    public static void changerDisposition() {
        toutLeBas = !toutLeBas;
    }

    /**
     * Applique la disposition d'une sauvegarde.
     * @param valeur vrai pour occuper toute la largeur
     */
    public static void setToutLeBas(boolean valeur) {
        toutLeBas = valeur;
    }
}
