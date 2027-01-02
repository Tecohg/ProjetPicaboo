package io.github.projet_picaboo.Model.Entity;

import com.badlogic.gdx.math.Rectangle;

/**
 *La classe des PNJS, versions non combattants.
 *Peut être modifier ou rajouter une autre classe si on veut des combattants.
 */
public class NPC extends Entity {
    //variables
    private final String name;
    private final String[] dialogueIds;
    private int nextDialogue;
    private final String spritePath;

    /**
     * Crée un PNJ avec son nom, ses dialogues et son image.
     * @param x            position horizontale sur la carte.
     * @param y            position verticale sur la carte.
     * @param name         le nom du PNJ.
     * @param dialogueIds  clés des dialogues, dans l'ordre (au moins une).
     */
    public NPC(float x, float y, String name, String[] dialogueIds, String spritePath) {
        super(x, y);
        this.name = name;
        this.dialogueIds = dialogueIds;
        this.spritePath = spritePath;
    }

    //Les getters.
    /** @return la zone occupée par le PNJ, que le joueur ne peut pas traverser. */
    public Rectangle getBounds() {
        return new Rectangle(x, y, 32, 32);
    }

    /** @return le nom du PNJ */
    public String getName() {
        return name;
    }

    /**
     * @return le chemin de l'image du PNJ, relatif à assets.
     */
    public String getSpritePath() {
        return spritePath;
    }

    /**
     *Renvoie la clé du dialogue à jouer, puis passe au suivant en bouclant.
     *J'ai modifié le getter pour avoir plusieurs boites de dialogues bouclés.
     */
    public String startConversation() {
        String id = dialogueIds[nextDialogue];
        nextDialogue = (nextDialogue + 1) % dialogueIds.length;
        return id;
    }

    /**
     * Le déplacement, exécuté à chaque frame. Ajout optionnel plus tard.
     */
    @Override
    public void update(float delta) {
    }
}
