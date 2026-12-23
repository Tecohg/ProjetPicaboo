package io.github.projet_picaboo.Loader;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

import io.github.projet_picaboo.Model.Combat.Attack;
import io.github.projet_picaboo.Model.Combat.CombatAction;
import io.github.projet_picaboo.Model.Combat.Defend;
import io.github.projet_picaboo.Model.Combat.Heal;

/**
 * Lit les actions de combat dans un fichier JSON (ex. "data/actions.json")
 * et crée l'objet Java qui correspond à leur type (pattern Factory).
 * Pour ajouter un nouveau type d'action, on crée sa classe puis on ajoute un case ici.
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
     * @param id la clé de l'action dans le JSON, ex. "heavy_attack"
     * @return l'action, ou null si l'identifiant ou le type est inconnu
     */
    public CombatAction create(String id) {
        JsonValue data = racine.get(id);
        if (data == null) {
            Gdx.app.log("ActionDatabase", "Action inconnue dans le JSON : " + id);
            return null;
        }
        String nom = data.getString("name", id);
        String type = data.getString("type", "");
        int cout = data.getInt("energyCost", 0);
        int gain = data.getInt("energyGain", 0);

        switch (type) {
            case "attack":
                return new Attack(nom, data.getFloat("power", 1f), cout, gain);
            case "heal":
                return new Heal(nom, data.getInt("amount", 10), cout, gain);
            case "defend":
                return new Defend(nom, gain);
            default:
                Gdx.app.log("ActionDatabase", "Type d'action inconnu pour " + id + " : " + type);
                return null;
        }
    }
}
