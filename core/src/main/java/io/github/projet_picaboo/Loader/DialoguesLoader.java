package io.github.projet_picaboo.Loader;

import com.badlogic.gdx.*;
import com.badlogic.gdx.utils.*;

/**
 *Lit les dialogues des PNJ depuis le fichier JSON (dialogues.json).
 */
public class DialoguesLoader {

    /**
     * Charge tous les dialogues du fichier JSON, rangés par clé.
     * On test tout les dialogues jusqu'à trouver celui qui correspond.
     * Fichier absent ou mal écrit : on avertit sans faire planter le jeu.
     * @param path  chemin du fichier JSON, relatif au dossier assets
     * @return      les lignes de chaque dialogue, rangées par clé ou le cas d'erreur.
     */
    public ObjectMap<String, Array<String>> load(String path) {
        ObjectMap<String, Array<String>> dialogues = new ObjectMap<>();
        try {
            JsonValue root = new JsonReader().parse(Gdx.files.internal(path));
            for (JsonValue entry = root.child; entry != null; entry = entry.next) {
                if (entry.isArray()) {
                    dialogues.put(entry.name, new Array<>(entry.asStringArray()));
                } else {
                    Gdx.app.log("DialoguesLoader", "Dialogue ignoré (liste attendue) : " + entry.name);
                }
            }
        }

        //Fichier absent ou mal écrit : on avertit sans faire planter le jeu.
        catch (RuntimeException e) {
            Gdx.app.log("DialoguesLoader", "Lecture impossible de " + path + " : " + e.getMessage());
        }
        return dialogues;
    }
}
