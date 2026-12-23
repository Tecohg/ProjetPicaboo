package io.github.projet_picaboo.Loader;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

import java.util.ArrayList;
import java.util.List;

import io.github.projet_picaboo.Model.Combat.Hero;

/** Crée le héros à partir d'un fichier JSON (ex. "data/hero.json"). */
public class HeroLoader {

    /**
     * @param chemin le chemin du fichier depuis le dossier assets
     * @return le héros, avec ses stats, son énergie et la liste de ses actions
     */
    public Hero load(String chemin) {
        JsonValue data = new JsonReader().parse(Gdx.files.internal(chemin));

        List<String> actions = new ArrayList<>();
        JsonValue liste = data.get("actions");
        if (liste != null) {
            for (JsonValue action : liste) {
                actions.add(action.asString());
            }
        }

        return new Hero(
            data.getString("name", "Heros"),
            data.getInt("hp", 50),
            data.getInt("attack", 8),
            data.getInt("energy", 100),
            actions
        );
    }
}
