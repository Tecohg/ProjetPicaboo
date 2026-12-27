package io.github.projet_picaboo.Loader;

import com.badlogic.gdx.*;
import com.badlogic.gdx.utils.Json;
import io.github.projet_picaboo.Model.SaveData;

/**
 * *Écrit et lit la sauvegarde au format JSON.
 * */
public class SaveManager {

    private static final String FILE = "save.json";

    /** @return vrai si la sauvegarde a été écrite */
    public boolean save(SaveData data) {
        try {
            Gdx.files.local(FILE).writeString(new Json().prettyPrint(data), false, "UTF-8");
            return true;
        } catch (RuntimeException e) {
            Gdx.app.log("SaveManager", "Écriture impossible : " + e.getMessage());
            return false;
        }
    }

    /** @return la sauvegarde, ou null si elle manque ou est illisible */
    public SaveData load() {
        try {
            return new Json().fromJson(SaveData.class, Gdx.files.local(FILE).readString("UTF-8"));
        } catch (RuntimeException e) {
            Gdx.app.log("SaveManager", "Lecture impossible : " + e.getMessage());
            return null;
        }
    }
}
