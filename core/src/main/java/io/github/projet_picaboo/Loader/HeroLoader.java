package io.github.projet_picaboo.Loader;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import io.github.projet_picaboo.Model.Combat.Hero;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Crée le héros à partir d'un fichier JSON (ex. "data/hero.json"). */
public class HeroLoader {

    /**
     * @param chemin le chemin du fichier depuis le dossier assets
     * @return le héros, avec ses stats, son énergie, ses actions et ses objets de départ
     */
    public Hero load(String chemin) {
        JsonValue data = new JsonReader().parse(Gdx.files.internal(chemin));

        //les actions : [ "light_attack", "regen" ]
        List<String> actions = new ArrayList<>();
        JsonValue liste = data.get("actions");
        if (liste != null) {
            for (JsonValue action : liste) {
                actions.add(action.asString());
            }
        }

        //les objets de départ : { "potion": 3, "antidote": 1 }
        Map<String, Integer> objets = new LinkedHashMap<>();
        JsonValue items = data.get("items");
        if (items != null) {
            for (JsonValue objet : items) {
                objets.put(objet.name, objet.asInt());
            }
        }

        return new Hero(
            data.getString("name", "Heros"),
            data.getInt("hp", 50),
            data.getInt("attack", 8),
            data.getInt("energy", 100),
            actions,
            objets
        );
    }
}
