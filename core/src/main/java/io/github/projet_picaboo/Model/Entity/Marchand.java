package io.github.projet_picaboo.Model.Entity;

import com.badlogic.gdx.utils.OrderedMap;

/** PNJ qui vend des objets. */
public class Marchand extends NPC {

    private final OrderedMap<String, Integer> prices;

    /** @param prices prix de chaque objet vendu, rangés par identifiant */
    public Marchand(float x, float y, String name, String[] dialogueIds,
                    String spritePath, OrderedMap<String, Integer> prices) {
        super(x, y, name, dialogueIds, spritePath);
        this.prices = prices;
    }

    /** @return les prix, dans l'ordre du JSON */
    public OrderedMap<String, Integer> getPrices() {
        return prices;
    }
}
