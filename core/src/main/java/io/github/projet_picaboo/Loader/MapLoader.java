package io.github.projet_picaboo.Loader;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import io.github.projet_picaboo.Model.GameWorld;
import io.github.projet_picaboo.Model.Entity.Entity;

/** Lit une carte Tiled et remplit un GameWorld. */
public class MapLoader {

    /**
     * Charge une carte Tiled et remplit un GameWorld.
     * @param path chemin de la carte, ex. "maps/map1.tmx"
     * @param spawnName nom du PlayerSpawn où le joueur arrive
     * @return le monde rempli : carte, murs, entités, point de départ
     */
    public GameWorld load(String path, String spawnName) {
        TiledMap map = new TmxMapLoader().load(path);
        GameWorld world = new GameWorld(map);
        loadWalls(map, world);
        loadSpawn(map, world, spawnName);
        loadEntities(map, world, "entites");
        loadEntities(map, world, "passages");
        return world;
    }

    /** Ajoute au monde les rectangles du calque "collisions". */
    private void loadWalls(TiledMap map, GameWorld world) {
        MapLayer layer = map.getLayers().get("collisions");
        if (layer == null) {
            Gdx.app.log("MapLoader", "Calque collisions introuvable");
            return;
        }
        for (RectangleMapObject object : layer.getObjects().getByType(RectangleMapObject.class)) {
            world.getWalls().add(object.getRectangle());
        }
    }

    /** Cherche le PlayerSpawn qui porte ce nom. Sinon, prend le premier de la carte. */
    private void loadSpawn(TiledMap map, GameWorld world, String spawnName) {
        MapLayer layer = map.getLayers().get("entites");
        MapObject spawn = null;
        if (layer != null) {
            for (MapObject object : layer.getObjects()) {
                String type = object.getProperties().get("type", String.class);
                if ("PlayerSpawn".equals(type)
                    && (spawn == null || spawnName.equals(object.getName()))) {
                    spawn = object;
                }
            }
        }
        if (spawn == null) {
            Gdx.app.log("MapLoader", "PlayerSpawn introuvable");
            return;
        }
        float x = spawn.getProperties().get("x", Float.class);
        float y = spawn.getProperties().get("y", Float.class);
        world.setSpawn(x, y);
    }

    /** Crée les entités d'un calque d'objets ("entites", "passages") et les ajoute au monde. */
    private void loadEntities(TiledMap map, GameWorld world, String layerName) {
        MapLayer layer = map.getLayers().get(layerName);
        if (layer == null) {
            Gdx.app.log("MapLoader", "Calque " + layerName + " introuvable");
            return;
        }
        EntityFactory factory = new EntityFactory();
        for (MapObject object : layer.getObjects()) {
            String type = object.getProperties().get("type", String.class);
            if ("PlayerSpawn".equals(type)) {
                continue; // déjà lu par loadSpawn
            }
            Entity entity = factory.create(object);
            if (entity != null) {
                world.addEntity(entity);
            }
        }
    }
}
