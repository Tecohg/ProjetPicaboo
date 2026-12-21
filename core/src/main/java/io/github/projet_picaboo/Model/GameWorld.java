package io.github.projet_picaboo.Model;

import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Rectangle;
import io.github.projet_picaboo.Model.Entity.Entity;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.utils.Array;
import io.github.projet_picaboo.Model.Entity.Monster;

/**
 * Représente le monde de jeu courant : la carte, les murs, les entités
 * et le point d'apparition du joueur.
 * C'est un simple conteneur de données, rempli par {@code MapLoader}.
 */
public class GameWorld {

    private final TiledMap map;
    private final List<Rectangle> walls = new ArrayList<>();
    private final List<Entity> entities = new ArrayList<>();
    private float spawnX;
    private float spawnY;

    public GameWorld(TiledMap map) {
        this.map = map;
    }

    /** @return la carte Tiled courante */
    public TiledMap getMap() { return map; }

    /** @return les rectangles infranchissables (calque "collisions") */
    public List<Rectangle> getWalls() { return walls; }

    /** @return les entités présentes sur la carte (PNJ, monstres, objets...) */
    public List<Entity> getEntities() { return entities; }

    public void addEntity(Entity entity) { entities.add(entity); }

    /** Définit l'endroit où le joueur apparaît (objet PlayerSpawn). */
    public void setSpawn(float x, float y) {
        this.spawnX = x;
        this.spawnY = y;
    }

    public float getSpawnX() { return spawnX; }
    public float getSpawnY() { return spawnY; }

    /** @return seulement les monstres, parmi toutes les entités */
    public Array<Monster> getMonsters() {
        Array<Monster> monsters = new Array<>();
        for (Entity entity : entities) {
            if (entity instanceof Monster) {
                monsters.add((Monster) entity);
            }
        }
        return monsters;
    }

    /** Fait avancer toutes les entités d'une frame. */
    public void update(float delta) {
        for (Entity entity : entities) {
            entity.update(delta);
        }
    }
}
