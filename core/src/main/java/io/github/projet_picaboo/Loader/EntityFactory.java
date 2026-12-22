package io.github.projet_picaboo.Loader;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapProperties;
import io.github.projet_picaboo.Model.Entity.Entity;
import io.github.projet_picaboo.Model.Entity.Monster;

/** Transforme un objet Tiled en entité du jeu, selon sa classe (pattern Factory). */
public class EntityFactory {

    /**
     * Crée l'entité qui correspond à un objet Tiled.
     *
     * @param object l'objet lu dans le calque "entites"
     * @return l'entité créée, ou null si la classe de l'objet est inconnue
     */
    
    /* create regarde la classe de l'objet Tiled et choisit quoi fabriquer.
    Elle renvoie une Entity, donc MapLoader n'a pas besoin de connaître Monster.
    Pour les PNJ d'Arnaud, il suffira d'ajouter un case "Npc" et sa méthode de
    création. */
    public Entity create(MapObject object) {
        String type = object.getProperties().get("type", "", String.class);
        switch (type) {
            case "Monster":
                return createMonster(object.getProperties());
            default:
                Gdx.app.log("EntityFactory", "Type inconnu, objet ignoré : " + type);
                return null;
        }
    }

    /** Crée un monstre à partir des propriétés de Tiled (0 si une propriété manque). */
    private Monster createMonster(MapProperties properties) {
        float x = properties.get("x", Float.class);
        float y = properties.get("y", Float.class);
        int hp = properties.get("pointsDeVie", 0, Integer.class);
        int xp = properties.get("experience", 0, Integer.class);
        int pieces = properties.get("pieces", 0, Integer.class);
        return new Monster(x, y, hp, xp, pieces);
    }
}
