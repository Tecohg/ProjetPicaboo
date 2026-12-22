package io.github.projet_picaboo.Model.Entity;

import com.badlogic.gdx.math.Rectangle;

/**
 * Passage vers une autre carte (objet de classe Warp dans le calque "passages").
 * Quand le joueur entre dans sa zone, le jeu charge la carte {@code targetMap}.
 */
public class Warp extends Entity {

    private final Rectangle bounds;
    private final String targetMap;
    private final String targetSpawn;

    /**
     * @param bounds      zone du passage, dessinée dans Tiled
     * @param targetMap   carte à charger, ex. "maps/map2.tmx"
     * @param targetSpawn point d'arrivée dans la carte cible
     */
    public Warp(Rectangle bounds, String targetMap, String targetSpawn) {
        super(bounds.x, bounds.y);
        this.bounds = bounds;
        this.targetMap = targetMap;
        this.targetSpawn = targetSpawn;
    }

    /** @return la zone du passage */
    public Rectangle getBounds() { return bounds; }

    /** @return le chemin de la carte à charger */
    public String getTargetMap() { return targetMap; }

    /** @return le nom du point d'arrivée (pour l'instant, toujours le PlayerSpawn) */
    public String getTargetSpawn() { return targetSpawn; }

    /** Un passage ne bouge pas : rien à mettre à jour. */
    @Override
    public void update(float delta) {
    }
}
