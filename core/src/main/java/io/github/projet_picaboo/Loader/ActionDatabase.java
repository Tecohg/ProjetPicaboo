package io.github.projet_picaboo.Loader;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

import io.github.projet_picaboo.Model.Combat.CombatAction;
import io.github.projet_picaboo.Model.Combat.Effect.*;
import io.github.projet_picaboo.Model.Combat.EffectAction;
import io.github.projet_picaboo.Model.Combat.Status.DefenseModifier;
import io.github.projet_picaboo.Model.Combat.Status.Poison;
import io.github.projet_picaboo.Model.Combat.Status.Regeneration;
import io.github.projet_picaboo.Model.Combat.Status.Stun;

import java.util.ArrayList;
import java.util.List;
import io.github.projet_picaboo.Model.Combat.Combatant;

/**
 * Lit les actions de combat dans un fichier JSON (ex. "data/actions.json") et les construit (pattern Factory).
 * Chaque action a une liste "effects" : on peut combiner des dégâts, des soins, une défense et des statuts
 * sans écrire de Java. Pour ajouter un nouveau type d'effet, on crée sa classe puis on ajoute un case ici.
 *
 * @author Raphaël FLEURY-DENAIX
 */
public class ActionDatabase {

    private final JsonValue racine; //tout le contenu du fichier JSON

    /** Lit le fichier une seule fois, au lancement du jeu. */
    public ActionDatabase(String chemin) {
        racine = new JsonReader().parse(Gdx.files.internal(chemin));
    }

    /**
     * Crée l'action qui correspond à cet identifiant.
     *
     * @param id la clé de l'action dans le JSON, ex. "venom_strike"
     * @return l'action, ou null si l'identifiant est inconnu ou si l'action n'a aucun effet valide
     */
    public CombatAction create(String id) {
        JsonValue data = racine.get(id);
        if (data == null) {
            Gdx.app.log("ActionDatabase", "Action inconnue dans le JSON : " + id);
            return null;
        }
        List<Effect> effets = new ArrayList<>();
        JsonValue liste = data.get("effects");
        // Liste vide volontaire : objet à conserver, inutilisable
        if (liste != null && liste.size == 0) {
            String nom = data.getString("name", id);
            return new CombatAction() {
                @Override public String getName() { return nom; }
                @Override public boolean isUsableInCombat() { return false; }
                @Override public String execute(Combatant user, Combatant target) { return ""; }
            };
        }
        if (liste != null) {
            for (JsonValue e : liste) {
                Effect effet = creerEffet(e, id);
                if (effet != null) {
                    effets.add(effet);
                }
            }
        }
        if (effets.isEmpty()) {
            Gdx.app.log("ActionDatabase", "L'action " + id + " n'a aucun effet valide");
            return null;
        }
        return new EffectAction(
            data.getString("name", id),
            data.getInt("energyCost", 0),
            data.getInt("energyGain", 0),
            effets);
    }

    /**
     * Crée un effet à partir d'une ligne de la liste "effects".
     * Pour les statuts, "target" vaut "enemy" (par défaut) ou "self".
     *
     * @return l'effet, ou null si son type est inconnu
     */
    private Effect creerEffet(JsonValue e, String id) {
        String type = e.getString("type", "");
        int duree = e.getInt("duration", 1);
        boolean surSoi = e.getString("target", "enemy").equals("self");

        switch (type) {
            case "damage":
                return new DamageEffect(e.getFloat("power", 1f));
            case "heal":
                return new HealEffect(e.getInt("amount", 10));
            case "defend":
                return new DefendEffect();
            case "poison":
                return new ApplyStatusEffect(new Poison(e.getInt("amount", 3), duree), surSoi);
            case "regeneration":
                return new ApplyStatusEffect(new Regeneration(e.getInt("amount", 3), duree), surSoi);
            case "defense":
                return new ApplyStatusEffect(new DefenseModifier(e.getFloat("amount", 0.3f), duree), surSoi);
            case "stun":
                return new ApplyStatusEffect(new Stun(duree), surSoi);
            case "cleanse":
                //par défaut sur soi (antidote) ; "target": "enemy" retire un bonus de l'ennemi
                return new CleanseEffect(e.getString("status", ""), !e.getString("target", "self").equals("enemy"));
            case "energy":
                return new EnergyEffect(e.getInt("amount", 20));
            default:
                Gdx.app.log("ActionDatabase", "Type d'effet inconnu dans " + id + " : " + type);
                return null;
        }
    }
}
