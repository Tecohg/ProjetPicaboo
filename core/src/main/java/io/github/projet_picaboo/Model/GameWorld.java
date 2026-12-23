package io.github.projet_picaboo.Model;

import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.math.Rectangle;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.utils.Array;
import io.github.projet_picaboo.Model.Entity.Entity;
import io.github.projet_picaboo.Model.Entity.Monster;
import io.github.projet_picaboo.Model.Entity.Warp;
import io.github.projet_picaboo.Model.Entity.NPC;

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

    /** Crée un monde vide autour de cette carte. MapLoader le remplit ensuite. */
    public GameWorld(TiledMap map) {
        this.map = map;
    }

    /** @return la carte Tiled courante */
    public TiledMap getMap() { return map; }

    /** @return les rectangles infranchissables (calque "collisions") */
    public List<Rectangle> getWalls() { return walls; }

    /** @return les entités présentes sur la carte (PNJ, monstres, objets...) */
    public List<Entity> getEntities() { return entities; }

    /** Ajoute une entité au monde. Un PNJ compte aussi comme un mur : on ne peut pas le traverser. */
    public void addEntity(Entity entity) {
        entities.add(entity);
        if (entity instanceof NPC) {
            walls.add(((NPC) entity).getBounds());
        }
    }

    /** Définit l'endroit où le joueur apparaît (objet PlayerSpawn). */
    public void setSpawn(float x, float y) {
        this.spawnX = x;
        this.spawnY = y;
    }

    /** @return la position horizontale de départ du joueur */
    public float getSpawnX() { return spawnX; }

    /** @return la position verticale de départ du joueur */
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

    /**
     * Cherche le passage dans lequel se trouve une zone (en général, celle du joueur).
     *
     * @param zone la zone à tester
     * @return le Warp touché, ou null s'il n'y en a aucun
     */
    public Warp getWarpAt(Rectangle zone) {
        for (Entity entity : entities) {
            if (entity instanceof Warp && ((Warp) entity).getBounds().overlaps(zone)) {
                return (Warp) entity;
            }
        }
        return null;
    }

    /** Fait avancer toutes les entités d'une frame. */
    public void update(float delta) {
        for (Entity entity : entities) {
            entity.update(delta);
        }
    }
}
