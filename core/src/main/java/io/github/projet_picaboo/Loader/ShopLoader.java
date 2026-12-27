package io.github.projet_picaboo.Loader;

import com.badlogic.gdx.*;
import com.badlogic.gdx.utils.*;

/** Lit les boutiques depuis un fichier JSON. */
public class ShopLoader {

    /**
     * @param path fichier JSON, relatif à assets
     * @return les prix de chaque boutique, rangés par clé
     */
    public ObjectMap<String, OrderedMap<String, Integer>> load(String path) {
        ObjectMap<String, OrderedMap<String, Integer>> shops = new ObjectMap<>();
        try {
            for (JsonValue shop : new JsonReader().parse(Gdx.files.internal(path))) {
                OrderedMap<String, Integer> prices = new OrderedMap<>();
                for (JsonValue item : shop) {
                    if (item.isNumber() && item.asInt() >= 0) {
                        prices.put(item.name, item.asInt());
                    } else {
                        Gdx.app.log("ShopLoader", "Prix invalide : " + item.name);
                    }
                }
                shops.put(shop.name, prices);
            }
        } catch (RuntimeException e) {
            Gdx.app.log("ShopLoader", "Lecture impossible de " + path + " : " + e.getMessage());
        }
        return shops;
    }
}
