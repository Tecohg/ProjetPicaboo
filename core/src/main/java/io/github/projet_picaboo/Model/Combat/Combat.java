package io.github.projet_picaboo.Model.Combat;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Déroulement d'un combat au tour par tour entre le héros et un ennemi.
 * Au début du tour de chacun, ses statuts agissent (poison, régénération), et il passe son tour s'il est étourdi.
 * Ne dessine rien : la vue lit l'état et le message, le contrôleur appelle les méthodes.
 */
public class Combat {

    /** Les étapes possibles d'un combat. */
    public enum State { PLAYER_TURN, ENEMY_TURN, VICTORY, DEFEAT, FLED }

    private final Hero hero;
    private final Enemy enemy;
    private final List<CombatAction> heroActions; //le contenu du sous-menu "Action"
    private final CombatAction defend;            //la case "Defendre"

    private State state;     //l'étape actuelle du combat
    private String message;  //ce qui vient de se passer, affiché à l'écran
    private final Map<String, CombatAction> objets; //clé de l'objet -> ce qu'il fait

    /** Combat sans objets (utilisé par CombatTest). */
    public Combat(Hero hero, Enemy enemy, List<CombatAction> heroActions, CombatAction defend) {
        this(hero, enemy, heroActions, defend, new LinkedHashMap<>());
    }

    /**
     * @param hero le héros
     * @param enemy l'ennemi
     * @param heroActions les actions disponibles pour le héros
     * @param defend l'action de la case "Defendre"
     */
    public Combat(Hero hero, Enemy enemy, List<CombatAction> heroActions, CombatAction defend, Map<String, CombatAction> objets) {
        this.hero = hero;
        this.enemy = enemy;
        this.heroActions = heroActions;
        this.defend = defend;
        this.state = State.PLAYER_TURN;
        this.message = enemy.getNom() + " apparait !";
        this.objets = objets;
        //chaque combat repart de zéro pour l'énergie, la défense et les statuts
        hero.debutCombat();
        enemy.debutCombat();
    }

    /**
     * Le héros utilise une action pendant son tour. Si l'ennemi tombe à 0 PV, c'est une victoire,
     * sinon c'est au tour de l'ennemi.
     *
     * @param action l'action choisie par le joueur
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
        String resultat = action.execute(hero, enemy);
        hero.gainEnergy(action.getEnergyGain());
        message = hero.getNom() + " utilise " + action.getName() + " : " + resultat;

        finTourJoueur();
    }

    /**
     * Le héros utilise un objet de son inventaire : il est perdu, et ça prend le tour.
     *
     * @param id la clé de l'objet dans items.json
     */
    public void playerUseItem(String id) {
        CombatAction objet = objets.get(id);
        if (state != State.PLAYER_TURN || objet == null || !hero.retirerObjet(id)) {
            return;
        }
        hero.setDefending(false);
        String resultat = objet.execute(hero, enemy);
        message = hero.getNom() + " utilise " + objet.getName() + " : " + resultat;
        finTourJoueur();
    }

    /** Après l'action du héros : victoire si l'ennemi est à 0 PV, sinon c'est à l'ennemi. */
    private void finTourJoueur() {
        if (enemy.isKO()) {
            state = State.VICTORY;
            message = enemy.getNom() + " est vaincu !";
        } else {
            state = State.ENEMY_TURN;
        }
    }

    /** @return les clés des objets que le héros peut utiliser maintenant (il en a, et ils existent) */
    public List<String> getObjetsDisponibles() {
        List<String> ids = new ArrayList<>();
        for (String id : hero.getObjetsPossedes()) {
            if (objets.containsKey(id) && objets.get(id).isUsableInCombat()) {
                ids.add(id);
            }
        }
        return ids;
    }

    /** @return l'objet qui correspond à cette clé */
    public CombatAction getObjet(String id) { return objets.get(id); }

    /** La case "Defendre" : le héros se protège pour le tour de l'ennemi. */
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

    /**
     * Le tour de l'ennemi, appelé par le contrôleur. Ses statuts agissent d'abord ;
     * il peut mourir du poison, ou passer son tour s'il est étourdi.
     */
    public void enemyTurn() {
        if (state != State.ENEMY_TURN) {
            return;
        }
        boolean etourdi = enemy.estEtourdi(); //on regarde avant que le statut perde son tour
        String statuts = enemy.debutTour();

        if (enemy.isKO()) {
            state = State.VICTORY;
            message = joindre(statuts, enemy.getNom() + " est vaincu !");
            return;
        }
        if (etourdi) {
            message = joindre(statuts, enemy.getNom() + " est etourdi et ne peut pas agir");
        } else {
            //le comportement choisit l'action, puis l'ennemi paie et gagne l'énergie comme le héros
            CombatAction action = enemy.getComportement().choisirAction(enemy, hero);
            enemy.setDefending(false);
            enemy.spendEnergy(action.getEnergyCost());
            String resultat = action.execute(enemy, hero);
            enemy.gainEnergy(action.getEnergyGain());
            message = joindre(statuts, enemy.getNom() + " utilise " + action.getName() + " : " + resultat);
        }

        if (hero.isKO()) {
            state = State.DEFEAT;
            message = hero.getNom() + " est K.O...";
        } else {
            debutTourDuJoueur();
        }
    }

    /**
     * Prépare le tour du héros : ses statuts agissent, et s'il est étourdi, l'ennemi rejoue.
     */
    private void debutTourDuJoueur() {
        boolean etourdi = hero.estEtourdi();
        message = joindre(message, hero.debutTour());

        if (hero.isKO()) {
            state = State.DEFEAT;
            message = hero.getNom() + " est K.O...";
        } else if (etourdi) {
            message = joindre(message, hero.getNom() + " est etourdi et passe son tour");
            state = State.ENEMY_TURN;
        } else {
            state = State.PLAYER_TURN;
        }
    }

    /** Met deux morceaux de message bout à bout, en ignorant ceux qui sont vides. */
    private String joindre(String debut, String fin) {
        if (debut == null || debut.isEmpty()) {
            return fin;
        }
        if (fin == null || fin.isEmpty()) {
            return debut;
        }
        return debut + " " + fin;
    }

    /** @return vrai si le combat est terminé (victoire, défaite ou fuite) */
    public boolean isOver() {
        return state == State.VICTORY || state == State.DEFEAT || state == State.FLED;
    }

    public Hero getHero() { return hero; }
    public Enemy getEnemy() { return enemy; }
    public List<CombatAction> getHeroActions() { return heroActions; }
    public State getState() { return state; }
    public String getMessage() { return message; }
}
