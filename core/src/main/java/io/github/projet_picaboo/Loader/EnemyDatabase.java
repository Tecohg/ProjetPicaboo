package io.github.projet_picaboo.Loader;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

import io.github.projet_picaboo.Model.Combat.Enemy;

/**
 * La classe lit le monsters.json des enemies
 */
public class EnemyDatabase {

    private final JsonValue racine; //tout le contenu du fichier JSON

    /**
     * on creer un lecteur de json a la racine contenant monsters.json, c'est un arbre contenant le monstre puis ces valeurs
     * @param chemin du fichier json contenant les stats/données des enemies
     */
    public EnemyDatabase(String chemin) {
        racine = new JsonReader().parse(Gdx.files.internal(chemin));
    }

    /**
     *on creer un nouvel enemi a partir de son identifiant dans le fichier json
     * chaque fois on create(), on fait un nouvel objet enemy
     *
     * @param id c'est l'id du monstre, si elle est dans la racine alors il existe, on peux creer un nouvel objet enemi avec ses donnees
     * @return le nouvel enemi creer, ou null si l'identifiant n'existe pas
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
            data.getInt("experience", 0),
            data.getInt("pieces", 0)
        );
    }
}
