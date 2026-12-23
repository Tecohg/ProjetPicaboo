package io.github.projet_picaboo.Model.Combat;

import java.util.List;

/**
 * Déroulement d'un combat au tour par tour entre le héros et un ennemi.
 * Ne dessine rien : la vue lit l'état et le message, le contrôleur appelle les méthodes.
 */
public class Combat {

    /** Les étapes possibles d'un combat. */
    public enum State { PLAYER_TURN, ENEMY_TURN, VICTORY, DEFEAT, FLED }

    private final Hero hero;
    private final Enemy enemy;
    private final List<CombatAction> heroActions; //le contenu du sous-menu "Action"
    private final CombatAction defend;            //la case "Defendre"

    private final CombatAction enemyAction;       //pour l'instant le monstre attaque toujours (plus tard : MonsterBehavior)

    /**
     *  state c'est l'etat actuel de la partie, qui n'est donc pas final car il change constement
     */
    private State state;
    /**
     * affiche la derniere action effectuée ou l'etat de la partie
     */
    private String message;


    /**
     * Constructeur, initialise aussi le message par "<nom d'enemi> apparait!"
     * @param hero reçois les objets hero
     * @param enemy reçois les objets enemy
     * @param heroActions les actions disponibles pour le hero
     * @param defend l'action de la case "Defendre"
     */
    public Combat(Hero hero, Enemy enemy, List<CombatAction> heroActions, CombatAction defend) {
        this.hero = hero;
        this.enemy = enemy;
        this.heroActions = heroActions;
        this.defend = defend;
        this.enemyAction = new Attack();
        this.state = State.PLAYER_TURN;
        this.message = enemy.getNom() + " apparait !";
        //chaque combat repart de zéro pour l'énergie et la défense
        hero.debutCombat();
        enemy.debutCombat();
    }

    /**
     * Cette fonction permet au joueur d'effectuer une action pendant son tour, de plus elle verifie si l'enemi est mort ou non,
     * a la fin elle laisse le tour a l'enemi
     * @param action c'est l'action selectionée par le joueur qui vas etre effectuée si c'est bien son tour
     */
    public void playerUse(CombatAction action) {
        if (state != State.PLAYER_TURN) {
            return; //ce n'est pas au joueur de jouer
        }
        //l'action coûte trop cher : on reste sur le tour du joueur
        if (!hero.hasEnergy(action.getEnergyCost())) {
            message = "Pas assez d'energie pour " + action.getName();
            return;
        }
        //nouveau tour, donc on arrête de défendre
        hero.setDefending(false);
        //on paie l'énergie, on fait l'action, puis on gagne l'énergie de l'action
        hero.spendEnergy(action.getEnergyCost());
        action.execute(hero, enemy);
        hero.gainEnergy(action.getEnergyGain());
        //affichage de quel action est faite
        message = hero.getNom() + " utilise " + action.getName();


        //si l'enemi est mort alors on fait gagner le joueur puis on mets state victory pour changer d'ecran, sinon c'est le tour d'enemi
        if (enemy.isKO()) {
            state = State.VICTORY;
            message = enemy.getNom() + " est vaincu !";
        } else {
            state = State.ENEMY_TURN;
        }
    }

    /** pour ne pas creer plusieurs fois d'objet defend on l'apelle avec une fonction simple
     *elle active juste la defense
     */
    public void playerDefend() {
        playerUse(defend);
    }

    /** Le héros prend la fuite : le combat s'arrête sans vainqueur. */
    public void playerFlee() {
        if (state != State.PLAYER_TURN) {
            return;
        }
        state = State.FLED;
        message = hero.getNom() + " prend la fuite !";
    }

    /** Le tour de l'ennemi : appelé par le contrôleur quand c'est à lui de jouer. */
    public void enemyTurn() {
        if (state != State.ENEMY_TURN) {
            return;
        }
        //execute l'action de l'enemi, pour l'instant c'est une attaque basique mais plus tard ce seras dirigé par son behavior
        enemyAction.execute(enemy, hero);
        message = enemy.getNom() + " utilise " + enemyAction.getName();
        //verifie si le joueur est mort puis change la partie d'état
        if (hero.isKO()) {
            state = State.DEFEAT;
            message = hero.getNom() + " est K.O...";
        } else {
            state = State.PLAYER_TURN;
        }
    }

    /** @return vrai si le combat est terminé (victoire, défaite ou fuite) */
    public boolean isOver() {
        return state == State.VICTORY || state == State.DEFEAT || state == State.FLED;
    }

    //getters
    public Hero getHero() { return hero; }
    public Enemy getEnemy() { return enemy; }
    public List<CombatAction> getHeroActions() { return heroActions; }
    public State getState() { return state; }
    public String getMessage() { return message; }
}
