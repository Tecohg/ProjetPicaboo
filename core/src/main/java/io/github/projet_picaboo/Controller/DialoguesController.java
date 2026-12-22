package io.github.projet_picaboo.Controller;

import com.badlogic.gdx.*;
import com.badlogic.gdx.utils.*;

//Gère le déroulement des dialogue
public class DialoguesController {

    private final ObjectMap<String, Array<String>> dialogues;
    private Array<String> lines;
    private int index;

    //On range les répliques
    public DialoguesController(ObjectMap<String, Array<String>> dialogues) {
        this.dialogues = dialogues;
    }

    //Lance la conversation
    public void start(String dialogueId) {
        lines = dialogues.get(dialogueId);
        index = 0;
        if (lines == null || lines.size == 0) {
            Gdx.app.log("DialoguesController", "Dialogue introuvable ou vide : " + dialogueId);
            lines = null;
        }
    }

    //Passe à la réplique suivante et ferme le dialogue après la dernière.
    public void next() {
        if (isActive() && ++index >= lines.size) {
            lines = null;
        }
    }

    //true si on est en dialogue
    public boolean isActive() {
        return lines != null;
    }

    //renvoie la réplique à afficher, ou null
    public String getCurrentLine() {
        return isActive() ? lines.get(index) : null;
    }
}
