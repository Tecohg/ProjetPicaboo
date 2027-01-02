package io.github.projet_picaboo.Loader;

import com.badlogic.gdx.*;
import com.badlogic.gdx.utils.*;
import io.github.projet_picaboo.Model.Dialogue.*;

/** Lit les dialogues des PNJ depuis un fichier JSON. */
public class DialoguesLoader {

    /** @return les dialogues rangés par clé */
    public ObjectMap<String, Dialogue> load(String path) {
        ObjectMap<String, Dialogue> dialogues = new ObjectMap<>();
        try {
            JsonValue root = new JsonReader().parse(Gdx.files.internal(path));
            for (JsonValue entry = root.child; entry != null; entry = entry.next) {
                try {
                    dialogues.put(entry.name, read(entry));
                } catch (RuntimeException e) {
                    Gdx.app.log("DialoguesLoader", "Dialogue mal écrit, ignoré : " + entry.name);
                }
            }
        } catch (RuntimeException e) {
            Gdx.app.log("DialoguesLoader", "Lecture impossible de " + path + " : " + e.getMessage());
        }
        return dialogues;
    }

    private Dialogue read(JsonValue entry) {
        Array<Choice> choices = new Array<>();
        if (entry.isArray()) {
            return new Dialogue(new Array<>(entry.asStringArray()), choices, "", "", "", 0);
        }
        if (entry.has("choices")) {
            for (JsonValue c : entry.get("choices")) {
                int prix = Math.max(0, c.getInt("prix", 0));
                int soin = Math.max(0, c.getInt("soin", 0));
                String text = c.getString("text");
                if (soin > 0) {
                    text += " (+" + soin + " PV, " + prix + " pièces)";
                }
                choices.add(new Choice(text, c.getString("next", ""), prix, soin));
            }
        }
        return new Dialogue(new Array<>(entry.get("lines").asStringArray()), choices,
            entry.getString("objetRequis", ""), entry.getString("sinon", ""),
            entry.getString("apres", ""), entry.getInt("recompense", 0));
    }
}
