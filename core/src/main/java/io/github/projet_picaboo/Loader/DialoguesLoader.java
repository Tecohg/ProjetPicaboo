package io.github.projet_picaboo.Loader;

import com.badlogic.gdx.*;
import com.badlogic.gdx.utils.*;
import io.github.projet_picaboo.Model.Dialogue.*;

/**
 *Lit les dialogues des PNJ depuis le fichier JSON (dialogues.json).
 */
public class DialoguesLoader {

    /**
     * Charge tous les dialogues du fichier JSON, rangés par clé.
     * On test tout les dialogues jusqu'à trouver celui qui correspond.
     * Fichier absent ou mal écrit : on avertit sans faire planter le jeu.
     * @param path  chemin du fichier JSON, relatif au dossier assets.
     * @return      les lignes de chaque dialogue, rangées par clé ou le cas d'erreur.
     */
    public ObjectMap<String, Dialogue> load(String path) {
        ObjectMap<String, Dialogue> dialogues = new ObjectMap<>();
        try {
            JsonValue root = new JsonReader().parse(Gdx.files.internal(path));
            for (JsonValue entry = root.child; entry != null; entry = entry.next) {
                try {
                    // Une simple liste, ou un objet avec "lines" et "choices"
                    JsonValue lines = entry.isArray() ? entry : entry.get("lines");
                    Array<Choice> choices = new Array<>();
                    if (entry.isObject() && entry.has("choices")) {
                        for (JsonValue c : entry.get("choices")) {
                            int prix = Math.max(0, c.getInt("prix", 0));
                            int soin = Math.max(0, c.getInt("soin", 0));
                            String text = c.getString("text");
                            if (soin > 0) { // le prix affiché est toujours le bon
                                text += " (+" + soin + " PV, " + prix + " pièces)";
                            }
                            choices.add(new Choice(text, c.getString("next", ""), prix, soin));
                        }
                    }
                    dialogues.put(entry.name,
                        new Dialogue(new Array<>(lines.asStringArray()), choices));
                } catch (RuntimeException e) {
                    Gdx.app.log("DialoguesLoader", "Dialogue mal écrit, ignoré : " + entry.name);
                }
            }
        } catch (RuntimeException e) {
            Gdx.app.log("DialoguesLoader", "Lecture impossible de " + path + " : " + e.getMessage());
        }
        return dialogues;
    }
}
