package io.github.projet_picaboo.Loader;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import java.util.HashMap;
import java.util.Map;

/** Lit les bonus d'attaque des équipements. */
public class EquipmentLoader {

    /** @return le bonus d'attaque de chaque équipement */
    public Map<String, Integer> load(String path) {
        Map<String, Integer> bonus = new HashMap<>();
        try {
            for (JsonValue item : new JsonReader().parse(Gdx.files.internal(path))) {
                if (item.has("bonusAttaque")) {
                    bonus.put(item.name, item.getInt("bonusAttaque"));
                }
            }
        } catch (RuntimeException e) {
            Gdx.app.log("EquipmentLoader", "Lecture impossible : " + e.getMessage());
        }
        return bonus;
    }
}
