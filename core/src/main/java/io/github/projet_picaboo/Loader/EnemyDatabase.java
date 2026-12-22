package io.github.projet_picaboo.Loader;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

import io.github.projet_picaboo.Model.Combat.Enemy;

//lis les données des monstres puis construit les stats pour le combat
public class EnemyDatabase {

    private final JsonValue racine; //tout le contenu du fichier JSON

    //lecture du json au lancement du jeu
    public EnemyDatabase(String chemin) {
        racine = new JsonReader().parse(Gdx.files.internal(chemin));
    }

    //creer un nouvel enemi grace a son id du json, puis retourne l'enemi ou null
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
            data.getInt("experience", 0),
            data.getInt("pieces", 0)
        );
    }
}
