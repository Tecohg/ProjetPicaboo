package io.github.projet_picaboo.Loader;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

import io.github.projet_picaboo.Model.Combat.Hero;

/** Crée le héros à partir d'un fichier JSON (ex. "data/hero.json"). */
public class HeroLoader {

    /**
     * On creer un lecteur json qui recupere les données du hero
     * @param chemin l'emplacement du json
     * @return un nouvel objet hero avec ses données vie, nom, attaque, etc...
     */
    public Hero load(String chemin) {
        JsonValue data = new JsonReader().parse(Gdx.files.internal(chemin));
        return new Hero(
            data.getString("name", "Heros"),
            data.getInt("hp", 50),
            data.getInt("attack", 8),
            data.getInt("heal", 10)
        );
    }
}
