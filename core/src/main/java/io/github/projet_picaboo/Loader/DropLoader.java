package io.github.projet_picaboo.Loader;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import java.util.ArrayList;
import java.util.List;

/** Tire au sort les objets lâchés par un ennemi vaincu. */
public class DropLoader {

    /** @return les objets gagnés, liste vide s'il n'y en a aucun */
    public List<String> roll(String path, String enemyId) {
        List<String> won = new ArrayList<>();
        try {
            JsonValue drops = new JsonReader().parse(Gdx.files.internal(path)).get(enemyId).get("drops");
            if (drops != null) {
                for (JsonValue drop : drops) {
                    if (MathUtils.random() < drop.getFloat("chance", 1f)) {
                        won.add(drop.getString("item"));
                    }
                }
            }
        } catch (RuntimeException e) {
            Gdx.app.log("DropLoader", "Butin illisible pour : " + enemyId);
        }
        return won;
    }
}
