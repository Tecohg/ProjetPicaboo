package io.github.projet_picaboo.Loader;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import io.github.projet_picaboo.Model.Entity.Entity;
import io.github.projet_picaboo.Model.Entity.Monster;
import io.github.projet_picaboo.Model.Entity.Warp;
import io.github.projet_picaboo.Model.Entity.NPC;
import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.OrderedMap;
import io.github.projet_picaboo.Model.Entity.Marchand;

/** Transforme un objet Tiled en entité du jeu, selon sa classe (pattern Factory). */
public class EntityFactory {
    private final ObjectMap<String, OrderedMap<String, Integer>> shops =
        new ShopLoader().load("data/shops.json");

    /**
     * Crée l'entité qui correspond à un objet Tiled.
     * Renvoie une Entity, donc MapLoader n'a pas besoin de connaître Monster.
     * Pour un nouveau type (ex. "Npc"), il suffit d'ajouter un case.
     *
     * @param object l'objet lu dans le calque "entites"
     * @return l'entité créée, ou null si la classe de l'objet est inconnue
     */

    public Entity create(MapObject object) {
        String type = object.getProperties().get("type", "", String.class);
        switch (type) {
            case "Monster":
                return createMonster(object.getProperties());
            case "Warp":
                return createWarp(object);
            case "Npc":
                return createNpc(object);
            default:
                Gdx.app.log("EntityFactory", "Type inconnu, objet ignoré : " + type);
                return null;
        }
    }

    /** Crée un monstre à partir de Tiled. Sans pointsDeVie, il a 1 PV (avec 0, il serait invisible). */
    private Monster createMonster(MapProperties properties) {
        float x = properties.get("x", Float.class);
        float y = properties.get("y", Float.class);
        int hp = properties.get("pointsDeVie", 1, Integer.class);
        int xp = properties.get("experience", 0, Integer.class);
        int pieces = properties.get("pieces", 0, Integer.class);
        String enemyId = properties.get("enemy", "", String.class);
        if (enemyId.isEmpty()) {
            Gdx.app.log("EntityFactory", "Monster sans propriété 'enemy' dans Tiled");
        }
        return new Monster(x, y, hp, xp, pieces, enemyId);
    }

    /** Crée un passage vers une autre carte. Le Warp doit être un rectangle dans Tiled. */
    private Warp createWarp(MapObject object) {
        if (!(object instanceof RectangleMapObject)) {
            Gdx.app.log("EntityFactory", "Un Warp doit être un rectangle, objet ignoré");
            return null;
        }
        MapProperties properties = object.getProperties();
        String targetMap = properties.get("targetMap", String.class);
        if (targetMap == null) {
            Gdx.app.log("EntityFactory", "Warp sans targetMap, objet ignoré");
            return null;
        }
        if (!Gdx.files.internal(targetMap).exists()) {
            Gdx.app.log("EntityFactory", "Carte introuvable, Warp ignoré : " + targetMap);
            return null;
        }
        String targetSpawn = properties.get("targetSpawn", "PlayerSpawn", String.class);
        return new Warp(((RectangleMapObject) object).getRectangle(), targetMap, targetSpawn);
    }

    /** Crée un PNJ. "dialogue" est la clé de ses répliques dans dialogues.json. */
    private NPC createNpc(MapObject object) {
        MapProperties properties = object.getProperties();
        float x = properties.get("x", Float.class);
        float y = properties.get("y", Float.class);
        String name = properties.get("name", object.getName(), String.class);
        String dialogue = properties.get("dialogue", String.class);
        if (dialogue == null || dialogue.trim().isEmpty()) {
            Gdx.app.log("EntityFactory", "Npc sans propriété dialogue, ignoré : " + name);
            return null;
        }
        String[] dialogueIds = dialogue.split(",");
        for (int i = 0; i < dialogueIds.length; i++) {
            dialogueIds[i] = dialogueIds[i].trim();
        }
        //Ajout Arnaud, si ça bug c'est peut-être ça.
        String sprite = properties.get("sprite", "", String.class).trim();
        String spritePath = "Sprites/" + sprite;
        if (sprite.isEmpty() || !Gdx.files.internal(spritePath).exists()) {
            Gdx.app.log("EntityFactory", "Npc " + name + " : image introuvable : '" + spritePath + "'");
            return null;
        }
        String shopId = properties.get("shop", "", String.class);
        if (shops.containsKey(shopId)) {
            return new Marchand(x, y, name, dialogueIds, spritePath, shops.get(shopId));
        } else if (!shopId.isEmpty()) {
            Gdx.app.log("EntityFactory", "Boutique inconnue : " + shopId);
        }
        return new NPC(x, y, name, dialogueIds, spritePath);
    }
}
