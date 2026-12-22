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

    private State state;
    private String message; //la dernière chose qui s'est passée, affichée à l'écran

    public Combat(Hero hero, Enemy enemy, List<CombatAction> heroActions) {
        this.hero = hero;
        this.enemy = enemy;
        this.heroActions = heroActions;
        this.defend = new Defend();
        this.enemyAction = new Attack();
        this.state = State.PLAYER_TURN;
        this.message = enemy.getNom() + " apparait !";
    }

    /** Le joueur fait une action*/
    public void playerUse(CombatAction action) {
        if (state != State.PLAYER_TURN) {
            return; //ce n'est pas au joueur de jouer
        }
        hero.setDefending(false); //la défense du tour précédent s'arrête quand on rejoue
        //l'action est faite sur l'enemi visé
        action.execute(hero, enemy);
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

    /** pour ne pas creer plusieurs fois d'objet defend on l'apelle avec une fonction simple */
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
        enemyAction.execute(enemy, hero);
        message = enemy.getNom() + " utilise " + enemyAction.getName();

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
