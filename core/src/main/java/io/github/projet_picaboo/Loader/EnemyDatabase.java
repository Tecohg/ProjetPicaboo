package io.github.projet_picaboo.Loader;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

import io.github.projet_picaboo.Model.Combat.CombatAction;
import io.github.projet_picaboo.Model.Combat.Enemy;
import io.github.projet_picaboo.Model.Combat.Behavior.BehaviorChoice;
import io.github.projet_picaboo.Model.Combat.Behavior.Condition;
import io.github.projet_picaboo.Model.Combat.Behavior.MonsterBehavior;

import java.util.ArrayList;
import java.util.List;

/**
 * Lit monsters.json et crée les ennemis, avec leurs stats et leur comportement.
 * Les actions du comportement viennent de actions.json, comme celles du héros.
 */
public class EnemyDatabase {

    private final JsonValue racine;          //tout le contenu de monsters.json
    private final ActionDatabase actions;    //pour créer les actions citées dans "behavior"

    /**
     * @param chemin le fichier JSON des ennemis
     * @param actions la base des actions, déjà chargée
     */
    public EnemyDatabase(String chemin, ActionDatabase actions) {
        this.racine = new JsonReader().parse(Gdx.files.internal(chemin));
        this.actions = actions;
    }

    /**
     * Crée un nouvel ennemi à partir de son identifiant. Chaque appel donne un nouvel objet.
     *
     * @param id l'identifiant du monstre dans le JSON, ex. "slime"
     * @return le nouvel ennemi, ou null si l'identifiant n'existe pas
     */
    public Enemy create(String id) {
        JsonValue data = racine.get(id);
        if (data == null) {
            Gdx.app.log("EnemyDatabase", "Ennemi inconnu dans le JSON : " + id);
            return null;
        }
        //les valeurs après la virgule sont utilisées si la propriété manque dans le JSON
        return new Enemy(
            data.getString("name", id),
            data.getInt("hp", 1),
            data.getInt("attack", 0),
            data.getInt("energy", 0),
            data.getInt("experience", 0),
            data.getInt("pieces", 0),
            lireComportement(data.get("behavior"), id)
        );
    }

    /** Lit la liste "behavior" : pour chaque ligne, l'action, son poids et ses conditions. */
    private MonsterBehavior lireComportement(JsonValue liste, String id) {
        List<BehaviorChoice> choix = new ArrayList<>();
        if (liste == null) {
            return new MonsterBehavior(choix); //pas de comportement : attaque de base
        }
        for (JsonValue ligne : liste) {
            CombatAction action = actions.create(ligne.getString("action", ""));
            if (action == null) {
                Gdx.app.log("EnemyDatabase", "Action ignoree dans le comportement de " + id);
                continue;
            }
            List<Condition> conditions = new ArrayList<>();
            if (ligne.has("ifHpBelow")) {
                conditions.add(Condition.pvSous(ligne.getFloat("ifHpBelow")));
            }
            if (ligne.has("ifTargetHpBelow")) {
                conditions.add(Condition.pvCibleSous(ligne.getFloat("ifTargetHpBelow")));
            }
            if (ligne.has("ifEnergyAbove")) {
                conditions.add(Condition.energieAuMoins(ligne.getInt("ifEnergyAbove")));
            }
            if (ligne.has("ifTargetHasNot")) {
                conditions.add(Condition.cibleSansStatut(ligne.getString("ifTargetHasNot")));
            }
            if (ligne.has("ifSelfHasNot")) {
                conditions.add(Condition.moiSansStatut(ligne.getString("ifSelfHasNot")));
            }
            choix.add(new BehaviorChoice(action, ligne.getInt("weight", 1), conditions));
        }
        return new MonsterBehavior(choix);
    }
}
