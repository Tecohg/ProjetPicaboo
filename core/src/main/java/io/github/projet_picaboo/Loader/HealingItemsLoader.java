package io.github.projet_picaboo.Loader;

import com.badlogic.gdx.*;
import com.badlogic.gdx.utils.*;
import java.util.HashSet;
import java.util.Set;

/** Repère dans items.json les objets utilisables hors combat. */
public class HealingItemsLoader {

    /**
     * @param path fichier des objets, relatif à assets
     * @return les identifiants des objets dont tous les effets sont des soins
     */
    public Set<String> load(String path) {
        Set<String> ids = new HashSet<>();
        try {
            for (JsonValue item : new JsonReader().parse(Gdx.files.internal(path))) {
                boolean healOnly = item.has("effects") && item.get("effects").size > 0;
                if (healOnly) {
                    for (JsonValue effect : item.get("effects")) {
                        healOnly &= effect.getString("type", "").equals("heal");
                    }
                }
                if (healOnly) {
                    ids.add(item.name);
                }
            }
        } catch (RuntimeException e) {
            Gdx.app.log("HealingItemsLoader", "Lecture impossible : " + e.getMessage());
        }
        return ids;
    }
}
